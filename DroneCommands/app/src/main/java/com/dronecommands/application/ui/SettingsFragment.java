package com.dronecommands.application.ui;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.dronecommands.R;
import com.dronecommands.application.Application;

import java.lang.ref.WeakReference;

public class SettingsFragment extends Fragment {
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.settings_view, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Application.settingPage.push(new WeakReference<>(null));

        final var activity = Application.currentActivity.get();
        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

        final var searchButton = view.findViewById(R.id.settings_search_button);
        searchButton.setOnClickListener(v -> activity.getSupportFragmentManager()
                .beginTransaction()
                .remove(this)
                .replace(R.id.main, new SearchFragment())
                .addToBackStack(null)
                .commit());

        final var voiceSettingsButton = view.findViewById(R.id.voice_settings_button);
        voiceSettingsButton.setOnClickListener(v -> activity.getSupportFragmentManager()
                .beginTransaction()
                .remove(this)
                .replace(R.id.main, new VoiceSettingsFragment())
                .addToBackStack(null)
                .commit());

        final var videoSettingsButton = view.findViewById(R.id.video_settings_button);
        videoSettingsButton.setOnClickListener(v -> activity.getSupportFragmentManager()
                .beginTransaction()
                .remove(this)
                .replace(R.id.main, new VideoSettingsFragment())
                .addToBackStack(null)
                .commit());
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Application.settingPage.pop();
    }
}
