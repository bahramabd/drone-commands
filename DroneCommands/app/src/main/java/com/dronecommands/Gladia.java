package com.dronecommands;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.SocketException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

import javax.net.ssl.HttpsURLConnection;

public class Gladia {
    final private URL mGladiaApiUrl;
    final private Executor mExecutor = Executors.newFixedThreadPool(8);

    public Gladia() {
        URL gladiaApiUrl = null;
        try {
            gladiaApiUrl = new URL("https://api.gladia.io/v2/upload");
        } catch (MalformedURLException e) {
            Log.e("GladiaConnection", "Cannot create URL", e);
        } finally {
            mGladiaApiUrl = gladiaApiUrl;
        }
    }

    private String uploadFile(@NonNull File file) {
        final var boundary = "===" + System.currentTimeMillis() + "===";
        try {
            var connection = getUploadConnection(boundary);
            var responseCode = 0;
            try (var wr = new DataOutputStream(connection.getOutputStream())) {
                var separator = ("--" + boundary + "\r\n").getBytes(StandardCharsets.UTF_8);
                wr.write(separator);
                wr.writeBytes("Content-Disposition: form-data; ");
                wr.writeBytes("name=\"audio\"; ");
                wr.writeBytes("filename=\"" + file.getName() + "\"\r\n");
                wr.writeBytes("Content-Type: application/octet-stream\r\n\r\n");
                wr.write(Files.readAllBytes(file.toPath()));
                wr.writeBytes("\r\n--" + boundary + "--\r\n");
                wr.flush();
                responseCode = connection.getResponseCode();
                wr.close();
                Log.d("GladiaUpload", "Wrote the request");
            } catch (IOException e) {
                connection.disconnect();
                connection = null;
                Log.e("GladiaUpload", "Cannot send data", e);
            } catch (Exception e) {
                connection.disconnect();
                connection = null;
                Log.e("GladiaUpload", "Unexpected exception", e);
            }
            if (connection == null) {
                return null;
            }
            BufferedInputStream inputBuffer = null;
            try {
                responseCode = connection.getResponseCode();
            } catch (SocketException e) {
                connection.disconnect();
                connection = null;
                Log.e("GladiaUpload", "Cannot get response code", e);
            }
            if (connection == null) {
                return null;
            }
            var response = "";
            Log.d("GladiaUpload", "Got response code " + responseCode);
            if (200 <= responseCode && responseCode < 300) {
                try (var in = new BufferedInputStream(connection.getInputStream())) {
                    response = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                    Log.d("GladiaUpload", response);
                } catch (Exception e) {
                    connection.disconnect();
                    connection = null;
                    Log.e("GladiaUpload", "Cannot get input buffer", e);
                }
            } else {
                try (var in = new BufferedInputStream(connection.getErrorStream())) {
                    Log.e("GladiaUpload", "Error: " + new String(in.readAllBytes(), StandardCharsets.UTF_8));
                } catch (Exception e) {
                    connection.disconnect();
                    connection = null;
                    Log.e("GladiaUpload", "Cannot get error buffer", e);
                }
            }
            if (connection != null) {
                connection.disconnect();
            }

            var audioUrl = "";
            JSONObject responseJson;
            try {
                responseJson = new JSONObject(response);
                audioUrl = responseJson.getString("audio_url");
            } catch (JSONException e) {
                Log.e("GladiaUpload", "Cannot parse response", e);
                return null;
            }

            Log.d("GladiaUpload", "Got audio URL: " + audioUrl);
            return audioUrl;
        } catch (IOException e) {
            Log.e("GladiaUpload", "Cannot connect to " + mGladiaApiUrl, e);
            return null;
        }
    }

    private class TranscribeResponse {
        public String id;
        public String resultUrl;
    }

