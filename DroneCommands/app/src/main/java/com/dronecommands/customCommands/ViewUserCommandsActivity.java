package com.dronecommands.customCommands;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.dronecommands.R;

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

}
