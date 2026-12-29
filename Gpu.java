package dev.caeruleum.asciistudio;
import android.content.Context;
import android.graphics.*;
import android.opengl.*;
import android.view.Surface;
import java.nio.*;
import java.util.*;
import java.io.*;
import static android.opengl.EGL14.*;
import static android.opengl.GLES30.*;

// One immutable instance per visible character. Only uniforms change during touch.
final class Gpu {
 EGLDisplay display=EGL_NO_DISPLAY;
 EGLContext context=EGL_NO_CONTEXT;
 EGLSurface surface=EGL_NO_SURFACE;
 int program,count,w,h;
 android.media.MediaPlayer player;
 SurfaceTexture decoder;
 boolean pending,received,failed,closed;
 int videoProgram,target,external;
 final float[] matrix=new float[16];
 void video(Context app,Interactive.Scene s)throws IOException{
  String uri=app.getSharedPreferences("interactive",0).getString("movie",null);
  check(uri!=null);
  int[] id=new int[1];
  videoProgram=glCreateProgram();
  glAttachShader(videoProgram,shader(app,"movie.vert",GL_VERTEX_SHADER));
  glAttachShader(videoProgram,shader(app,"movie.frag",GL_FRAGMENT_SHADER));
  glLinkProgram(videoProgram);glGetProgramiv(videoProgram,GL_LINK_STATUS,id,0);check(id[0]!=0);
  glActiveTexture(GL_TEXTURE1);
  glGenTextures(1,id,0);glBindTexture(GL_TEXTURE_2D,id[0]);
  glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_NEAREST);
  glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_NEAREST);
  glTexImage2D(GL_TEXTURE_2D,0,GL_RGBA,s.w,s.h,0,GL_RGBA,GL_UNSIGNED_BYTE,null);
  int tex=id[0];
  glGenFramebuffers(1,id,0);target=id[0];glBindFramebuffer(GL_FRAMEBUFFER,target);
  glFramebufferTexture2D(GL_FRAMEBUFFER,GL_COLOR_ATTACHMENT0,GL_TEXTURE_2D,tex,0);
  check(glCheckFramebufferStatus(GL_FRAMEBUFFER)==GL_FRAMEBUFFER_COMPLETE);
  glBindFramebuffer(GL_FRAMEBUFFER,0);
  glActiveTexture(GL_TEXTURE2);glGenTextures(1,id,0);external=id[0];
  int type=GLES11Ext.GL_TEXTURE_EXTERNAL_OES;
  glBindTexture(type,external);
  glTexParameteri(type,GL_TEXTURE_MIN_FILTER,GL_LINEAR);
  glTexParameteri(type,GL_TEXTURE_MAG_FILTER,GL_LINEAR);
  decoder=new SurfaceTexture(external);
  decoder.setOnFrameAvailableListener(st->pending=true,new android.os.Handler(android.os.Looper.getMainLooper()));
  glActiveTexture(GL_TEXTURE0);
  player=new android.media.MediaPlayer();
  Surface out=new Surface(decoder);
  try{player.setSurface(out);}finally{out.release();}
  player.setVolume(0,0);player.setLooping(true);
  player.setOnErrorListener((mp,a,b)->{failed=true;return true;});
  player.setOnPreparedListener(mp->{if(!closed&&!failed)try{mp.start();}catch(IllegalStateException e){failed=true;}});
  player.setDataSource(app,android.net.Uri.parse(uri));
  player.prepareAsync();
 }
 void sample(Interactive.Scene s){
  pending=false;
  glActiveTexture(GL_TEXTURE2);
  decoder.updateTexImage();decoder.getTransformMatrix(matrix);
  glBindFramebuffer(GL_FRAMEBUFFER,target);glViewport(0,0,s.w,s.h);
  glUseProgram(videoProgram);glDisable(GL_BLEND);
  glUniform1i(glGetUniformLocation(videoProgram,"frame"),2);
  glUniformMatrix4fv(glGetUniformLocation(videoProgram,"transform"),1,false,matrix,0);
  glDrawArrays(GL_TRIANGLES,0,3);
  glEnable(GL_BLEND);glUseProgram(program);
  glBindFramebuffer(GL_FRAMEBUFFER,0);glViewport(0,0,w,h);glActiveTexture(GL_TEXTURE0);
  received=true;
 }
 long start;
 static void check(boolean ok){if(!ok)throw new IllegalStateException("OpenGL ES");}
 int shader(Context app,String name,int type)throws IOException{
  int id=glCreateShader(type);
  try(Scanner in=new Scanner(app.getAssets().open(name),"UTF-8")){
   glShaderSource(id,in.useDelimiter("\\A").next());
  }
  glCompileShader(id);
  int[] result=new int[1];glGetShaderiv(id,GL_COMPILE_STATUS,result,0);
  check(result[0]!=0);return id;
 }
 void bind(){check(eglMakeCurrent(display,surface,surface,context));}
 void detach(){eglMakeCurrent(display,EGL_NO_SURFACE,EGL_NO_SURFACE,EGL_NO_CONTEXT);}
 void init(Context app,Surface target,Interactive.Scene s,long now)throws IOException{
  display=eglGetDisplay(EGL_DEFAULT_DISPLAY);
  int[] tmp=new int[1];
  check(eglInitialize(display,null,0,null,0));
  EGLConfig[] configs=new EGLConfig[1];
  check(eglChooseConfig(display,new int[]{EGL_RENDERABLE_TYPE,64,EGL_SURFACE_TYPE,EGL_WINDOW_BIT,
    EGL_RED_SIZE,8,EGL_GREEN_SIZE,8,EGL_BLUE_SIZE,8,EGL_NONE},0,configs,0,1,tmp,0)&&tmp[0]>0);
  context=eglCreateContext(display,configs[0],EGL_NO_CONTEXT,new int[]{EGL_CONTEXT_CLIENT_VERSION,3,EGL_NONE},0);
  check(context!=EGL_NO_CONTEXT);
  surface=eglCreateWindowSurface(display,configs[0],target,new int[]{EGL_NONE},0);
  check(surface!=EGL_NO_SURFACE);
  bind();
  try{
   check(eglQuerySurface(display,surface,EGL_WIDTH,tmp,0));w=tmp[0];
   check(eglQuerySurface(display,surface,EGL_HEIGHT,tmp,0));h=tmp[0];
   glViewport(0,0,w,h);start=now;
   program=glCreateProgram();
   glAttachShader(program,shader(app,"gpu.vert",GL_VERTEX_SHADER));
   glAttachShader(program,shader(app,"gpu.frag",GL_FRAGMENT_SHADER));
   glLinkProgram(program);glGetProgramiv(program,GL_LINK_STATUS,tmp,0);check(tmp[0]!=0);
   glUseProgram(program);
   Map<Character,Integer> ids=new LinkedHashMap<>();
   if(s.kind>0)for(char ch:" .:-=+*#%@".toCharArray())ids.put(ch,ids.size());
   for(char ch:s.glyphs)if(s.kind>0||ch>=33){count++;if(!ids.containsKey(ch))ids.put(ch,ids.size());}
   check(count>0&&ids.size()<=1024);
   int cols=Math.min(32,ids.size()),rows=(ids.size()+cols-1)/cols;
   Bitmap bitmap=Bitmap.createBitmap(cols*64,rows*64,Bitmap.Config.ARGB_8888);
   Canvas canvas=new Canvas(bitmap);Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
   pen.setTypeface(Typeface.MONOSPACE);pen.setTextAlign(Paint.Align.CENTER);
   pen.setColor(Color.WHITE);pen.setTextSize(40);
   for(char ch:ids.keySet()){
    int n=ids.get(ch),x=n%cols*64,y=n/cols*64;
    canvas.save();canvas.clipRect(x+1,y+1,x+63,y+63);
    canvas.drawText(String.valueOf(ch),x+32,y+32-(pen.ascent()+pen.descent())*.5f,pen);
    canvas.restore();
   }
   glGenTextures(1,tmp,0);glBindTexture(GL_TEXTURE_2D,tmp[0]);
   glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MIN_FILTER,GL_LINEAR);
   glTexParameteri(GL_TEXTURE_2D,GL_TEXTURE_MAG_FILTER,GL_LINEAR);
   GLUtils.texImage2D(GL_TEXTURE_2D,0,bitmap,0);bitmap.recycle();
   FloatBuffer data=ByteBuffer.allocateDirect(count*36).order(ByteOrder.nativeOrder()).asFloatBuffer();
   for(int k=0;k<s.glyphs.length;k++)if(s.kind>0||s.glyphs[k]>=33){
    data.put(k%s.w).put(k/s.w).put(ids.get(s.glyphs[k]).floatValue());
    rgb(data,s.colors[k]);rgb(data,s.source[k]);
   }
   data.rewind();glGenBuffers(1,tmp,0);glBindBuffer(GL_ARRAY_BUFFER,tmp[0]);
   glBufferData(GL_ARRAY_BUFFER,count*36,data,GL_STATIC_DRAW);
   for(int i=0;i<3;i++){
    glEnableVertexAttribArray(i);glVertexAttribPointer(i,3,GL_FLOAT,false,36,i*12);glVertexAttribDivisor(i,1);
   }
   float W=s.fit?Math.min(w,h*s.aspect):Math.max(w,h*s.aspect);
   glUniform2f(loc("screen"),w,h);glUniform2f(loc("extent"),W,W/s.aspect);
   glUniform2f(loc("grid"),s.w,s.h);glUniform2f(loc("atlas"),cols,rows);
   glUniform1i(loc("fx"),s.fx);
   glUniform1f(loc("aspect"),s.aspect);
   if(s.kind==1){glUniform1i(loc("movie"),1);video(app,s);}
   glClearColor(Color.red(s.bg)/255f,Color.green(s.bg)/255f,Color.blue(s.bg)/255f,1);
   glEnable(GL_BLEND);glBlendFuncSeparate(GL_SRC_ALPHA,GL_ONE_MINUS_SRC_ALPHA,GL_ONE,GL_ONE_MINUS_SRC_ALPHA);
   check(glGetError()==GL_NO_ERROR);
  }finally{detach();}
 }
 int loc(String key){return glGetUniformLocation(program,key);}
 static void rgb(FloatBuffer b,int c){b.put(Color.red(c)/255f).put(Color.green(c)/255f).put(Color.blue(c)/255f);}
 void draw(Interactive.Scene s,float x,float y,float age,long now,boolean save){
  bind();
  try{
   if(failed)throw new IllegalStateException();
   if(pending)sample(s);
   glUniform1i(loc("kind"),s.kind==1&&!received?0:s.kind);
   glClear(GL_COLOR_BUFFER_BIT);
   glUniform2f(loc("finger"),x,y);
   glUniform1i(loc("idle"),save?0:s.idle);
   glUniform4f(loc("motion"),Math.min(w,h)*s.radius,age,(1-age)*(1-age)*s.strength,(now-start)*.001f);
   glDrawArraysInstanced(GL_TRIANGLE_STRIP,0,4,count);
   check(glGetError()==GL_NO_ERROR&&eglSwapBuffers(display,surface));
  }finally{detach();}
 }
 void close(){
  closed=true;
  if(player!=null){player.release();player=null;}
  if(decoder!=null){decoder.release();decoder=null;}
  if(display==EGL_NO_DISPLAY)return;
  if(surface!=EGL_NO_SURFACE)eglDestroySurface(display,surface);
  if(context!=EGL_NO_CONTEXT)eglDestroyContext(display,context);
  eglTerminate(display);display=EGL_NO_DISPLAY;
 }
}