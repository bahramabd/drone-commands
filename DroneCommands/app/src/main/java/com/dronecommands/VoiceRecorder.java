package com.dronecommands;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.widget.TextView;

import androidx.core.app.ActivityCompat;

public enum VoiceRecorder {
    Instance;

    public enum VoiceModel implements SettingsManager.Nameable {
        Vosk("Vosk (Offline)"), Gladia("Gladia (Online)");

        final private String name;

        VoiceModel(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }
    }

    public enum VoiceLanguage {
        Turkish, English, Russian;
    }

    public MainActivity context;
    private AudioModel model;
    private RawRecorder recorder;

    public void changeModel(Object _new_model) {
        var new_model = (VoiceModel) _new_model;
        switch (new_model) {
            case Gladia:
                model = new Gladia();
                break;
            case Vosk:
                model = new Vosk(context);
                break;
        }
    }

    public void init() {
        recorder = new RawRecorder(context);
        model = new Vosk(context);
    }

    public void startRecording() {
        recorder.startRecording(context.getCacheDir());
    }

    public void stopRecording() {
        var file = recorder.stopRecording();

        if (file != null) {
            model.send(file, (String transcription) -> {
//                var result = file.delete();
                context.runOnUiThread(() -> {
                    if (context != null) {
                        final var textView = (TextView) context.findViewById(R.id.transcription_text);
                        textView.setText(transcription);
                    }
                });
            });

        }
    }
}
