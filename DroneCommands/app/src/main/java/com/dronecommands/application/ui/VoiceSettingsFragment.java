package com.dronecommands.application.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.dronecommands.R;
import com.dronecommands.application.Application;
import com.dronecommands.application.SettingsManager;

import java.lang.ref.WeakReference;

public class VoiceSettingsFragment extends Fragment {
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.voice_settings_view, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Application.settingPage.push(new WeakReference<>(view.findViewById(R.id.voice_settings_list)));
        SettingsManager.Instance.addSettingsToContainer(
                SettingsManager.Instance.createSettings(null, "voice"),
                Application.settingPage.peek().get()
        );
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Application.settingPage.pop();
    }
}
