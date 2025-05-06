package com.dronecommands.application.ui;

import static com.dronecommands.customCommands.CommandStorageManager.KEY_COMMAND_LIST;
import static com.dronecommands.customCommands.CommandStorageManager.PREF_NAME;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.util.Log;
import android.view.WindowInsets;
import android.view.WindowInsetsController;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.dronecommands.R;
import com.dronecommands.application.Application;
import com.dronecommands.application.SettingsManager;
import com.dronecommands.executor.DroneCommandExecutor;
import com.dronecommands.executor.ToastHandler;
import com.dronecommands.logging.AppLogger;
import com.dronecommands.logging.LogUploader;
import com.dronecommands.pipeline.CustomToolBuilder;
import com.dronecommands.pipeline.OnlineConversionPipeline;
import com.dronecommands.pipeline.OfflineConversionPipeline;
import com.dronecommands.voice.VoiceRecorder;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.lang.ref.WeakReference;

public final class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Application.paddingLeft = v.getPaddingLeft();
            Application.paddingTop = v.getPaddingTop();
            Application.paddingRight = v.getPaddingRight();
            Application.paddingBottom = v.getPaddingBottom();
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        if (getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE) {
            var insetsController = getWindow().getInsetsController();
            if (insetsController != null) {
                insetsController.hide(WindowInsets.Type.systemBars());
                insetsController.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        }

        Application.currentActivity = new WeakReference<>(this);
        Application.settingPage.push(new WeakReference<>(null));

        VoiceRecorder.Instance.context = this;

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .add(R.id.main, new MainFragment())
                    .commit();
        }

        // Initialize the pipeline based on the current mode
        initializePipelineBasedOnMode();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Application.settingPage.pop();
    }

    // Method to initialize the correct pipeline based on the current mode
    public void initializePipelineBasedOnMode() {
        // Retrieve the current mode (either "online" or "offline")
        String currentMode = SettingsManager.getMode();  // Get the current mode

        // Check the mode and initialize the appropriate pipeline
        if ("offline".equals(currentMode)) {
            // Initialize the offline pipeline
            new Thread(this::initOfflinePipeline).start();
        } else if ("online".equals(currentMode)) {
            // Initialize the online pipeline
            new Thread(this::initPipeline).start();
        }
    }

    // Initialize the offline pipeline
    private void initOfflinePipeline() {
        ToastHandler toastHandler = new ToastHandler(this);
        DroneCommandExecutor executor = DroneCommandExecutor.setInstance(toastHandler, this);
        OfflineConversionPipeline offlinePipeline = OfflineConversionPipeline.setInstance(toastHandler, this);

        CustomToolBuilder toolBuilder = CustomToolBuilder.getInstance();

        JSONObject jo = new JSONObject();
        try {
            JSONObject rotateJson = new JSONObject();
            rotateJson.put("commandName", "rotate");
            rotateJson.put("direction", "clockwise");
            rotateJson.put("degrees", "90");

            JSONObject moveJson = new JSONObject();
            moveJson.put("commandName", "move");
            moveJson.put("direction", "left");
            moveJson.put("cm", "55");

            JSONObject landJson = new JSONObject();
            landJson.put("commandName", "land");

            JSONArray ja = new JSONArray();
            ja.put(rotateJson);
            ja.put(moveJson);
            ja.put(landJson);

            jo.put("commandSequence", ja);
//            toolBuilder.addCustomTool("tada", jo.toString());

        //offlinePipeline.textToCommand("tada");

        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }

    // Initialize text to command pipeline and also command executor.
    // Use a separate thread to call this function.
    private void initPipeline() {

        // Example usage:
        // Step 0: Create a toast handler (could not make it work)
        ToastHandler toastHandler = new ToastHandler(this);

        // Step 1: Initialize command executor thread.
        DroneCommandExecutor executor = DroneCommandExecutor.setInstance(toastHandler, this);

        // Step 2: Create an online pipeline instance
        OnlineConversionPipeline onlinePipeline = OnlineConversionPipeline.setInstance(toastHandler, this);

        // Step 3: Create custom tools before creating the extractor
        // Saved commands in previous and ongoing sessions are also retrieved during this (TODO).
        CustomToolBuilder toolBuilder = CustomToolBuilder.getInstance();


        toolBuilder.addCustomTools(
                getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                        .getString(KEY_COMMAND_LIST, null)
        );

        // Step 4: Create the extractor and our model is ready.
        onlinePipeline.createExtractor();

    }

    @Override
    protected void onStop() {
        super.onStop();
        try {
            File logFile = AppLogger.get().getLogFile();
            if (logFile != null && logFile.exists()) {
                // Upload to Firebase
            } else {
                Log.e("LogUploader", "File does not exist or is null");
            }
            LogUploader.uploadLogFile(this);
        } catch (Exception e) {
            Log.e("MainActivity", "Failed to upload log file", e);
        }
    }
}