    private TranscribeResponse initiateTranscription(String audioUrl) {
        var connection = getTranscribeConnection();
        if (connection == null) {
            return null;
        }
        try (var out = new DataOutputStream(connection.getOutputStream())) {
            out.writeBytes("{");
            out.writeBytes("\"audio_url\": " + "\"" + audioUrl + "\",");
            out.writeBytes("\"detect_language\": false,");
            out.writeBytes("\"language\": \"tr\"");
            out.writeBytes("}");
            out.flush();
        } catch (IOException e) {
            Log.e("Transcribe", "Cannot get output buffer", e);
        }

        int responseCode = 0;
        try {
            responseCode = connection.getResponseCode();
        } catch (IOException e) {
            Log.e("Transcribe", "Cannot get response code", e);
            return null;
        }

        if (!(200 <= responseCode && responseCode < 300)) {
            try {
                Log.e("Transcribe", "Server returned error: " + new String(connection.getErrorStream().readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException e) {
                Log.e("Transcribe", "Cannot get error stream", e);
            }
            return null;
        }

        JSONObject responseJson;
        try (var in = new BufferedInputStream(connection.getInputStream())) {
            responseJson = new JSONObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            Log.e("Transcribe", "Cannot get input stream", e);
            return null;
        } catch (JSONException e) {
            Log.e("Transcribe", "JSON error", e);
            return null;
        }

        var response = new TranscribeResponse();
        try {
            response.id = responseJson.getString("id");
            response.resultUrl = responseJson.getString("result_url");
        } catch (JSONException e) {
            Log.e("Transcribe", "JSON format error", e);
            return null;
        }

        return response;
    }

    private String getTranscription(String url) throws IOException, JSONException, RuntimeException {
        var connection = getTranscribePollConnection(url);
        if (connection == null) {
            throw new RuntimeException("Cannot initiate connection");
        }

        final int responseCode = connection.getResponseCode();

        if (!(200 <= responseCode && responseCode < 300)) {
            throw new RuntimeException("Server returned code " + responseCode + ": " + new String(connection.getErrorStream().readAllBytes(), StandardCharsets.UTF_8));
        }

        var in = new BufferedInputStream(connection.getInputStream());
        var responseJson = new JSONObject(new String(in.readAllBytes(), StandardCharsets.UTF_8));

        if (!responseJson.getString("status").equals("done")) {
            return null;
        } else {
            return responseJson.getJSONObject("result").getJSONObject("transcription").getString("full_transcript");
        }
    }

    private void sendTask(@NonNull File file, Consumer<String> transcriptCallback) {
        var audioUrl = uploadFile(file);
        var result = initiateTranscription(audioUrl);
        if (result == null) {
            return;
        }
        String transcription = null;
        while (transcription == null) {
            try {
                transcription = getTranscription(result.resultUrl);
                transcriptCallback.accept(transcription);
            } catch (Exception e) {
                Log.e("Transcribe", "Error in fetching", e);
                break;
            }
        }
        if (transcription != null) {
            Log.d("Transcribe", "Transcribed: " + "\"" + transcription + "\"");
        }
    }

    @Nullable
    private HttpsURLConnection getTranscribePollConnection(String url) {
        HttpsURLConnection connection;
        try {
            connection = (HttpsURLConnection) (new URL(url)).openConnection();
        } catch (MalformedURLException e) {
            Log.e("Transcribe", "Cannot create URL", e);
            return null;
        } catch (IOException e) {
            Log.e("Transcribe", "Cannot connect", e);
            return null;
        }

        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("x-gladia-key", "0738a651-7815-429b-a409-97393ef38164");
        connection.setRequestProperty("charset", "utf-8");
        connection.setRequestProperty("Connection", "Keep-Alive");
        connection.setRequestProperty("Authorization", "Basic cmw6");
        connection.setUseCaches(false);
        connection.setConnectTimeout(3000);
        connection.setReadTimeout(3000);

        try {
            connection.connect();
        } catch (IOException e) {
            Log.e("Transcribe", "Cannot initiate connection", e);
            return null;
        }
        return connection;
    }

    @Nullable
    private HttpsURLConnection getTranscribeConnection() {
        HttpsURLConnection connection;
        try {
            connection = (HttpsURLConnection) (new URL("https://api.gladia.io/v2/pre-recorded")).openConnection();
        } catch (MalformedURLException e) {
            Log.e("Transcribe", "Cannot create URL", e);
            return null;
        } catch (IOException e) {
            Log.e("Transcribe", "Cannot connect", e);
            return null;
        }

        connection.setDoOutput(true);
        connection.setDoInput(true);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("x-gladia-key", "0738a651-7815-429b-a409-97393ef38164");
        connection.setRequestProperty("charset", "utf-8");
        connection.setRequestProperty("Connection", "Keep-Alive");
        connection.setRequestProperty("Authorization", "Basic cmw6");
        connection.setUseCaches(false);
        connection.setConnectTimeout(3000);
        connection.setReadTimeout(3000);
        try {
            connection.connect();
        } catch (IOException e) {
            Log.e("Transcribe", "Cannot initiate connection", e);
            return null;
        }
        return connection;
    }

    @NonNull
    private HttpsURLConnection getUploadConnection(String boundary) throws IOException {
        var connection = (HttpsURLConnection) mGladiaApiUrl.openConnection();
        connection.setDoOutput(true);
        connection.setDoInput(true);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("Content-Type", "multipart/form-data;boundary=" + boundary);
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("x-gladia-key", "0738a651-7815-429b-a409-97393ef38164");
        connection.setRequestProperty("charset", "utf-8");
        connection.setRequestProperty("Connection", "Keep-Alive");
        connection.setRequestProperty("Authorization", "Basic cmw6");
        connection.setUseCaches(false);
        connection.setConnectTimeout(3000);
        connection.setReadTimeout(3000);
        connection.connect();
        return connection;
    }

    public void send(@NonNull File file, Consumer<String> transcriptCallback) {
        mExecutor.execute(() -> sendTask(file, transcriptCallback));
    }
}
