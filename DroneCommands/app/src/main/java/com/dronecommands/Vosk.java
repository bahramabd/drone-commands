package com.dronecommands;

import android.content.Context;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;
import org.vosk.Model;
import org.vosk.Recognizer;
import org.vosk.SpeakerModel;
import org.vosk.android.RecognitionListener;
import org.vosk.android.SpeechStreamService;
import org.vosk.android.StorageService;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class Vosk implements AudioModel {
    private final Context mContext;
    private Model mModel = null;
    final private Executor mExecutor = Executors.newFixedThreadPool(8);
    private SpeechStreamService mSpeechStreamService = null;
    private RecognitionCallback mRecognitionListener = null;

    Vosk(Context context) {
        mContext = context;
        initModel();
    }

    private void initModel() {
        StorageService.unpack(mContext, "model-en-us", "model",
                (model) -> {
                    mModel = model;
                },
                (exception) -> {
                    Log.e("Vosk", "Cannot initialize model", exception);
                }
        );
    }

    private void sendTask(File file, Consumer<String> transcriptionCallback) throws IOException, JSONException {
        var rec = new Recognizer(mModel, 44100.0f, "[\"hello\", \"world\", \"[unk]\"]");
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

    @Override
    public void destroy() {
        mSpeechStreamService.stop();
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
