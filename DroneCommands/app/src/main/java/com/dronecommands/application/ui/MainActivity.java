package com.dronecommands.application.ui;

import android.content.res.Configuration;
import android.os.Bundle;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dronecommands.R;
import com.dronecommands.application.Application;
import com.dronecommands.voice.VoiceRecorder;

import java.lang.ref.WeakReference;

public final class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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

        VoiceRecorder.Instance.context = this;
//
//        final var settings_button = findViewById(R.id.settings_button);
//
//        final var controls = new Controls();
//        final var voiceRecorderFragment = new VoiceRecorderFragment(this);
//
//        settings_button.setOnClickListener(v -> getSupportFragmentManager()
//                        .beginTransaction()
////                .replace(R.id.main, new SettingsFragment(this))
//                        .remove(controls)
//                        .remove(voiceRecorderFragment)
//                        .addToBackStack(null)
//                        .commit()
//        );

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .add(R.id.main, new MainFragment())
                    .commit();
        }
    }
}