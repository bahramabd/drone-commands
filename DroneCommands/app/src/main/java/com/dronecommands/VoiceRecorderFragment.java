package com.dronecommands;

import android.content.pm.PackageManager;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import android.Manifest;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;

public class VoiceRecorderFragment extends Fragment {
    final private AppCompatActivity _mainActivity;
    VoiceRecorder recorder;

    private static class Permissions {
        public boolean audio = false;
        public boolean storage = false;
    }

    final Permissions permissions;

    VoiceRecorderFragment(AppCompatActivity mainActivity) {
        _mainActivity = mainActivity;
        recorder = new VoiceRecorder(mainActivity);
        permissions = new Permissions();
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.voice_recorder_frame, container
                , false
        );
    }

    private void startRecording() {
        permissions.audio = ActivityCompat.checkSelfPermission(_mainActivity, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
        if (!permissions.audio) {
            ActivityCompat.requestPermissions(_mainActivity, new String[]{Manifest.permission.RECORD_AUDIO}, 0);
        }

        if (!permissions.audio) {
            return;
        }

        recorder.startRecording(_mainActivity.getCacheDir());
    }

    private void stopRecording() {
        recorder.stopRecording();
    }

    @Override
    public void onViewCreated(@NonNull final View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final var recordButton = view.findViewById(R.id.recording_start_button);
        final var stopButton = view.findViewById(R.id.recording_stop_button);

        Log.d("CREATION", "Hello, View!");
        recordButton.setOnClickListener(v -> {
            startRecording();
        });
        stopButton.setOnClickListener(v -> {
            stopRecording();
        });
    }

    @Override
    public void onStop() {
        super.onStop();
        recorder.release();
    }

    @Override
    public void onPause() {
        super.onPause();
        recorder.release();
    }
}
