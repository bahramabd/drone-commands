package com.dronecommands.application;

import android.content.Context;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

import com.dronecommands.algorithm.Text;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.Stack;

public final class Application {
    public static WeakReference<AppCompatActivity> currentActivity = null;
    public static Stack<WeakReference<LinearLayout>> settingPage = new Stack<>();
    public static String query = null;
    public static Text.EditDistanceCalculator editDistanceCalculator = null;
    public static int paddingLeft, paddingTop, paddingRight, paddingBottom;

    public static SettingsManager.Transformer<SettingsManager.SettingWithUi, Double> settingPriorityCalculator() {
        return query != null
                ? setting -> editDistanceCalculator.calculate(query, setting.description())
                : null;
    }

    public static String getAsset(Context context, String filename) throws IOException {
        final var assetManager = context.getAssets();
        try (var input = assetManager.open(filename)) {
            final var data = input.readAllBytes();
            return new String(data, StandardCharsets.UTF_8);
        }
    }

    public static byte[] getRawAsset(Context context, String filename) throws IOException {
        final var assetManager = context.getAssets();
        try(var input = assetManager.open(filename)) {
            return input.readAllBytes();
        }
    }
}
