package com.byrangga.launcher;
import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity {
    LinearLayout grid; EditText search; List<ResolveInfo> allApps=new ArrayList<>(); List<ResolveInfo> filtered=new ArrayList<>();
    int batt=44;
    @Override protected void onCreate(Bundle b){ super.onCreate(b);
        // Wallpaper iOS blur biru gelap
        FrameLayout root=new FrameLayout(this); root.setBackgroundColor(Color.parseColor("#0A0A2E"));
        ImageView bg=new ImageView(this); bg.setBackgroundColor(Color.parseColor("#1A1A4A")); root.addView(bg, new FrameLayout.LayoutParams(-1,-1));
        LinearLayout main=new LinearLayout(this); main.setOrientation(LinearLayout.VERTICAL); main.setPadding(24,40,24,0); root.addView(main, new FrameLayout.LayoutParams(-1,-1));
        // WIDGET ATAS
        LinearLayout widgets=new LinearLayout(this); widgets.setOrientation(LinearLayout.HORIZONTAL);
        widgets.addView(makeWidgetCalendar(), new LinearLayout.LayoutParams(0,-2,1f));
        widgets.addView(makeWidgetBattery(), new LinearLayout.LayoutParams(0,-2,1f));
        main.addView(widgets);
        // SEARCH
        search=new EditText(this); search.setHint("🔍 Search"); search.setTextColor(Color.WHITE); search.setHintTextColor(Color.parseColor("#AAAAAA"));
        search.setBackground(makeGlass()); search.setPadding(30,20,30,20); search.setTextSize(15);
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2); sp.setMargins(0,20,0,10); main.addView(search, sp);
        search.addTextChangedListener(new android.text.TextWatcher(){ public void beforeTextChanged(CharSequence s,int a,int c,int d){} public void onTextChanged(CharSequence s,int a,int c,int d){ filter(s.toString()); } public void afterTextChanged(android.text.Editable s){} });
        // GRID APPS
        ScrollView sv=new ScrollView(this); grid=new LinearLayout(this); grid.setOrientation(LinearLayout.VERTICAL); sv.addView(grid); main.addView(sv, new LinearLayout.LayoutParams(-1,0,1f));
        // DOCK
        LinearLayout dock=new LinearLayout(this); dock.setBackground(makeGlass()); dock.setPadding(20,16,20,16); dock.setOrientation(LinearLayout.HORIZONTAL);
        String[] dockApps={"com.android.chrome","com.google.android.gm","com.whatsapp","com.google.android.dialer"};
        for(String pkg: dockApps){ dock.addView(makeDockIcon(pkg), new LinearLayout.LayoutParams(0,-2,1f)); }
        LinearLayout.LayoutParams dp=new LinearLayout.LayoutParams(-1,-2); dp.setMargins(0,10,0,20); main.addView(dock, dp);
        setContentView(root); loadApps();
        // Baterai asli
        IntentFilter f=new IntentFilter(Intent.ACTION_BATTERY_CHANGED); Intent bi=registerReceiver(null,f); if(bi!=null){ int l=bi.getIntExtra(BatteryManager.EXTRA_LEVEL,-1); int s=bi.getIntExtra(BatteryManager.EXTRA_SCALE,-1); if(l>0) batt=(l*100)/s; }
    }
    LinearLayout makeWidgetCalendar(){
        LinearLayout w=new LinearLayout(this); w.setOrientation(LinearLayout.VERTICAL); w.setBackground(makeGlass()); w.setPadding(24,20,24,20);
        Calendar c=Calendar.getInstance(); String[] bulan={"JAN","FEB","MAR","APR","MEI","JUN","JUL","AGS","SEP","OKT","NOV","DES"};
        TextView t1=new TextView(this); t1.setText(bulan[c.get(Calendar.MONTH)]); t1.setTextColor(Color.WHITE); t1.setTextSize(13); w.addView(t1);
        TextView t2=new TextView(this); t2.setText(String.valueOf(c.get(Calendar.DAY_OF_MONTH))); t2.setTextColor(Color.WHITE); t2.setTextSize(36); t2.setTypeface(null,Typeface.BOLD); w.addView(t2);
        TextView t3=new TextView(this); t3.setText("Calendar"); t3.setTextColor(Color.WHITE); t3.setTextSize(12); w.addView(t3);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2); p.setMargins(0,0,10,0); w.setLayoutParams(p); return w;
    }
    LinearLayout makeWidgetBattery(){
        LinearLayout w=new LinearLayout(this); w.setOrientation(LinearLayout.VERTICAL); w.setBackground(makeGlass()); w.setPadding(24,20,24,20);
        TextView t1=new TextView(this); t1.setText("🔋 "+batt+"%"); t1.setTextColor(Color.WHITE); t1.setTextSize(28); t1.setTypeface(null,Typeface.BOLD); w.addView(t1);
        TextView t2=new TextView(this); t2.setText("Batteries"); t2.setTextColor(Color.WHITE); t2.setTextSize(12); w.addView(t2);
        ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); pb.setProgress(batt); pb.setMax(100); w.addView(pb, new LinearLayout.LayoutParams(-1,-2));
        return w;
    }
    GradientDrawable makeGlass(){ GradientDrawable d=new GradientDrawable(); d.setColor(Color.parseColor("#55FFFFFF")); d.setCornerRadius(32); d.setStroke(1, Color.parseColor("#33FFFFFF")); return d; }
    void loadApps(){ Intent i=new Intent(Intent.ACTION_MAIN); i.addCategory(Intent.CATEGORY_LAUNCHER); allApps=getPackageManager().queryIntentActivities(i,0); filtered=new ArrayList<>(allApps); showGrid(); }
    void filter(String q){ filtered.clear(); for(ResolveInfo r: allApps){ if(r.loadLabel(getPackageManager()).toString().toLowerCase().contains(q.toLowerCase())) filtered.add(r); } showGrid(); }
    void showGrid(){ grid.removeAllViews(); LinearLayout row=null; for(int idx=0; idx<filtered.size(); idx++){ if(idx%4==0){ row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL); grid.addView(row); } row.addView(makeAppIcon(filtered.get(idx)), new LinearLayout.LayoutParams(0,-2,1f)); } }
    View makeAppIcon(ResolveInfo ri){ LinearLayout v=new LinearLayout(this); v.setOrientation(LinearLayout.VERTICAL); v.setGravity(Gravity.CENTER); v.setPadding(6,6,6,6);
        ImageView iv=new ImageView(this); Drawable d=ri.loadIcon(getPackageManager()); Bitmap bm=drawableToBitmap(d); iv.setImageBitmap(makeSquircle(bm,180));
        iv.setLayoutParams(new LinearLayout.LayoutParams(150,150)); v.addView(iv);
        TextView tv=new TextView(this); tv.setText(ri.loadLabel(getPackageManager())); tv.setTextColor(Color.WHITE); tv.setTextSize(11); tv.setGravity(Gravity.CENTER); v.addView(tv);
        v.setOnClickListener(x->{ Intent in=new Intent(Intent.ACTION_MAIN); in.setClassName(ri.activityInfo.packageName, ri.activityInfo.name); in.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK); try{ startActivity(in);}catch(Exception e){} });
        return v;
    }
    View makeDockIcon(String pkg){ ImageView iv=new ImageView(this); try{ Drawable d=getPackageManager().getApplicationIcon(pkg); iv.setImageBitmap(makeSquircle(drawableToBitmap(d),180)); }catch(Exception e){ iv.setImageResource(android.R.drawable.sym_def_app_icon); }
        iv.setLayoutParams(new LinearLayout.LayoutParams(140,140)); iv.setOnClickListener(x->{ try{ startActivity(getPackageManager().getLaunchIntentForPackage(pkg)); }catch(Exception e){} }); return iv;
    }
    Bitmap drawableToBitmap(Drawable d){ if(d instanceof BitmapDrawable) return ((BitmapDrawable)d).getBitmap(); Bitmap b=Bitmap.createBitmap(256,256,Bitmap.Config.ARGB_8888); Canvas c=new Canvas(b); d.setBounds(0,0,256,256); d.draw(c); return b; }
    Bitmap makeSquircle(Bitmap src,int size){ Bitmap out=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888); Canvas c=new Canvas(out); Path path=new Path(); float r=size*0.28f; path.addRoundRect(new RectF(0,0,size,size),r,r,Path.Direction.CW); c.clipPath(path); c.drawBitmap(Bitmap.createScaledBitmap(src,size,size,false),0,0,null); return out; }
}
