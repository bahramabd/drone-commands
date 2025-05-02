package com.dronecommands.customCommands;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dronecommands.R;
import com.dronecommands.tutorial.Tutorial;
import com.getkeepsafe.taptargetview.TapTarget;
import com.getkeepsafe.taptargetview.TapTargetSequence;

import java.util.Collections;
import java.util.List;

public class ViewUserCommandsActivity extends AppCompatActivity {

    private static final String TAG = "ViewUserCommandsActivity";
    private RecyclerView commandListRecycler;
    private CommandStorageManager storageManager;
    private Button addCommandButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_view_user_commands);

            commandListRecycler = findViewById(R.id.commandListRecycler);
            addCommandButton = findViewById(R.id.addCommandButton);
            storageManager = new CommandStorageManager(this);

            if (commandListRecycler != null) {
                commandListRecycler.setLayoutManager(new LinearLayoutManager(this));
            } else {
                Log.e(TAG, "RecyclerView not found: commandListRecycler is null");
            }

            if (addCommandButton != null) {
                addCommandButton.setOnClickListener(v -> {
                    try {
                        startActivity(new Intent(this, AddUserCommandActivity.class));
                    } catch (Exception e) {
                        Log.e(TAG, "Failed to start AddUserCommandActivity", e);
                    }
                });
            } else {
                Log.e(TAG, "Button not found: addCommandButton is null");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
        }


    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            // Reload the command list every time the activity becomes active
            List<UserDefinedCommand> updatedList = storageManager != null ? storageManager.loadCommandList() : Collections.emptyList();
            if (updatedList == null) {
                updatedList = Collections.emptyList();
            }

            if (commandListRecycler != null) {
                UserCommandListAdapter adapter = new UserCommandListAdapter(updatedList);
                commandListRecycler.setAdapter(adapter);
             //   new TestTutorial(this, addCommandButton, commandListRecycler).start();
            } else {
                Log.e(TAG, "RecyclerView is null in onResume");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in onResume", e);
        }
    }


   /* private static class TestTutorial extends Tutorial {

        static boolean isTutorialShown = false;
        private final String ADD_COMMAND_TITLE = "Next step";
        private final String ADD_COMMAND_TEXT = "Click here to add your custom command.";

        private final String CUSTOM_COMMAND_TITLE = "Your commands";
        private final String CUSTOM_COMMAND_TEXT = "Edit and delete your commands.";
        private final Activity activity;
        private final Button addButton;
        private final View view;

        TestTutorial(Activity activity, Button addButton, View view) {
            this.activity = activity;
            this.addButton = addButton;
            this.view = view;
        }

        @Override
        protected void start() {
            if (!isTutorialShown) {

                new TapTargetSequence(activity)
                        .targets(customTarget(view, CUSTOM_COMMAND_TITLE, CUSTOM_COMMAND_TEXT),
                                customTarget(addButton, ADD_COMMAND_TITLE, ADD_COMMAND_TEXT)

                        )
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
    }*/


}
