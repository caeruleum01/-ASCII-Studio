package dev.caeruleum.asciistudio;
import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.net.Uri;
import android.provider.MediaStore;
import android.webkit.*;
import android.view.*;
import android.util.Base64;
import java.io.*;
public class Studio extends Activity {
 WebView view;
 volatile Uri media;
 boolean choosingProject;
 ValueCallback<Uri[]> pending;
 public void onCreate(Bundle b){
  super.onCreate(b);
  view=new WebView(this);
  view.setBackgroundColor(0xff090911);
  view.setOnApplyWindowInsetsListener((v,i)->{
   android.graphics.Insets a=i.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   v.setPadding(a.left,a.top,a.right,a.bottom);return WindowInsets.CONSUMED;
  });
  if(android.os.Build.VERSION.SDK_INT<30)view.setOnApplyWindowInsetsListener(null);
  setContentView(view);
  WebSettings s=view.getSettings();
  s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);
  s.setMediaPlaybackRequiresUserGesture(false);s.setBlockNetworkLoads(true);
  view.addJavascriptInterface(new Export(),"Studio");
  view.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest req){return true;}
  });
  view.setWebChromeClient(new WebChromeClient(){
   public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> cb,FileChooserParams params){
    if(pending!=null)pending.onReceiveValue(null);
    pending=cb;
    boolean project=java.util.Arrays.toString(params.getAcceptTypes()).contains("application/json")||java.util.Arrays.toString(params.getAcceptTypes()).contains("asciistudio");
    choosingProject=project;
    Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*")
      .putExtra(Intent.EXTRA_MIME_TYPES,project?new String[]{"*/*"}:new String[]{"image/*","video/*"});
    try{startActivityForResult(pick,10);}catch(Exception e){pending=null;cb.onReceiveValue(null);}
    return true;
   }
  });
  try(InputStream in=getAssets().open("index.html");ByteArrayOutputStream out=new ByteArrayOutputStream()){
   copy(in,out);
   view.loadDataWithBaseURL("https://studio.invalid/",out.toString("UTF-8"),"text/html","UTF-8",null);
  }catch(Exception e){throw new RuntimeException(e);}
 }
 protected void onActivityResult(int code,int result,Intent data){
  super.onActivityResult(code,result,data);
  if(code==10&&pending!=null){
   if(!choosingProject&&result==RESULT_OK&&data!=null)media=data.getData();
   pending.onReceiveValue(result==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null);pending=null;
  }
 }
 static void copy(InputStream i,OutputStream o)throws IOException{
  byte[] buf=new byte[65536];int n;while((n=i.read(buf))>0)o.write(buf,0,n);
 }
 class Export {
  File tmp=new File(getFilesDir(),"output.tmp");
  @JavascriptInterface public void awake(boolean b){runOnUiThread(()->view.setKeepScreenOn(b));}
  @JavascriptInterface public boolean chunk(String data,boolean append){
   try(FileOutputStream o=new FileOutputStream(tmp,append)){
    o.write(Base64.decode(data,Base64.DEFAULT));return true;
   }catch(Exception e){return false;}
  }
  @JavascriptInterface public boolean setScene(String json){
   try{
    Interactive.Scene scene=new Interactive.Scene(json);
    SharedPreferences pref=getSharedPreferences("interactive",0);
    String old=pref.getString("movie",null),next=null;
    if(scene.kind==1){
     Uri uri=media;
     if(uri==null)return false;
     getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
     next=uri.toString();
    }
    if(!pref.edit().putString("movie",next).putString("scene",json).commit())return false;
    if(old!=null&&!old.equals(next))try{
     getContentResolver().releasePersistableUriPermission(Uri.parse(old),Intent.FLAG_GRANT_READ_URI_PERMISSION);
    }catch(SecurityException ignored){}
    runOnUiThread(()->{
     try{startActivity(new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
       .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,new ComponentName(Studio.this,Interactive.class)));}
     catch(Exception e){android.widget.Toast.makeText(Studio.this,"Elige ASCII Studio · Interactivo en Fondos animados",1).show();}
    });
    return true;
   }catch(Exception e){return false;}
  }
  @JavascriptInterface public boolean finish(String ext,boolean wall){
   if(!ext.matches("webm|mp4|png|asciistudio")||tmp.length()==0)return false;
   ContentResolver cr=getContentResolver();Uri uri=null;
   try{
    if(wall){
     if(ext.equals("png")||!tmp.renameTo(new File(getFilesDir(),"loop")))return false;
     getSharedPreferences("wall",0).edit().putInt("id",(int)System.currentTimeMillis()).apply();
     runOnUiThread(()->{
      try{startActivity(new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
        .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,new ComponentName(Studio.this,Loop.class)));}
      catch(Exception e){android.widget.Toast.makeText(Studio.this,"Selecciona ASCII Studio en Fondos animados",1).show();}
     });return true;
    }
    ContentValues values=new ContentValues();
    values.put("_display_name","ASCII-"+System.currentTimeMillis()+"."+ext);
    values.put("mime_type",ext.equals("asciistudio")?"application/octet-stream":ext.equals("png")?"image/png":"video/"+ext);
    values.put("is_pending",1);
    uri=cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,values);
    try(InputStream in=new FileInputStream(tmp);OutputStream out=cr.openOutputStream(uri)){copy(in,out);}
    values.clear();values.put("is_pending",0);cr.update(uri,values,null,null);tmp.delete();return true;
   }catch(Exception e){if(uri!=null)cr.delete(uri,null,null);return false;}
  }
 }
 public void onBackPressed(){
  view.evaluateJavascript("window.backFromScene && backFromScene()",result->{if(!"true".equals(result))finish();});
 }
 protected void onDestroy(){view.destroy();super.onDestroy();}
}