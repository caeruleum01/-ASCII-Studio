package dev.caeruleum.asciistudio;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.service.wallpaper.WallpaperService;
import android.util.Base64;
import android.view.*;
import org.json.*;

public class Interactive extends WallpaperService {
 static class Scene {
  final int w,h,bg,fx,idle,fps,kind;
  final float aspect,radius,strength,life;
  final boolean fit;
  final char[] glyphs;
  final int[] colors,source;
  static int number(JSONObject o,String key,int min,int max)throws JSONException{
   int k=o.getInt(key);
   if(k<min||k>max)throw new JSONException(key);
   return k;
  }
  Scene(String json)throws JSONException{
   if(json==null||json.length()>220000)throw new JSONException("size");
   JSONObject o=new JSONObject(json);
   if(!"ASCII Studio".equals(o.getString("format"))||o.getInt("version")!=1)throw new JSONException("format");
   kind=o.has("kind")?number(o,"kind",0,4):0;
   w=number(o,"w",1,150);h=number(o,"h",1,500);
   aspect=(float)o.getDouble("aspect");
   if(w*h>18000||!(aspect>=.06f&&aspect<=16))throw new JSONException("dimensions");
   bg=Color.parseColor(o.getString("bg"));
   fx=number(o,"fx",0,11);idle=number(o,"idle",0,2);fps=number(o,"rate",15,90);
   radius=number(o,"radius",8,85)*.01f;strength=number(o,"power",10,100)*.01f;
   life=number(o,"life",300,3000);fit=number(o,"cover",0,1)==1;
   byte[] d=Base64.decode(o.getString("grid"),Base64.DEFAULT);
   if(d.length!=w*h*8)throw new JSONException("grid");
   glyphs=new char[w*h];colors=new int[w*h];source=new int[w*h];
   for(int i=0,j=0;i<w*h;i++,j+=8){
    glyphs[i]=(char)(((d[j]&255)<<8)|(d[j+1]&255));
    colors[i]=Color.rgb(d[j+2]&255,d[j+3]&255,d[j+4]&255);
    source[i]=Color.rgb(d[j+5]&255,d[j+6]&255,d[j+7]&255);
   }
  }
 }
 public Engine onCreateEngine(){return new Live();}
 class Live extends Engine implements SharedPreferences.OnSharedPreferenceChangeListener {
  final Handler ui=new Handler(Looper.getMainLooper());
  final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
  final Runnable draw=this::render;
  SharedPreferences prefs;
  PowerManager power;
  Scene s;
  Gpu gpu;
  boolean fallback;
  void releaseGpu(){if(gpu!=null){gpu.close();gpu=null;}}
  boolean visible,ready,held;
  float px,py;
  long last=-100000;
  final BroadcastReceiver battery=new BroadcastReceiver(){
   public void onReceive(Context c,Intent i){wake();}
  };
  public void onCreate(SurfaceHolder holder){
   super.onCreate(holder);
   ink.setTextAlign(Paint.Align.CENTER);ink.setTypeface(Typeface.MONOSPACE);
   setTouchEventsEnabled(true);
   prefs=getSharedPreferences("interactive",0);
   prefs.registerOnSharedPreferenceChangeListener(this);
   power=getSystemService(PowerManager.class);
   registerReceiver(battery,new IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED));
   reload();
  }
  public void onSharedPreferenceChanged(SharedPreferences p,String k){if("scene".equals(k)||"movie".equals(k))reload();}
  void reload(){
   releaseGpu();fallback=false;
   try{s=new Scene(prefs.getString("scene",null));}catch(Exception bad){s=null;}
   held=false;last=-100000;wake();
  }
  void wake(){ui.removeCallbacks(draw);if(visible&&ready)ui.post(draw);}
  public void onVisibilityChanged(boolean v){visible=v;if(!v){if(s!=null&&s.kind==1)releaseGpu();held=false;last=-100000;}wake();}
  public void onSurfaceChanged(SurfaceHolder h,int f,int w,int height){
   releaseGpu();super.onSurfaceChanged(h,f,w,height);ready=true;wake();
  }
  public void onSurfaceRedrawNeeded(SurfaceHolder h){wake();}
  public void onSurfaceDestroyed(SurfaceHolder h){ready=false;releaseGpu();wake();super.onSurfaceDestroyed(h);}
  public void onDestroy(){
   releaseGpu();visible=false;ui.removeCallbacks(draw);
   prefs.unregisterOnSharedPreferenceChangeListener(this);
   unregisterReceiver(battery);super.onDestroy();
  }
  public void onTouchEvent(MotionEvent e){
   if(!visible||s==null)return;
   int a=e.getActionMasked();
   px=e.getX();py=e.getY();held=a==MotionEvent.ACTION_MOVE||a==MotionEvent.ACTION_DOWN;
   last=SystemClock.uptimeMillis();
   if(!ui.hasCallbacks(draw)||a==MotionEvent.ACTION_DOWN)wake();
  }
  void render(){
   if(!ready||!visible)return;
   long now=SystemClock.uptimeMillis();
   SurfaceHolder holder=getSurfaceHolder();
   Canvas canvas=null;
   boolean save=power.isPowerSaveMode();
   if(!holder.getSurface().isValid())return;
   if(s!=null&&!fallback){
    try{
     if(gpu==null){
      gpu=new Gpu();
      gpu.init(Interactive.this,holder.getSurface(),s,now);
     }
     gpu.draw(s,px,py,held?0:Math.min(1,(now-last)/s.life),now,save);
    }catch(Exception unsupported){
     releaseGpu();fallback=true;
     android.util.Log.w("ASCIIStudio","Usando Canvas en este dispositivo");
    }
   }
   if(gpu==null)try{
    try{canvas=holder.lockHardwareCanvas();}catch(RuntimeException unsupported){canvas=holder.lockCanvas();}
    if(canvas==null)return;
    if(s==null){
     canvas.drawColor(0xff080810);ink.setTextSize(32);ink.setColor(Color.CYAN);
     canvas.drawText("ASCII Studio · Galería",canvas.getWidth()/2f,canvas.getHeight()/2f,ink);
    }else paint(canvas,now,save);
   }catch(RuntimeException lost){return;}finally{if(canvas!=null)try{holder.unlockCanvasAndPost(canvas);}catch(RuntimeException ignored){}}
   if(s==null)return;
   boolean active=held||now-last<s.life;
   boolean animated=gpu!=null&&s.kind>0&&!gpu.failed;
   if(active||animated||(!save&&s.idle!=0)){
    int fps=save?15:active?s.fps:Math.min(animated?30:15,s.fps);
    ui.postDelayed(draw,Math.max(2,Math.round(1000f/fps)-(SystemClock.uptimeMillis()-now)));
   }
  }
  int channel(int a,int b,float mix,float light){return Math.min(255,Math.max(0,Math.round((a+(b-a)*mix)*light)));}
  void paint(Canvas c,long now,boolean save){
   float width=c.getWidth(),height=c.getHeight();
   float W=s.fit?Math.min(width,height*s.aspect):Math.max(width,height*s.aspect),H=W/s.aspect;
   float dx=W/s.w,dy=H/s.h,R=Math.min(width,height)*s.radius;
   float age=held?0:Math.min(1,(now-last)/s.life),amp=(1-age)*(1-age)*s.strength;
   c.drawColor(s.bg);
   ink.setTextSize(Math.min(256,dx*1.58f));
   float base=-(ink.ascent()+ink.descent())*.5f;
   for(int k=0;k<s.glyphs.length;k++){
    if(s.glyphs[k]<33)continue;
    int i=k%s.w,j=k/s.w;
    float x=(width-W)/2+(i+.5f)*dx,y=(j+.5f)*dy;
    if(!save&&s.idle==1)y+=dy*.6f*(float)Math.sin(now*.0017+i*.19);
    if(!save&&s.idle==2)y=(float)((y+now*.00016*H*(1+Math.sin(i*7)*.25))%H);
    y+=(height-H)/2;
    float light=s.fx==3?.21f:1,mix=0;
    if(amp>0){
     float X=x-px,Y=y-py,d=(float)Math.sqrt(X*X+Y*Y),q=d/R,F=Math.max(0,1-q)*amp,push=0;
     switch(s.fx){
      case 0:float z=q-age*1.8f,ring=(float)Math.exp(-z*z*32)*amp;push=.19f*R*ring;light+=2*ring;break;
      case 1:push=.65f*R*F;break;
      case 2:push=-d*F*1.6f;break;
      case 3:light+=2.7f*F;break;
      case 4:mix=Math.min(1,2.8f*F);break;
      case 5:x+=R*.45f*F*(float)Math.sin(j*75+now/70);light+=F;break;
      case 6:if(F>0){x+=R*F*(float)Math.sin(i*78+j*45);y+=R*F*(float)Math.cos(i*34+j*65);}break;
      case 7:if(F>0){float a=(float)Math.cos(F*4),b=(float)Math.sin(F*4);x=px+X*a-Y*b;y=py+X*b+Y*a;}break;
      case 8:if(F>0){float a=(float)Math.cos(F*7),b=(float)Math.sin(F*7);x=px+(X*a-Y*b)*(1-F);y=py+(X*b+Y*a)*(1-F);light+=F*2;}break;
      case 9:if(F>0){x+=R*.23f*F*Math.sin(12*q-age*10);y+=R*.23f*F*Math.cos(7*q-age*9);}break;
      case 10:push=R*F*.35f;light+=F*2;y-=R*F*.65f;break;
      case 11:if(F>0){float spark=(float)Math.exp(-Math.abs(X/R-.14*Math.sin(j*.8+Math.floor(now*.014)))*23);light+=spark*F*6;x+=R*F*spark*.17f;}break;
     }
     if(d>0){x+=push*X/d;y+=push*Y/d;}
    }
    if(x< -dx||x>width+dx||y< -dy||y>height+dy)continue;
    int a=s.colors[k],b=s.source[k];
    ink.setColor(mix==0&&light==1?a:Color.rgb(channel(Color.red(a),Color.red(b),mix,light),channel(Color.green(a),Color.green(b),mix,light),channel(Color.blue(a),Color.blue(b),mix,light)));
    c.drawText(s.glyphs,k,1,x,y+base,ink);
   }
  }
 }
}