package com.dronecommands.voice;

import android.widget.TextView;

import com.dronecommands.R;
import com.dronecommands.application.Application;
import com.dronecommands.application.SettingsManager;
import com.dronecommands.application.SettingsManager.MultiChoice;
import com.dronecommands.application.SettingsManager.Setting;
import com.dronecommands.application.SettingsManager.SettingsPage;
import com.dronecommands.application.ui.MainActivity;
import com.dronecommands.localization.LocalizationManager;
import com.dronecommands.pipeline.OfflineConversionPipeline;
import com.dronecommands.pipeline.OnlineConversionPipeline;

import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public enum VoiceRecorder {
    Instance;

    public static final MultiChoice.Choice VOSK = new MultiChoice.Choice("Vosk", LocalizationManager.getString("vosk_desc"));
    public static final MultiChoice.Choice GLADIA = new MultiChoice.Choice("Gladia", LocalizationManager.getString("gladia_desc"));
    public static final TreeMap<String, MultiChoice.Choice> MODELS = new TreeMap<>(Map.of(
            "vosk", VOSK,
            "gladia", GLADIA
    ));
    public static final MultiChoice.Choice DETECT_LANGUAGE = new MultiChoice.Choice("Detect", "");
    public static final MultiChoice.Choice TURKISH = new MultiChoice.Choice(LocalizationManager.getString("tr"), "");
    public static final MultiChoice.Choice ENGLISH = new MultiChoice.Choice(LocalizationManager.getString("en"), "");
    public static final MultiChoice.Choice RUSSIAN = new MultiChoice.Choice(LocalizationManager.getString("ru"), "");
    public static final MultiChoice.Choice JAPANESE = new MultiChoice.Choice(LocalizationManager.getString("jp"), "");
    public static final TreeMap<String, MultiChoice.Choice> VOSK_LANGUAGES = new TreeMap<>(Map.of(
            "tr", TURKISH,
            "en", ENGLISH,
            "ru", RUSSIAN,
            "ja", JAPANESE
    ));
    public static final MultiChoice LANGUAGE_SETTINGS = new MultiChoice(
            LocalizationManager.getString("language_title"),
            LocalizationManager.getString("language_desc"),
            "en",
            VOSK_LANGUAGES,
            Instance::setLanguage
    );
    public static final TreeMap<String, MultiChoice.Choice> GLADIA_LANGUAGES = new TreeMap<>(Map.of(
            "detect", DETECT_LANGUAGE,
            "tr", TURKISH,
            "en", ENGLISH,
            "ru", RUSSIAN,
            "ja", JAPANESE
    ));
    public static final MultiChoice MODEL_SETTINGS = new MultiChoice(
            LocalizationManager.getString("model_title"),
            LocalizationManager.getString("model_desc"),
            "vosk",
            MODELS,
            Instance::changeModel
    );
    public static final TreeMap<String, Setting> SETTINGS = new TreeMap<>(Map.of(
            "model", MODEL_SETTINGS,
            "language", LANGUAGE_SETTINGS
    ));
    public static final SettingsPage PAGE = new SettingsPage(
            LocalizationManager.getString("voice_title"), SETTINGS
    );
    public MainActivity context;
    Vosk vosk_model;
    Gladia gladia_model;
    private AudioModel model;
    private RawRecorder recorder;

    public void changeModel(Object _new_model) {
        String newModel = (String) _new_model;
        final var language = SettingsManager.Instance.<MultiChoice>getSetting("voice", "language");
        if (language == null) {
            return;
        }
        switch (newModel) {
            case "vosk":
                language.setChoices(VOSK_LANGUAGES);
                language.setCurrentChoice("en");
                model = vosk_model;
                model.setLanguage("en");
                break;
            case "gladia":
                language.setChoices(GLADIA_LANGUAGES);
                language.setCurrentChoice("detect");
                model = gladia_model;
                model.setLanguage("detect");
                break;
            default:
                throw new IllegalArgumentException("Unrecognized model " + newModel);
        }
        context.runOnUiThread(
                () -> SettingsManager.Instance.addSettingsToContainer(
                        SettingsManager.Instance.createSettings(Application.settingPriorityCalculator(), "voice"),
                        Application.settingPage.peek().get()
                )
        );
    }

    public void setLanguage(Object _new_language) {
        String language = (String) _new_language;
        model.setLanguage(language);
    }

    public void init() {
        final var modelId = SettingsManager.Instance.<MultiChoice>getSetting("voice", "model");
        if (modelId == null) {
            return;
        }
        recorder = new RawRecorder(context);
        vosk_model = new Vosk(context);
        gladia_model = new Gladia();
        switch (modelId.getCurrentChoice()) {
            case "vosk":
                model = vosk_model;
                break;
            case "gladia":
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

                        String currentMode = SettingsManager.getMode();  // Retrieve the current mode

                        if ("offline".equals(currentMode)) {
                            // Initialize the offline pipeline
                            new Thread(() -> Objects.requireNonNull(OfflineConversionPipeline.getInstance()).textToCommand(transcription)).start();
                        } else if ("online".equals(currentMode)) {
                            // Initialize the online pipeline
                            new Thread(() -> Objects.requireNonNull(OnlineConversionPipeline.getInstance()).textToCommand(transcription)).start();
                        }
                    }
                });
            });

        }
    }
}
