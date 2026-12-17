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
        cc=build
