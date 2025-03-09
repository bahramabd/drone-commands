package com.dronecommands.voice;

import android.util.Log;

import androidx.annotation.NonNull;

import com.dronecommands.network.HttpRequest;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public final class Gladia implements AudioModel {
    private static class TranscribeResponse {
        public String id;
        public String resultUrl;
    }

    final private Executor mExecutor = Executors.newFixedThreadPool(8);
    private String language = null;

    final private static String mApiKey = "0738a651-7815-429b-a409-97393ef38164";

    private String uploadFile(@NonNull File file) throws IOException, JSONException {
        final var boundary = "===" + System.currentTimeMillis() + "===";
        return new JSONObject(
                new HttpRequest("https://api.gladia.io/v2/upload", "POST")
                        .set("Content-Type", String.format("multipart/form-data;boundary=%s", boundary))
                        .set("Accept", "application/json")
                        .set("x-gladia-key", mApiKey)
                        .connect()
                        .upload("audio", file, boundary)
                        .getResponse()
                        .data
        ).getString("audio_url");
    }

    private TranscribeResponse initiateTranscription(String audioUrl)
            throws IOException, JSONException, RuntimeException {
        Log.d("Gladia", String.format("Language in use is %s", language));
        final var response =
                new JSONObject(
                        new HttpRequest("https://api.gladia.io/v2/pre-recorded", "POST")
                                .set("Content-Type", "application/json")
                                .set("Accept", "application/json")
                                .set("x-gladia-key", mApiKey)
                                .connect()
                                .uploadJson(new JSONObject(String.format(
                                        "{" +
                                                "\"audio_url\": \"%s\"," +
                                                "\"detect_language\": %s" +
                                                "%s" +
                                                "}", audioUrl, language == null, language == null ? "" : ", \"language\": \"" + language + "\"")))
                                .getSuccessfulResponse()
                                .data
                );

        final var ret = new TranscribeResponse();
        ret.id = response.getString("id");
        ret.resultUrl = response.getString("result_url");
        return ret;
    }

    private String getTranscription(String url)
            throws IOException, JSONException, RuntimeException {
        final var response =
                new JSONObject(
                        new HttpRequest(url, "GET")
                                .set("Accept", "application/json")
                                .set("x-gladia-key", mApiKey)
                                .connect()
                                .getResponse()
                                .data
                );
        if (!response.getString("status").equals("done")) {
            return null;
        } else {
            return response
                    .getJSONObject("result")
                    .getJSONObject("transcription")
                    .getString("full_transcript");
        }
    }

    private void sendTask(File file, Consumer<String> transcriptCallback)
            throws IOException, JSONException, RuntimeException {
        var audioUrl = uploadFile(file);
        var result = initiateTranscription(audioUrl);
        String transcription = null;
        while (transcription == null) {
            transcription = getTranscription(result.resultUrl);
            transcriptCallback.accept(transcription);
        }
        Log.d("Transcribe", "Transcribed: " + "\"" + transcription + "\"");
    }

    @Override
    public void send(File file, Consumer<String> transcriptCallback) {
        mExecutor.execute(() -> {
            try {
                sendTask(file, transcriptCallback);
            } catch (Exception e) {
                Log.e("Gladia", "Error in send task", e);
            }
        });
    }

    @Override
    public void setLanguage(String language) {
        this.language = language.equals("detect") ? null : language;
    }
}
