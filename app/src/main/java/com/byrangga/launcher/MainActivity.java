package com.byrangga.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import java.util.List;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 40, 24, 24);
        layout.setBackgroundColor(Color.rgb(18, 18, 28));

        TextView title = new TextView(this);
        title.setText("BY RANGGA");
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("My Custom Launcher");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        TextView appsTitle = new TextView(this);
        appsTitle.setText("\nAplikasi kamu");
        appsTitle.setTextSize(20);
        appsTitle.setTextColor(Color.WHITE);
        layout.addView(appsTitle);

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);

        PackageManager pm = getPackageManager();
        List<ResolveInfo> apps = pm.queryIntentActivities(intent, 0);

        for (ResolveInfo app : apps) {
            String packageName = app.activityInfo.packageName;

            Button button = new Button(this);
            button.setText(app.loadLabel(pm));
            button.setOnClickListener(v -> {
                Intent launch = pm.getLaunchIntentForPackage(packageName);
                if (launch != null) startActivity(launch);
            });

            layout.addView(button);
        }

        setContentView(layout);
    }
}
