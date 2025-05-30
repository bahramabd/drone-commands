package com.dronecommands.application.ui;

import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dronecommands.R;
import com.dronecommands.application.Application;
import com.dronecommands.executor.SessionManager;
import com.dronecommands.localization.LocalizationManager;
import com.dronecommands.logging.AppLogger;
import com.dronecommands.logging.LogUploader;
import com.dronecommands.pipeline.OfflineConversionPipeline;
import com.dronecommands.pipeline.OnlineConversionPipeline;
import com.dronecommands.voice.VoiceRecorder;

import java.io.File;
import java.lang.ref.WeakReference;
import java.util.Locale;

public final class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Localization init (DO NOT CHANGE ITS LOCATION)
        Locale current = getResources().getConfiguration().getLocales().get(0);
        String lang = current.getLanguage(); // e.g., "en"
        LocalizationManager.loadLanguage(this, "tr");

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Application.paddingLeft = v.getPaddingLeft();
            Application.paddingTop = v.getPaddingTop();
            Application.paddingRight = v.getPaddingRight();
            Application.paddingBottom = v.getPaddingBottom();
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            var insetsController = getWindow().getInsetsController();
            if (insetsController != null) {
                insetsController.hide(WindowInsets.Type.systemBars());
                insetsController.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        }

        Application.currentActivity = new WeakReference<>(this);
        Application.settingPage.push(new WeakReference<>(null));

        VoiceRecorder.Instance.context = this;

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .add(R.id.main, new MainFragment())
                    .commit();
        }

        // Initialize BOTH pipelines, pick which one to execute later.
        initPipelines();

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Application.settingPage.pop();
    }

    private void initPipelines() {
        OnlineConversionPipeline.getInstance();
        OfflineConversionPipeline.getInstance();
    }

    @Override
    protected void onStop() {
        super.onStop();
        try {
            File logFile = AppLogger.get().getLogFile();
            if (logFile != null && logFile.exists()) {
                // Upload to Firebase
            } else {
                Log.e("LogUploader", "File does not exist or is null");
            }
            LogUploader.uploadLogFile(this);
        } catch (Exception e) {
            Log.e("MainActivity", "Failed to upload log file", e);
        }

        SessionManager.getInstance().stopSession();
    }
}