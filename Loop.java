package dev.caeruleum.asciistudio;
import android.media.MediaPlayer;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import java.io.File;
public class Loop extends WallpaperService {
 public Engine onCreateEngine(){return new Player();}
 class Player extends Engine {
  MediaPlayer mp;
  boolean visible;
  int generation;
  void stop(){if(mp!=null){mp.release();mp=null;}}
  void update(){
   File f=new File(getFilesDir(),"loop");
   if(!visible||!getSurfaceHolder().getSurface().isValid()||!f.exists()){stop();return;}
   int id=getSharedPreferences("wall",0).getInt("id",0);
   if(mp!=null&&generation==id)return;
   stop();generation=id;
   try{
    mp=new MediaPlayer();
    mp.setDataSource(f.getPath());
    mp.setSurface(getSurfaceHolder().getSurface());
    mp.setVolume(0,0);mp.setLooping(true);
    mp.setVideoScalingMode(MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
    mp.setOnPreparedListener(p->{if(mp==p&&visible)p.start();});
    mp.setOnErrorListener((p,w,e)->{stop();return true;});
    mp.prepareAsync();
   }catch(Exception e){stop();}
  }
  public void onVisibilityChanged(boolean v){visible=v;update();}
  public void onSurfaceCreated(SurfaceHolder h){super.onSurfaceCreated(h);update();}
  public void onSurfaceDestroyed(SurfaceHolder h){stop();super.onSurfaceDestroyed(h);}
  public void onDestroy(){stop();super.onDestroy();}
 }
}