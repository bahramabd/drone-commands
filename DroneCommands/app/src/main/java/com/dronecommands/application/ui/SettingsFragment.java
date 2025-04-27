package com.dronecommands.application.ui;

import android.content.pm.ActivityInfo;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.dronecommands.R;
import com.dronecommands.application.Application;
import com.getkeepsafe.taptargetview.TapTarget;
import com.getkeepsafe.taptargetview.TapTargetSequence;

import java.lang.ref.WeakReference;

public class SettingsFragment extends Fragment {


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.settings_view, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Application.settingPage.push(new WeakReference<>(null));

        final var activity = Application.currentActivity.get();
        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);

        final var searchButton = view.findViewById(R.id.settings_search_button);
        searchButton.setOnClickListener(v -> activity.getSupportFragmentManager()
                .beginTransaction()
                .remove(this)
                .replace(R.id.main, new SearchFragment())
                .addToBackStack(null)
                .commit());

        final var voiceSettingsButton = view.findViewById(R.id.voice_settings_button);
        voiceSettingsButton.setOnClickListener(v -> activity.getSupportFragmentManager()
                .beginTransaction()
                .remove(this)
                .replace(R.id.main, new VoiceSettingsFragment())
                .addToBackStack(null)
                .commit());

        final var videoSettingsButton = view.findViewById(R.id.video_settings_button);
        videoSettingsButton.setOnClickListener(v -> activity.getSupportFragmentManager()
                .beginTransaction()
                .remove(this)
                .replace(R.id.main, new VideoSettingsFragment())
                .addToBackStack(null)
                .commit());

        new SettingsTutorial().start();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Application.settingPage.pop();
    }


    public static class SettingsTutorial {

        private static boolean isTutorialShown = false;
        final int VOICE_SETTINGS_ID = R.id.voice_settings_button;
        final String VOICE_SETTINGS_TITLE = "Voice";
        final String VOICE_SETTINGS_TEXT = "Change online/offline mode and language settings.";

        final int SEARCH_SETTINGS_ID = R.id.settings_search_button;
        final String SEARCH_SETTINGS_TITLE = "All settings combined";
        final String SEARCH_SETTINGS_TEXT = "Use the search feature to find your preferred setting.";

        final int VIDEO_SETTINGS_ID = R.id.video_settings_button;
        final String VIDEO_SETTINGS_TITLE = "Video";
        final String VIDEO_SETTINGS_TEXT = "Video related settings goes here (duh)";

        private TapTarget customTarget(int id, String title, String text) {
            return TapTarget.forView(Application.currentActivity.get().findViewById(id), title, text)
                    // All options below are optional
                    .outerCircleColor(R.color.colorPrimary)             // Specify a color for the outer circle
                    .outerCircleAlpha(0.96f)                            // Specify the alpha amount for the outer circle
                    .targetCircleColor(R.color.colorTutorialBackground) // Specify a color for the target circle
                    .titleTextSize(30)                              // Specify the size (in sp) of the title text
                    .titleTextColor(R.color.colorHighlight)             // Specify the color of the title text
                    .descriptionTextSize(20)                        // Specify the size (in sp) of the description text
                    .descriptionTextColor(R.color.colorHighlight)       // Specify the color of the description text
                    .textColor(R.color.white)                           // Specify a color for both the title and description text
                    .textTypeface(Typeface.SANS_SERIF)                  // Specify a typeface for the text
                    .dimColor(R.color.colorTutorialBackground)          // If set, will dim behind the view with 30% opacity of the given color
                    .drawShadow(true)                                   // Whether to draw a drop shadow or not
                    .cancelable(false)                            // Whether tapping outside the outer circle dismisses the view
                    .tintTarget(true)                                   // Whether to tint the target view's color
                    .transparentTarget(true)                            // Specify whether the target is transparent (displays the content underneath)
                    // .icon(Drawable)                                  // Specify a custom drawable to draw as the target
                    .targetRadius(42);
        }

        private void start() {

            if (!isTutorialShown) {

                new TapTargetSequence(Application.currentActivity.get())
                        .targets(
                                customTarget(SEARCH_SETTINGS_ID, SEARCH_SETTINGS_TITLE, SEARCH_SETTINGS_TEXT),
                                customTarget(VOICE_SETTINGS_ID, VOICE_SETTINGS_TITLE, VOICE_SETTINGS_TEXT),
                                customTarget(VIDEO_SETTINGS_ID, VIDEO_SETTINGS_TITLE, VIDEO_SETTINGS_TEXT))

                        .listener(new TapTargetSequence.Listener() {
                            // This listener will tell us when interesting(tm) events happen in regards
                            // to the sequence
                            @Override
                            public void onSequenceFinish() {
                                isTutorialShown = true;
                            }

                            @Override
                            public void onSequenceStep(TapTarget lastTarget, boolean targetClicked) {
                                // Perform action for the current target
                            }

                            @Override
                            public void onSequenceCanceled(TapTarget lastTarget) {
                                // Boo
                            }
                        }).start();
            }

        }

    }
}
