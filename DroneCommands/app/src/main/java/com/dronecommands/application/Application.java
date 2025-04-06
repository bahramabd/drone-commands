package com.dronecommands.application;

import android.app.Activity;
import android.content.Context;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;

public final class Application {
    public static WeakReference<Activity> currentActivity = null;

    public static String getAsset(Context context, String filename) throws IOException {
        final var assetManager = context.getAssets();
        try (var input = assetManager.open(filename)) {
            final var data = input.readAllBytes();
            return new String(data, StandardCharsets.UTF_8);
        }
    }
}
