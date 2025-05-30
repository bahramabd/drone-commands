package com.dronecommands.application.ui;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.dronecommands.R;
import com.dronecommands.application.Application;
import com.dronecommands.localization.LocalizationManager;
import com.dronecommands.tutorial.Tutorial;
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

        final Button searchButton = view.findViewById(R.id.settings_search_button);
        searchButton.setText(LocalizationManager.getString("search_btn"));
        searchButton.setOnClickListener(v -> activity.getSupportFragmentManager()
                .beginTransaction()
                .remove(this)
                .replace(R.id.main, new SearchFragment())
                .addToBackStack(null)
                .commit());
        final Button customCommandButton = view.findViewById(R.id.custom_command_button);
        customCommandButton.setText(LocalizationManager.getString("custom_command_btn"));
        customCommandButton.setOnClickListener(v -> activity.getSupportFragmentManager()
                .beginTransaction()
                .remove(this)
                .replace(R.id.main, new CustomCommandFragment())
                .addToBackStack(null)
                .commit());


        final Button voiceSettingsButton = view.findViewById(R.id.voice_settings_button);
        voiceSettingsButton.setText(LocalizationManager.getString("voice_settings_btn"));
        voiceSettingsButton.setOnClickListener(v -> activity.getSupportFragmentManager()
                .beginTransaction()
                .remove(this)
                .replace(R.id.main, new VoiceSettingsFragment())
                .addToBackStack(null)
                .commit());

        final Button videoSettingsButton = view.findViewById(R.id.video_settings_button);
        videoSettingsButton.setText(LocalizationManager.getString("video_settings_btn"));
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


    public static class SettingsTutorial extends Tutorial {

        private static boolean isTutorialShown = false;
        int VOICE_SETTINGS_ID = R.id.voice_settings_button;
        String VOICE_SETTINGS_TITLE = LocalizationManager.getString("voice_title");
        String VOICE_SETTINGS_TEXT = LocalizationManager.getString("voice_text");
        int SEARCH_SETTINGS_ID = R.id.settings_search_button;
        String SEARCH_SETTINGS_TITLE = LocalizationManager.getString("search_title");
        String SEARCH_SETTINGS_TEXT = LocalizationManager.getString("search_text");
        int VIDEO_SETTINGS_ID = R.id.video_settings_button;
        String VIDEO_SETTINGS_TITLE = LocalizationManager.getString("video_title");
        String VIDEO_SETTINGS_TEXT = LocalizationManager.getString("video_text");

        int CUSTOM_COMMAND_ID = R.id.custom_command_button;
        String CUSTOM_COMMAND_TITLE = LocalizationManager.getString("custom_command_title");
        String CUSTOM_COMMAND_TEXT = LocalizationManager.getString("custom_command_text");

        private void start() {

            if (!isTutorialShown) {

                new TapTargetSequence(Application.currentActivity.get())
                        .targets(
                                customTarget(SEARCH_SETTINGS_ID, SEARCH_SETTINGS_TITLE, SEARCH_SETTINGS_TEXT),
                                customTarget(VOICE_SETTINGS_ID, VOICE_SETTINGS_TITLE, VOICE_SETTINGS_TEXT),
                                customTarget(VIDEO_SETTINGS_ID, VIDEO_SETTINGS_TITLE, VIDEO_SETTINGS_TEXT),
                                customTarget(CUSTOM_COMMAND_ID, CUSTOM_COMMAND_TITLE, CUSTOM_COMMAND_TEXT))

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
