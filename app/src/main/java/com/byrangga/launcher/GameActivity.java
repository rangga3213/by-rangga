package com.byrangga.launcher;
import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.os.Bundle;
import android.view.*;
import java.util.*;
public class GameActivity extends Activity {
    GameView gv;
    @Override protected void onCreate(Bundle b){ super.onCreate(b); gv=new GameView(this); setContentView(gv); }
    class GameView extends SurfaceView implements Runnable {
        Thread th; boolean run=true;
        float px=500, py=800, jx=0, jy=0; boolean joy=false; int joyId=-1;
        float joyX=200, joyY=1500;
        int score=0, hp=100, basara=100;
        List<float[]> musuh=new ArrayList<>(); List<float[]> efek=new ArrayList<>();
        Random rnd=new Random(); long lastSpawn=0;
        Paint p=new Paint();
        GameView(Context c){ super(c); p.setAntiAlias(true); }
        public void run(){ while(run){ update(); draw(); try{Thread.sleep(16);}catch(Exception e){} } }
        void update(){
            px+=jx*12; py+=jy*12;
            if(px<50)px=50; if(px>1000)px=1000; if(py<200)py=200; if(py>1700)py=1700;
            long now=System.currentTimeMillis();
            if(now-lastSpawn>600){ lastSpawn=now; musuh.add(new float[]{rnd.nextInt(1000), rnd.nextBoolean()?0:1800, 100}); }
            for(int i=musuh.size()-1;i>=0;i--){ float[] m=musuh.get(i); float dx=px-m[0], dy=py-m[1]; float d=(float)Math.sqrt(dx*dx+dy*dy); if(d>1){ m[0]+=dx/d*4; m[1]+=dy/d*4; } if(d<80){ hp-=1; musuh.remove(i); if(hp<=0){ hp=100; score=0; musuh.clear(); } } }
            for(int i=efek.size()-1;i>=0;i--){ efek.get(i)[2]-=8; if(efek.get(i)[2]<=0) efek.remove(i); }
            if(basara<100) basara+=1;
        }
        void serang(){ efek.add(new float[]{px,py,120}); for(int i=musuh.size()-1;i>=0;i--){ float[] m=musuh.get(i); float dx=px-m[0], dy=py-m[1]; if(Math.sqrt(dx*dx+dy*dy)<220){ musuh.remove(i); score+=10; } } }
        void basaraSkill(){ if(basara<100) return; basara=0; efek.add(new float[]{px,py,500}); for(int i=musuh.size()-1;i>=0;i--){ float[] m=musuh.get(i); float dx=px-m[0], dy=py-m[1]; if(Math.sqrt(dx*dx+dy*dy)<550){ musuh.remove(i); score+=20; } } }
        void draw(){ Canvas c=getHolder().lockCanvas(); if(c==null) return; c.drawColor(Color.parseColor("#1A3A1A"));
            p.setColor(Color.WHITE); p.setTextSize(50); c.drawText("KO: "+score, 40, 80, p);
            p.setColor(Color.RED); c.drawRect(40,100,40+hp*3,130,p); p.setColor(Color.YELLOW); c.drawRect(40,150,40+basara*3,180,p);
            p.setColor(Color.YELLOW); c.drawText("BASARA", 40, 230, p);
            for(float[] e: efek){ p.setColor(Color.parseColor("#FFAA00")); p.setAlpha(120); c.drawCircle(e[0],e[1],e[2],p); p.setAlpha(255); }
            for(float[] m: musuh){ p.setColor(Color.RED); c.drawCircle(m[0],m[1],35,p); p.setColor(Color.WHITE); c.drawText("M",m[0]-15,m[1]+15,p); }
            p.setColor(Color.CYAN); c.drawCircle(px,py,60,p); p.setColor(Color.WHITE); p.setTextSize(40); c.drawText("⚔️",px-20,py+15,p);
            p.setColor(Color.parseColor("#555555")); c.drawCircle(joyX,joyY,140,p); p.setColor(Color.WHITE); c.drawCircle(joyX+jx*80,joyY+jy*80,60,p);
            p.setColor(Color.RED); c.drawCircle(850,1500,110,p); p.setColor(Color.WHITE); p.setTextSize(32); c.drawText("SERANG",790,1515,p);
            p.setColor(Color.parseColor("#FFAA00")); c.drawCircle(850,1200,100,p); p.setColor(Color.BLACK); c.drawText("BASARA",790,1215,p);
            getHolder().unlockCanvasAndPost(c);
        }
        public boolean onTouchEvent(MotionEvent e){
            for(int i=0;i<e.getPointerCount();i++){ float x=e.getX(i), y=e.getY(i);
                if(Math.sqrt((x-joyX)*(x-joyX)+(y-joyY)*(y-joyY))<200){ jx=(x-joyX)/100; jy=(y-joyY)/100; if(jx>1)jx=1; if(jx<-1)jx=-1; if(jy>1)jy=1; if(jy<-1)jy=-1; if(e.getAction()==MotionEvent.ACTION_UP){jx=0;jy=0;} }
                if(Math.sqrt((x-850)*(x-850)+(y-1500)*(y-1500))<110 && e.getAction()==MotionEvent.ACTION_DOWN) serang();
                if(Math.sqrt((x-850)*(x-850)+(y-1200)*(y-1200))<100 && e.getAction()==MotionEvent.ACTION_DOWN) basaraSkill();
            }
            if(e.getAction()==MotionEvent.ACTION_UP){ jx=0; jy=0; }
            return true;
        }
        protected void onSizeChanged(int w,int h,int o,int n){ joyY=h-300; }
        public void resume(){ run=true; th=new Thread(this); th.start(); }
        public void pause(){ run=false; try{th.join();}catch(Exception e){} }
    }
    @Override protected void onResume(){ super.onResume(); gv.resume(); }
    @Override protected void onPause(){ super.onPause(); gv.pause(); }
}
