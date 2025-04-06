package com.dronecommands.network;

import android.util.Log;

import androidx.annotation.NonNull;

import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import javax.net.ssl.HttpsURLConnection;

public final class HttpRequest {
    private static final String crlf = "\r\n";
    private static final String dashes = "--";
    private final HttpsURLConnection connection;

    public HttpRequest(@NonNull String target, @NonNull String method) throws IOException {
        var url = new URL(target);
        connection = (HttpsURLConnection) url.openConnection();
        connection.setConnectTimeout(3000);
        connection.setReadTimeout(3000);
        connection.setUseCaches(false);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestMethod(method);
        connection.setRequestProperty("charset", "utf-8");
        connection.setRequestProperty("Connection", "Keep-Alive");
        connection.setRequestProperty("Authorization", "Basic cmw6");
    }

    public HttpRequest set(@NonNull String key, @NonNull String value)
            throws IllegalStateException, NullPointerException {
        connection.setRequestProperty(key, value);
        return this;
    }

    public HttpRequest connect() throws IOException {
        Log.d("HttpConnect", "Establishing connection with " + connection.getURL().toString());
        connection.connect();
        Log.d("HttpConnect", "Established connection with " + connection.getURL().toString());
        return this;
    }

    public HttpRequest upload(
            @NonNull String name,
            @NonNull File file,
            String boundary,
            String contentType
    ) throws IOException {
        Log.d("HttpUpload", "Uploading file " + file.getName());
        final var stream = new DataOutputStream(connection.getOutputStream());

        stream.writeBytes(dashes + boundary + crlf);
        stream.writeBytes("Content-Disposition: form-data; ");
        stream.writeBytes(String.format("name=\"%s\"", name));
        stream.writeBytes(String.format("filename=\"%s\"", file.getName()) + crlf);
        stream.writeBytes(String.format("Content-Type: %s", contentType) + crlf + crlf);
        stream.write(Files.readAllBytes(file.toPath()));
        stream.writeBytes(crlf + dashes + boundary + dashes + crlf);
        stream.flush();
        stream.close();
        Log.d("HttpUpload", "Uploaded file " + file.getName());

        return this;
    }

    public HttpRequest upload(@NonNull String name, @NonNull File file, String boundary) throws IOException {
        return upload(name, file, boundary, "application/octet-stream");
    }

    public HttpRequest uploadJson(JSONObject object) throws IOException {
        Log.d("HttpUpload", "Uploading JSON");
        var stream = new DataOutputStream(connection.getOutputStream());

        stream.writeBytes(object.toString());
        stream.flush();
        stream.close();
        Log.d("HttpUpload", "Uploaded JSON");

        return this;
    }

    public Response getResponse() throws IOException {
        Log.d("HttpResponse", "Getting response");
        final var ret = new Response();
        ret.code = connection.getResponseCode();
        Log.d("HttpResponse", "Response code is " + ret.code);
        BufferedInputStream buf;
        if (!(200 <= ret.code && ret.code < 300)) {
            buf = new BufferedInputStream(connection.getErrorStream());
        } else {
            buf = new BufferedInputStream(connection.getInputStream());
        }
        ret.data = new String(buf.readAllBytes(), StandardCharsets.UTF_8);
        Log.d("HttpResponse", "Got response");
        return ret;
    }

    public Response getSuccessfulResponse() throws IOException, RuntimeException {
        final var response = getResponse();
        if (!(200 <= response.code && response.code < 300)) {
            throw new RuntimeException(response.data);
        }
        return response;
    }

    public static class Response {
        public int code;
        public String data;
    }
}
