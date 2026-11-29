package com.vantablack.glass.iconpack;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Pure Vanta Black System Bars
        Window window = getWindow();
        window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window.setStatusBarColor(0xFF000000);
        window.setNavigationBarColor(0xFF000000);

        setContentView(R.layout.activity_main);

        Button btnThemePark = findViewById(R.id.btn_apply_themepark);
        Button btnSettings = findViewById(R.id.btn_open_themes);

        btnThemePark.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean opened = false;

                // 1. Explicit ComponentName to Theme Park's known entry point
                try {
                    Intent explicitIntent = new Intent();
                    explicitIntent.setComponent(new ComponentName(
                        "com.samsung.android.themedesigner",
                        "com.samsung.android.themedesigner.ui.view.SplashComposeActivity"
                    ));
                    explicitIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(explicitIntent);
                    opened = true;
                } catch (Exception ignored) {
                }

                // 2. Fallback: Launch Intent via PackageManager
                if (!opened) {
                    try {
                        Intent launchIntent = getPackageManager().getLaunchIntentForPackage("com.samsung.android.themedesigner");
                        if (launchIntent != null) {
                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(launchIntent);
                            opened = true;
                        }
                    } catch (Exception ignored) {
                    }
                }

                // 3. Fallback: Good Lock Host
                if (!opened) {
                    try {
                        Intent goodLockIntent = getPackageManager().getLaunchIntentForPackage("com.samsung.android.goodlock");
                        if (goodLockIntent != null) {
                            goodLockIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(goodLockIntent);
                            opened = true;
                        }
                    } catch (Exception ignored) {
                    }
                }

                // 4. Fallback: Open in Galaxy Store
                if (opened) {
                    Toast.makeText(MainActivity.this, "Abrindo Theme Park...", Toast.LENGTH_SHORT).show();
                } else {
                    try {
                        Intent storeIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("samsungapps://ProductDetail/com.samsung.android.themedesigner"));
                        storeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(storeIntent);
                    } catch (Exception e) {
                        Toast.makeText(MainActivity.this, "Abra o Theme Park manualmente pelo Good Lock.", Toast.LENGTH_LONG).show();
                    }
                }
            }
        });

        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent settingsIntent = new Intent(Settings.ACTION_DISPLAY_SETTINGS);
                settingsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(settingsIntent);
            }
        });
    }
}
