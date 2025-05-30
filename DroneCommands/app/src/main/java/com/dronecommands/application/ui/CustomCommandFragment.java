package com.dronecommands.application.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dronecommands.R;
import com.dronecommands.application.Application;
import com.dronecommands.customCommands.AddUserCommandActivity;
import com.dronecommands.customCommands.CommandStorageManager;
import com.dronecommands.customCommands.UserCommandListAdapter;
import com.dronecommands.customCommands.UserDefinedCommand;
import com.dronecommands.localization.LocalizationManager;
import com.dronecommands.tutorial.Tutorial;
import com.getkeepsafe.taptargetview.TapTarget;
import com.getkeepsafe.taptargetview.TapTargetSequence;

import java.util.Collections;
import java.util.List;

public class CustomCommandFragment extends Fragment {

    private RecyclerView commandListRecycler;
    private CommandStorageManager storageManager;
    private Button addCommandButton;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_view_user_commands, container, false); // Reuse the same layout
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        commandListRecycler = view.findViewById(R.id.commandListRecycler);
        addCommandButton = view.findViewById(R.id.addCommandButton);
        addCommandButton.setText(LocalizationManager.getString("add_command_btn"));
        storageManager = new CommandStorageManager(requireContext());

        if (commandListRecycler != null) {
            commandListRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        }

        if (addCommandButton != null) {
            addCommandButton.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(requireContext(), AddUserCommandActivity.class));
                } catch (Exception e) {
                    Log.e("CustomCommandFragment", "Failed to start AddUserCommandActivity", e);
                }
            });
        }

        refreshCommands();
        new CustomCommandTutorial().start();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshCommands();
    }

    private void refreshCommands() {
        List<UserDefinedCommand> updatedList = storageManager != null ? storageManager.loadCommandList() : Collections.emptyList();
        if (updatedList == null) updatedList = Collections.emptyList();

        if (commandListRecycler != null) {
            UserCommandListAdapter adapter = new UserCommandListAdapter(updatedList);
            commandListRecycler.setAdapter(adapter);
        }
    }

    public static class CustomCommandTutorial extends Tutorial {

        private static boolean isTutorialShown = false;
        int ADD_COMMAND_ID = R.id.addCommandButton;
        String ADD_COMMAND_TITLE = LocalizationManager.getString("add_command_title");
        String ADD_COMMAND_TEXT = LocalizationManager.getString("add_command_text");

        private void start() {

            if (!isTutorialShown) {

                new TapTargetSequence(Application.currentActivity.get())
                        .targets(
                                customTarget(ADD_COMMAND_ID, ADD_COMMAND_TITLE, ADD_COMMAND_TEXT))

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

