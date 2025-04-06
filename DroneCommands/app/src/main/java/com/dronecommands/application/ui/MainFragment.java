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

public class MainFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.main_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final var activity = Application.currentActivity.get();
        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        final var settingsButton = view.findViewById(R.id.settings_button);
        settingsButton.setOnClickListener(v ->
                activity.getSupportFragmentManager()
                        .beginTransaction()
                        .remove(this)
                        .replace(R.id.main, new SettingsFragment())
                        .addToBackStack(null)
                        .commit()
        );

        activity.getSupportFragmentManager()
                .beginTransaction()
                .add(R.id.controls_frame, new Controls())
                .add(R.id.voice_recorder_frame, new VoiceRecorderFragment(activity))
                .commit();
    }
}
