package com.dronecommands.customCommands;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dronecommands.R;
import com.dronecommands.localization.LocalizationManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class AddUserCommandActivity extends AppCompatActivity {

    private static final String TAG = "AddUserCommandActivity";
    private EditText triggerPhraseInput;
    private RecyclerView actionRecyclerView;
    private Button saveButton;
    private List<ActionItemViewModel> actionItems;
    private ActionListAdapter adapter;
    private CommandStorageManager commandStorageManager;
    private boolean isEditMode = false;
    private int commandIndex = -1;
    private UserDefinedCommand existingCommand = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_add_user_command);

            // --- Step 1: Get edit information from intent ---
            isEditMode = getIntent().getBooleanExtra("edit_mode", false);
            commandIndex = getIntent().getIntExtra("command_index", -1);
            existingCommand = (UserDefinedCommand) getIntent().getSerializableExtra("existing_command");

            triggerPhraseInput = findViewById(R.id.triggerPhraseInput);
            actionRecyclerView = findViewById(R.id.actionRecyclerView);
            saveButton = findViewById(R.id.saveCommandButton);
            saveButton.setText(LocalizationManager.getString("save_command_btn"));

            commandStorageManager = new CommandStorageManager(this);
            Log.d(TAG, "Intent extras: edit_mode=" + getIntent().getBooleanExtra("edit_mode", false));

            // --- Step 2: Prepare action list ---
            actionItems = new ArrayList<>();
            List<String> availableActions = AvailableDroneActions.getAllActions();
            if (availableActions != null) {
                for (String action : availableActions) {
                    actionItems.add(new ActionItemViewModel(action));
                }
            }

            // --- Step 3: If editing, pre-fill data ---
            if (isEditMode && existingCommand != null) {
                triggerPhraseInput.setText(existingCommand.getTriggerPhrase());

                for (DroneCommand command : existingCommand.getDroneCommands()) {
                    for (ActionItemViewModel model : actionItems) {
                        if (model.getActionName().equals(command.getActionName())) {
                            model.setSelected(true);
                            for (Map.Entry<String, Float> entry : command.getParameters().entrySet()) {
                                if (AvailableDroneActions.PARAM_DIRECTION.equals(entry.getKey())) {
                                    model.setStringParam(entry.getKey(), String.valueOf(entry.getValue()));
                                } else {
                                    model.setFloatParam(entry.getKey(), entry.getValue());
                                }
                            }
                            break;
                        }
                    }
                }

                saveButton.setText(LocalizationManager.getString("save_command_button")); // Change button text if edit mode
            }

            // --- Step 4: Setup RecyclerView ---
            if (actionRecyclerView != null) {
                adapter = new ActionListAdapter(actionItems, this);
                actionRecyclerView.setLayoutManager(new LinearLayoutManager(this));
                actionRecyclerView.setAdapter(adapter);
            } else {
                Log.e(TAG, "RecyclerView not found (actionRecyclerView is null)");
            }

            // --- Step 5: Handle Save/Update button ---
            if (saveButton != null) {
                saveButton.setOnClickListener(v -> {
                    try {
                        saveUserDefinedCommand();
                    } catch (Exception e) {
                        Log.e(TAG, "Error saving user-defined command", e);
                        Toast.makeText(this, LocalizationManager.getString("save_fail"), Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Log.e(TAG, "Save button not found (saveButton is null)");
            }

            // new AddCommandTutorial(saveButton, triggerPhraseInput, this).start();

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
            Toast.makeText(this, LocalizationManager.getString("init_fail"), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveUserDefinedCommand() {
        try {
            if (triggerPhraseInput == null || actionItems == null || commandStorageManager == null) {
                Toast.makeText(this, LocalizationManager.getString("oops"), Toast.LENGTH_SHORT).show();
                return;
            }

            String trigger = triggerPhraseInput.getText().toString().trim();
            if (trigger.isEmpty()) {
                Toast.makeText(this, LocalizationManager.getString("trigger_empty"), Toast.LENGTH_SHORT).show();
                return;
            }

            List<DroneCommand> selectedCommands = new ArrayList<>();

            for (ActionItemViewModel item : actionItems) {
                if (item.isSelected()) {
                    DroneCommand command = new DroneCommand(item.getActionName());

                    List<String> requiredParams = AvailableDroneActions.getRequiredParameters(item.getActionName());
                    boolean missingParameter = false;

                    if (requiredParams != null) {
                        for (String param : requiredParams) {
                            if (param.equals(AvailableDroneActions.PARAM_DIRECTION)) {
                                String value = item.getStringParams().get(param);
                                if (value == null || value.trim().isEmpty()) {
                                    missingParameter = true;
                                    break;
                                } else {
                                    try {
                                        command.addParameter(param, Float.parseFloat(value));
                                    } catch (NumberFormatException e) {
                                        Toast.makeText(this, String.format(LocalizationManager.getString("param_invalid"), command.getActionName()), Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                }
                            } else {
                                Float value = item.getFloatParams().get(param);
                                if (value == null) {
                                    missingParameter = true;
                                    break;
                                } else {
                                    command.addParameter(param, value);
                                }
                            }
                        }
                    }

                    if (missingParameter) {
                        Toast.makeText(this, String.format(LocalizationManager.getString("param_incons"), item.getActionName()), Toast.LENGTH_SHORT).show();
                        return; // STOP saving if even one parameter is missing
                    }

                    selectedCommands.add(command);
                }
            }

            if (selectedCommands.isEmpty()) {
                Toast.makeText(this, LocalizationManager.getString("zero_action"), Toast.LENGTH_SHORT).show();
                return;
            }

            UserDefinedCommand userCommand = new UserDefinedCommand(trigger, selectedCommands);

            if (isEditMode && commandIndex >= 0) {
                commandStorageManager.updateCommandAtIndex(commandIndex, userCommand);
                Toast.makeText(this, LocalizationManager.getString("update_success"), Toast.LENGTH_SHORT).show();
            } else {
                commandStorageManager.addCommand(userCommand);
                Toast.makeText(this, LocalizationManager.getString("save_success"), Toast.LENGTH_SHORT).show();
            }

            finish(); // close the screen

        } catch (Exception e) {
            Log.e(TAG, "Error in saveUserDefinedCommand", e);
            Toast.makeText(this, LocalizationManager.getString("save_fail"), Toast.LENGTH_SHORT).show();
        }
    }

 /*public static class AddCommandTutorial extends Tutorial {

        static boolean isTutorialShown = false;
        final String SAVE_BUTTON_TITLE = "The final step";
        final String SAVE_BUTTON_TEXT = "Save your command by pressing this button.";

        final String INPUT_TITLE = "Your trigger phrase.";
        final String INPUT_TEXT = "It can be anything you want. And pick your commands below.";
        private final View saveButtonView;
        private final TextView inputView;
        private final Activity activity;

        AddCommandTutorial(View saveButtonView, TextView inputView, Activity activity) {
            this.saveButtonView = saveButtonView;
            this.inputView = inputView;
            this.activity = activity;
        }

        public void start() {

            if (!isTutorialShown) {

                new TapTargetSequence(activity)
                        .targets(customTarget(inputView, INPUT_TITLE, INPUT_TEXT),
                                customTarget(saveButtonView, SAVE_BUTTON_TITLE, SAVE_BUTTON_TEXT)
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
