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

public class MainFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.main_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        final var activity = Application.currentActivity.get();
        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);

        final Button settingsButton = view.findViewById(R.id.settings_button);
        settingsButton.setText(LocalizationManager.getString("settings_btn"));
        settingsButton.setOnClickListener(v ->
                activity.getSupportFragmentManager()
                        .beginTransaction()
                        .remove(this)
                        .replace(R.id.main, new SettingsFragment())
                        .addToBackStack(null)
                        .commit()
        );

        activity.getSupportFragmentManager()
                .beginTransaction()
                .add(R.id.controls_frame, new Controls())
                .add(R.id.voice_recorder_frame, new VoiceRecorderFragment(activity))
                .commit();

        new MainTutorial().start();
    }

    @Override
    public void onPause() {
        super.onPause();
        ((VideoSurface) getView().findViewById(R.id.video_surface)).stop();
    }

    @Override
    public void onResume() {
        super.onResume();
        ((VideoSurface) getView().findViewById(R.id.video_surface)).start();
    }

    public static class MainTutorial extends Tutorial {

        private static boolean isTutorialShown = false;
        final int SETTINGS_ID = R.id.settings_button;

        String SETTINGS_TITLE = LocalizationManager.getString("settings_title");
        String SETTINGS_TEXT = LocalizationManager.getString("settings_text");
        int RECORD_ID = R.id.voice_recorder_frame;
        String RECORD_TITLE = LocalizationManager.getString("record_title");
        String RECORD_TEXT = LocalizationManager.getString("record_text");

        private void start() {

            if (!isTutorialShown) {
                new TapTargetSequence(Application.currentActivity.get())
                        .targets(
                                customTarget(RECORD_ID, RECORD_TITLE, RECORD_TEXT),
                                // customTarget(CUSTOM_COMMAND_ID, CUSTOM_COMMAND_TITLE, CUSTOM_COMMAND_TEXT),
                                customTarget(SETTINGS_ID, SETTINGS_TITLE, SETTINGS_TEXT))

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
