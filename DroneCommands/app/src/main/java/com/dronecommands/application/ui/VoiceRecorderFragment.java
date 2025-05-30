package com.dronecommands.application.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.dronecommands.R;
import com.dronecommands.localization.LocalizationManager;
import com.dronecommands.voice.VoiceRecorder;

public final class VoiceRecorderFragment extends Fragment {
    final Permissions permissions = new Permissions();
    final private FragmentActivity _mainActivity;

    public VoiceRecorderFragment() {
        _mainActivity = getActivity();
    }

    public VoiceRecorderFragment(FragmentActivity mainActivity) {
        _mainActivity = mainActivity;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.voice_recorder_frame, container, false);
    }

    private void startRecording() {
        permissions.audio = ActivityCompat.checkSelfPermission(_mainActivity, android.Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
        if (!permissions.audio) {
            ActivityCompat.requestPermissions(_mainActivity, new String[]{Manifest.permission.RECORD_AUDIO}, 0);
        }

        if (!permissions.audio) {
            return;
        }

        VoiceRecorder.Instance.startRecording();
    }

    private void stopRecording() {
        VoiceRecorder.Instance.stopRecording();
    }

    @Override
    public void onViewCreated(@NonNull final View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final Button recordButton = view.findViewById(R.id.recording_start_button);
        recordButton.setText(LocalizationManager.getString("record_start_btn"));
        final Button stopButton = view.findViewById(R.id.recording_stop_button);
        stopButton.setText(LocalizationManager.getString("record_stop_btn"));
        VoiceRecorder.Instance.init();

        recordButton.setOnClickListener(v -> {
            startRecording();
        });
        stopButton.setOnClickListener(v -> stopRecording());
    }

    @Override
    public void onStop() {
        super.onStop();
        VoiceRecorder.Instance.stopRecording();
    }

    @Override
    public void onPause() {
        super.onPause();
        VoiceRecorder.Instance.stopRecording();
    }

    private static class Permissions {
        public boolean audio = false;
//        public boolean storage = false;
    }
}
