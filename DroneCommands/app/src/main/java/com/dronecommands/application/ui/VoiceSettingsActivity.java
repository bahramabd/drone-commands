package com.dronecommands.application.ui;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dronecommands.R;
import com.dronecommands.application.Application;
import com.dronecommands.application.SettingsManager;

import java.lang.ref.WeakReference;

public final class VoiceSettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.voice_settings_view);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.voice_settings), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        try {
            Application.currentActivity = new WeakReference<>(this);
            SettingsManager.Instance.refreshSettingsPage("voice", findViewById(R.id.voice_settings_list));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
