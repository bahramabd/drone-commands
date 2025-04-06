package com.dronecommands.application;

import android.content.Context;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;

public final class Application {
    public static WeakReference<AppCompatActivity> currentActivity = null;
    public static int paddingLeft, paddingTop, paddingRight, paddingBottom;

    public static String getAsset(Context context, String filename) throws IOException {
        final var assetManager = context.getAssets();
        try (var input = assetManager.open(filename)) {
            final var data = input.readAllBytes();
            return new String(data, StandardCharsets.UTF_8);
        }
    }

//    public static void setMain(MainActivity activity, Bundle savedInstanceState) {
//        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
//        activity.setContentView(R.layout.activity_main);
//        ViewCompat.setOnApplyWindowInsetsListener(activity.findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
//
//        final var insetsController = activity.getWindow().getInsetsController();
//        if (insetsController != null) {
//            insetsController.hide(WindowInsets.Type.systemBars());
//            insetsController.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
//        }
//
//        final var settingsButton = activity.findViewById(R.id.settings_button);
//        settingsButton.setOnClickListener(v -> setSettings(activity, savedInstanceState));
//
//        if (savedInstanceState == null) {
//            activity.getSupportFragmentManager()
//                    .beginTransaction()
//                    .add(R.id.controls_frame, new Controls())
//                    .add(R.id.voice_recorder_frame, new VoiceRecorderFragment(activity))
//                    .commit();
//        }
//    }
//
//    public static void setSettings(MainActivity activity, Bundle savedInstanceState) {
//        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
//        activity.setContentView(R.layout.settings_view);
//        ViewCompat.setOnApplyWindowInsetsListener(activity.findViewById(R.id.settings), (v, insets) -> {
//            v.setPadding(Application.paddingLeft, Application.paddingTop, Application.paddingRight, Application.paddingBottom);
//            return insets;
//        });
//
//        final var insetsController = activity.getWindow().getInsetsController();
//        if (insetsController != null) {
//            insetsController.hide(WindowInsets.Type.systemBars());
//            insetsController.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
//        }
//
//        final var voiceSettingsButton = activity.findViewById(R.id.voice_settings_button);
//        voiceSettingsButton.setOnClickListener(v -> setVoiceSettings(activity, savedInstanceState));
//
//        activity.getOnBackPressedDispatcher().addCallback(activity, new OnBackPressedCallback(true) {
//            @Override
//            public void handleOnBackPressed() {
//                setMain(activity, savedInstanceState);
//            }
//        });
////        activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY, () -> setMain(activity));
//    }
//
//    public static void setVoiceSettings(MainActivity activity, Bundle savedInstanceState) {
//        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
//        activity.setContentView(R.layout.voice_settings_view);
//        Application.currentActivity = new WeakReference<>(activity);
//        SettingsManager.Instance.refreshSettingsPage("voice", activity.findViewById(R.id.voice_settings_list));
//
//        activity.getOnBackPressedDispatcher().addCallback(activity, new OnBackPressedCallback(true) {
//            @Override
//            public void handleOnBackPressed() {
//                setSettings(activity, savedInstanceState);
//            }
//        });
////        activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_OVERLAY, () -> setSettings(activity));
//    }
}
