package com.dronecommands;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Map;

public class VoiceSettingsActivity extends AppCompatActivity {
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
            SettingsManager.Instance.addAllSettings(
                    SettingsManager.Settings.Voice.class,
                    findViewById(R.id.voice_settings_list),
                    this,
                    Map.of(
                            "Voice Model", VoiceRecorder.Instance::changeModel
                    ));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
