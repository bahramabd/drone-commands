package com.dronecommands;

import android.content.pm.PackageManager;
import android.os.Bundle;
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
import android.widget.TextView;

public class VoiceRecorderFragment extends Fragment {
    final private AppCompatActivity _mainActivity;
    private @Nullable View mView = null;
    RawRecorder recorder;
    AudioModel mModel;

    private static class Permissions {
        public boolean audio = false;
//        public boolean storage = false;
    }

    final Permissions permissions;

    VoiceRecorderFragment(AppCompatActivity mainActivity) {
        _mainActivity = mainActivity;
        recorder = new RawRecorder(mainActivity);
        permissions = new Permissions();
        mModel = new Vosk(mainActivity);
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
        var file = recorder.stopRecording();

        if (file != null) {
            mModel.send(file, (String transcription) -> {
//                var result = file.delete();
                _mainActivity.runOnUiThread(() -> {
                    if (mView != null) {
                        final var textView = (TextView) mView.findViewById(R.id.transcription_text);
                        textView.setText(transcription);
                    }
                });
            });

        }
    }

    @Override
    public void onViewCreated(@NonNull final View view, @Nullable Bundle savedInstanceState) {
        mView = view;
        super.onViewCreated(view, savedInstanceState);
        final var recordButton = view.findViewById(R.id.recording_start_button);
        final var stopButton = view.findViewById(R.id.recording_stop_button);

        Log.d("CREATION", "Hello, View!");
        recordButton.setOnClickListener(v -> startRecording());
        stopButton.setOnClickListener(v -> stopRecording());
    }

    @Override
    public void onStop() {
        super.onStop();
        recorder.stopRecording();
        mModel.destroy();
    }

    @Override
    public void onPause() {
        super.onPause();
        recorder.stopRecording();
        mModel.destroy();
    }
}
