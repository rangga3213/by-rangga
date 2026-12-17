package com.byrangga.launcher;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.hardware.camera2.CameraManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    GridLayout grid; EditText search; FrameLayout cc; LinearLayout root;
    List<ResolveInfo> allApps = new ArrayList<>();
    PackageManager pm; boolean flashOn=false;
    String[] dockPkgs={"com.android.dialer","com.google.android.dialer","com.android.mms","com.google.android.apps.messaging","com.android.chrome","com.google.android.apps.chrome","com.android.camera2","com.google.android.GoogleCamera"};

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        pm=getPackageManager();
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0A1A3A"));
        root.setPadding(24,40,24,16);

        // Header iPhone
        TextView clock=new TextView(this); clock.setText("12:15"); clock.setTextSize(48); clock.setTextColor(Color.WHITE); clock.setTypeface(null,Typeface.BOLD);
        TextView date=new TextView(this); date.setText("Kamis, 17 Desember"); date.setTextColor(Color.WHITE); date.setTextSize(16);
        Button ccBtn=new Button(this); ccBtn.setText("⌄ Control Center iPhone"); ccBtn.setTextColor(Color.WHITE); ccBtn.setBackgroundColor(Color.parseColor("#2A3A5A"));
        ccBtn.setOnClickListener(v->{ cc.setVisibility(cc.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE); });

        // Widget row
        LinearLayout widgets=new LinearLayout(this); widgets.setOrientation(LinearLayout.HORIZONTAL);
        TextView w1=widget("Surabaya\n28° Cerah ☀️"); TextView w2=widget("KALENDER\n17 Des 2026\nTidak ada acara");
        widgets.addView(w1); widgets.addView(w2);

        // Search
        search=new EditText(this); search.setHint("🔍 Cari Aplikasi"); search.setTextColor(Color.WHITE); search.setHintTextColor(Color.LTGRAY);
        search.setBackgroundColor(Color.parseColor("#2A3A5A")); search.setPadding(30,20,30,20);
        search.addTextChangedListener(new android.text.TextWatcher(){ public void beforeTextChanged(CharSequence s,int a,int c,int d){} public void onTextChanged(CharSequence s,int a,int b,int c){showApps(s.toString());} public void afterTextChanged(android.text.Editable s){} });

        // Grid
        ScrollView sv=new ScrollView(this); grid=new GridLayout(this); grid.setColumnCount(4);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,0,1f); sv.setLayoutParams(lp); sv.addView(grid);

        // Dock
        LinearLayout dock=new LinearLayout(this); dock.setOrientation(LinearLayout.HORIZONTAL); dock.setBackgroundColor(Color.parseColor("#FFFFFF33")); dock.setPadding(16,12,16,12);
        addDock(dock);

        root.addView(clock); root.addView(date); root.addView(ccBtn); root.addView(widgets); root.addView(search); root.addView(sv); root.addView(dock);

        // Control Center Overlay
        cc=buildControlCenter(); cc.setVisibility(View.GONE);
        FrameLayout frame=new FrameLayout(this); frame.addView(root); frame.addView(cc);
        setContentView(frame);
        loadApps(); showApps("");
    }
    TextView widget(String t){ TextView tv=new TextView(this); tv.setText(t); tv.setTextColor(Color.WHITE); tv.setBackgroundColor(Color.parseColor("#2A3A5A")); tv.setPadding(30,24,30,24); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1f); p.setMargins(0,16,12,16); tv.setLayoutParams(p); return tv; }
    void loadApps(){ Intent i=new Intent(Intent.ACTION_MAIN); i.addCategory(Intent.CATEGORY_LAUNCHER); allApps=pm.queryIntentActivities(i,0); Collections.sort(allApps,(a,c)->a.loadLabel(pm).toString().compareToIgnoreCase(c.loadLabel(pm).toString())); }
    void showApps(String q){ grid.removeAllViews(); for(ResolveInfo r: allApps){ String name=r.loadLabel(pm).toString(); if(!name.toLowerCase().contains(q.toLowerCase())) continue; grid.addView(appView(r,name)); } }
    View appView(ResolveInfo r,String name){ LinearLayout v=new LinearLayout(this); v.setOrientation(LinearLayout.VERTICAL); v.setGravity(Gravity.CENTER); v.setPadding(8,16,8,16); ImageView iv=new ImageView(this); iv.setImageDrawable(r.loadIcon(pm)); iv.setLayoutParams(new LinearLayout.LayoutParams(130,130)); TextView tv=new TextView(this); tv.setText(name); tv.setTextColor(Color.WHITE); tv.setTextSize(11); tv.setGravity(Gravity.CENTER); tv.setMaxLines(1); v.addView(iv); v.addView(tv); v.setOnClickListener(x->{ Intent l=pm.getLaunchIntentForPackage(r.activityInfo.packageName); if(l!=null) startActivity(l); }); GridLayout.LayoutParams p=new GridLayout.LayoutParams(); p.width=0; p.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f); v.setLayoutParams(p); return v; }
    void addDock(LinearLayout dock){ for(String pkg: new String[]{"com.google.android.dialer","com.google.android.apps.messaging","com.android.chrome","com.android.camera2"}){ Intent l=pm.getLaunchIntentForPackage(pkg); if(l==null) continue; try{ ImageView iv=new ImageView(this); iv.setImageDrawable(pm.getApplicationIcon(pkg)); LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(0,-2,1f); iv.setLayoutParams(pp); iv.setOnClickListener(v->startActivity(l)); dock.addView(iv); }catch(Exception e){} } }
    FrameLayout buildControlCenter(){
        FrameLayout f=new FrameLayout(this); f.setBackgroundColor(Color.parseColor("#CC000000")); f.setPadding(30,60,30,30);
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setBackgroundColor(Color.parseColor("#333333")); box.setPadding(30,30,30,30);
        TextView t=new TextView(this); t.setText("Control Center"); t.setTextColor(Color.WHITE); t.setTextSize(22); t.setTypeface(null,Typeface.BOLD); box.addView(t);
        GridLayout g=new GridLayout(this); g.setColumnCount(4);
        g.addView(ccBtn("WiFi",()->startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS))));
        g.addView(ccBtn("Bluetooth",()->startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))));
        g.addView(ccBtn("Pesawat",()->startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))));
        g.addView(ccBtn("Senter",()->toggleFlash()));
        g.addView(ccBtn("Kecerahan",()->startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS))));
        g.addView(ccBtn("Suara",()->startActivity(new Intent(Settings.ACTION_SOUND_SETTINGS))));
        g.addView(ccBtn("Tutup",()->f.setVisibility(View.GONE)));
        box.addView(g); f.addView(box); return f;
    }
    Button ccBtn(String txt,Runnable r){ Button b=new Button(this); b.setText(txt); b.setTextColor(Color.WHITE); b.setBackgroundColor(Color.parseColor("#555555")); b.setOnClickListener(v->r.run()); return b; }
    void toggleFlash(){ try{ CameraManager cm=(CameraManager)getSystemService(CAMERA_SERVICE); String id=cm.getCameraIdList()[0]; flashOn=!flashOn; cm.setTorchMode(id,flashOn); Toast.makeText(this,flashOn?"Senter NYALA":"Senter MATI",Toast.LENGTH_SHORT).show(); }catch(Exception e){ Toast.makeText(this,"Senter tidak didukung",Toast.LENGTH_SHORT).show(); } }
}
