package com.nextgen.blockworld;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.app.AlertDialog;
import android.widget.TextView;
import android.widget.ScrollView;
import android.graphics.Color;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;

import java.io.PrintWriter;
import java.io.StringWriter;

public class MainActivity extends AndroidApplication {

    private static final String TAG = "BLOCK_WORLD_CRASH";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {

            StringWriter writer = new StringWriter();
            error.printStackTrace(new PrintWriter(writer));

            String crash = writer.toString();

            Log.e(TAG, crash);

            runOnUiThread(() -> {
                TextView message = new TextView(this);
                message.setText(crash);
                message.setTextColor(Color.BLACK);
                message.setTextSize(12);
                message.setPadding(20, 20, 20, 20);

                ScrollView scroll = new ScrollView(this);
                scroll.addView(message);

                new AlertDialog.Builder(this)
                    .setTitle("Block World Crash Report")
                    .setView(scroll)
                    .setCancelable(false)
                    .setPositiveButton("COPY ERROR", (dialog, which) -> {
                        ClipboardManager clipboard =
                            (ClipboardManager) getSystemService(
                                Context.CLIPBOARD_SERVICE
                            );

                        clipboard.setPrimaryClip(
                            ClipData.newPlainText("Crash", crash)
                        );
                    })
                    .show();
            });
        });

        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );

        AndroidApplicationConfiguration config =
            new AndroidApplicationConfiguration();

        config.useAccelerometer = false;
        config.useCompass = false;

        initialize(new MainGame(), config);
    }
}
