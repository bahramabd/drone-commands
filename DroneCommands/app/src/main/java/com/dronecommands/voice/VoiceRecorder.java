package com.dronecommands.voice;

import android.widget.TextView;

import com.dronecommands.application.ui.MainActivity;
import com.dronecommands.R;
import com.dronecommands.application.SettingsManager;

public enum VoiceRecorder {
    Instance;

    public MainActivity context;
    private AudioModel model;
    Vosk vosk_model;
    Gladia gladia_model;
    private RawRecorder recorder;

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

    public interface VoiceLanguage {
        String getCode();
    }

    public enum VoskVoiceLanguage implements VoiceLanguage {
        Turkish("tr"), English("en"), Russian("ru"), Japanese("ja");

        final private String code;

        VoskVoiceLanguage(String code) {
            this.code = code;
        }

        @Override
        public String getCode() {
            return code;
        }
    }

    public enum GladiaVoiceLanguage implements VoiceLanguage {
        Detect("detect"), Turkish("tr"), English("en"), Russian("ru"), Japanese("ja");

        final private String code;

        GladiaVoiceLanguage(String code) {
            this.code = code;
        }

        @Override
        public String getCode() {
            return code;
        }
    }

    public void changeModel(Object _new_model) {
        var new_model = (VoiceModel) _new_model;
        switch (new_model) {
            case Gladia:
                SettingsManager.Settings.Voice.Language.setValue(GladiaVoiceLanguage.Detect);
                context.runOnUiThread(() -> SettingsManager.Instance.refreshSettings(SettingsManager.Settings.Voice.class));
                model = gladia_model;
                model.setLanguage("detect");
                break;
            case Vosk:
                SettingsManager.Settings.Voice.Language.setValue(VoskVoiceLanguage.English);
                context.runOnUiThread(() -> SettingsManager.Instance.refreshSettings(SettingsManager.Settings.Voice.class));
                model = vosk_model;
                model.setLanguage("en");
                break;
        }
    }

    public void setLanguage(Object _new_language) {
        String language = ((VoiceLanguage) _new_language).getCode();
        model.setLanguage(language);
    }

    public void init() {
        recorder = new RawRecorder(context);
        vosk_model = new Vosk(context);
        gladia_model = new Gladia();
        switch (SettingsManager.Settings.Voice.Model.<VoiceModel>getValue()) {
            case Vosk:
                model = vosk_model;
                break;
            case Gladia:
                model = gladia_model;
                break;
        }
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
