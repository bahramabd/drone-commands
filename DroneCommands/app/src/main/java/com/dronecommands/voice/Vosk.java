package com.dronecommands.voice;

import android.content.Context;
import android.util.Log;

import com.dronecommands.application.SettingsManager;

import org.json.JSONException;
import org.json.JSONObject;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.android.RecognitionListener;
import org.vosk.android.StorageService;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public final class Vosk implements AudioModel {
    private final Context mContext;
    final private Executor mExecutor = Executors.newFixedThreadPool(8);

    private static final class Models {
        public Model english;
        public Model turkish;
        public Model russian;
        public Model japanese;
    }

    private static final Models models = new Models();

    private static Model active_model;

    Vosk(Context context) {
        mContext = context;
        initModel();
    }

    private void initModel() {
        var active_language = SettingsManager.Settings.Voice.Language.<VoiceRecorder.VoskVoiceLanguage>getValue().getCode();
        StorageService.unpack(mContext, "model-en-us", "model",
                (model) -> {
                    models.english = model;
                    if (active_language.equals("en")) {
                        active_model = model;
                    }
                },
                (exception) -> {
                    Log.e("Vosk", "Cannot initialize English model", exception);
                }
        );
        StorageService.unpack(mContext, "model-small-tr", "model",
                (model) -> {
                    models.turkish = model;
                    if (active_language.equals("tr")) {
                        active_model = model;
                    }
                },
                (exception) -> {
                    Log.e("Vosk", "Cannot initialize Turkish model", exception);
                }
        );
        StorageService.unpack(mContext, "model-small-ru", "model",
                (model) -> {
                    models.russian = model;
                    if (active_language.equals("ru")) {
                        active_model = model;
                    }
                },
                (exception) -> {
                    Log.e("Vosk", "Cannot initialize Russian model", exception);
                }
        );
        StorageService.unpack(mContext, "model-small-ja", "model",
                (model) -> {
                    models.japanese = model;
                    if (active_language.equals("ja")) {
                        active_model = model;
                    }
                },
                (exception) -> {
                    Log.e("Vosk", "Cannot initialize Japanese model", exception);
                }
        );
    }

    @Override
    public void setLanguage(String language) {
        switch (language) {
            case "en":
                active_model = models.english;
                break;
            case "tr":
                active_model = models.turkish;
                break;
            case "ru":
                active_model = models.russian;
                break;
            case "ja":
                active_model = models.japanese;
                break;
        }
    }

    private void sendTask(File file, Consumer<String> transcriptionCallback) throws IOException, JSONException {
        var rec = new Recognizer(active_model, 44100.0f);
        try (var inputStream = new FileInputStream(file)) {
            if (rec.acceptWaveForm(inputStream.readAllBytes(), (int) file.length())) {
                transcriptionCallback.accept(new JSONObject(rec.getResult()).getString("text"));
            } else {
                transcriptionCallback.accept(new JSONObject(rec.getPartialResult()).getString("partial"));
            }
        }
    }

    @Override
    public void send(File file, Consumer<String> transcriptionCallback) {
        mExecutor.execute(() -> {
            try {
                sendTask(file, transcriptionCallback);
            } catch (Exception e) {
                Log.e("Vosk", "Error in send task", e);
            }
        });
    }

    static private class RecognitionCallback implements RecognitionListener {
        private final Consumer<String> mCallback;
        private String mResult = "";

        RecognitionCallback(Consumer<String> callback) {
            mCallback = callback;
        }

        @Override
        public void onPartialResult(String transcription) {
//            Log.d("Vosk", "Partial: " + transcription);
            try {
                var transcriptionJson = new JSONObject(transcription);
                mResult += transcriptionJson.getString("partial");
            } catch (JSONException e) {
                onError(e);
            }
        }

        @Override
        public void onResult(String transcription) {
//            Log.d("Vosk", "Result: " + transcription);
            try {
                var transcriptionJson = new JSONObject(transcription);
                mResult += transcriptionJson.getString("text");
            } catch (JSONException e) {
                onError(e);
            }
        }

        @Override
        public void onFinalResult(String transcription) {
//            Log.d("Vosk", "Final: " + transcription);
            try {
                var transcriptionJson = new JSONObject(transcription);
                mResult += transcriptionJson.getString("text");
            } catch (JSONException e) {
                onError(e);
            }
            mCallback.accept(mResult);
        }

        @Override
        public void onError(Exception e) {
            Log.e("Vosk", "Error in recognition", e);
        }

        @Override
        public void onTimeout() {
            Log.w("Vosk", "Timeout in recognition");
        }
    }
}
