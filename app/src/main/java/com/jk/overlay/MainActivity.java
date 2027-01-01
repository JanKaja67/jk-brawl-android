package com.jk.overlay;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQ_OVERLAY = 1001;
    private static final int REQ_PROJECTION = 1002;
    private TextView statusText;
    private MediaProjectionManager mpManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mpManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);

        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));
        root.setBackgroundColor(0xFF0B0714);
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("JK OVERLAY");
        title.setTextColor(0xFFB266FF);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Standalone Overlay für Brawl Stars (kein APK-Patchen)");
        sub.setTextColor(0xFF9E96B0);
        sub.setTextSize(13);
        sub.setGravity(Gravity.CENTER_HORIZONTAL);
        sub.setPadding(0, dp(6), 0, dp(20));
        root.addView(sub);

        statusText = new TextView(this);
        statusText.setTextColor(0xFFFFFFFF);
        statusText.setTextSize(14);
        statusText.setPadding(dp(12), dp(12), dp(12), dp(12));
        statusText.setBackgroundColor(0xFF1A122B);
        root.addView(statusText);

        root.addView(makeButton("1. Overlay-Berechtigung aktivieren", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(MainActivity.this)) {
                    Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + getPackageName()));
                    startActivityForResult(i, REQ_OVERLAY);
                } else {
                    refreshStatus();
                }
            }
        }));

        root.addView(makeButton("2. Bedienungshilfe (Accessibility) aktivieren", new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        }));

        root.addView(makeButton("3. Bildschirm-Aufnahme erlauben & Overlay starten", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(MainActivity.this)) {
                    refreshStatus();
                    return;
                }
                if (mpManager != null) {
                    startActivityForResult(mpManager.createScreenCaptureIntent(), REQ_PROJECTION);
                }
            }
        }));

        root.addView(makeButton("Overlay stoppen", new View.OnClickListener() {
            @Override public void onClick(View v) {
                stopService(new Intent(MainActivity.this, OverlayService.class));
                refreshStatus();
            }
        }));

        TextView note = new TextView(this);
        note.setText("Ablauf:\n1) Overlay erlauben\n2) Bedienungshilfe 'JK Overlay' aktivieren\n3) Aufnahme starten (Overlay startet automatisch)\n4) Brawl Stars öffnen\n\nHinweis: Nur Alt-Account, kein Ranked.");
        note.setTextColor(0xFFA69BB8);
        note.setTextSize(12);
        note.setPadding(0, dp(18), 0, 0);
        root.addView(note);

        setContentView(scroll);
        refreshStatus();
    }

    private Button makeButton(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF);
        b.setBackgroundColor(0xFF8B3DFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(12);
        b.setLayoutParams(lp);
        b.setOnClickListener(l);
        return b;
    }

    private int dp(int v) {
        return (int)(v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void refreshStatus() {
        boolean overlay = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this);
        boolean acc = JKAccessibilityService.getInstance() != null;
        boolean running = OverlayService.isRunning();
        statusText.setText("Overlay-Berechtigung: " + (overlay ? "OK" : "FEHLT")
                + "\nBedienungshilfe: " + (acc ? "AKTIV" : "AUS")
                + "\nOverlay-Service: " + (running ? "LÄUFT" : "AUS"));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PROJECTION && resultCode == RESULT_OK && data != null) {
            Intent svc = new Intent(this, OverlayService.class);
            svc.setAction(OverlayService.ACTION_START);
            svc.putExtra(OverlayService.EXTRA_RESULT_CODE, resultCode);
            svc.putExtra(OverlayService.EXTRA_RESULT_DATA, data);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(svc);
            } else {
                startService(svc);
            }
        }
        refreshStatus();
    }
}
