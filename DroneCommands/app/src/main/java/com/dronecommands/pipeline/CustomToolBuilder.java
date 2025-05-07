package com.dronecommands.pipeline;

import static com.dronecommands.customCommands.CommandStorageManager.KEY_COMMAND_LIST;
import static com.dronecommands.customCommands.CommandStorageManager.PREF_NAME;

import android.content.Context;
import android.util.Log;

import com.dronecommands.application.Application;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.service.tool.ToolExecutor;

public class CustomToolBuilder {

    private static final String TAG = "CustomToolBuilder";
    private static CustomToolBuilder instance = null;
    private final Map<ToolSpecification, ToolExecutor> toolPairs = new HashMap<>();
    private final ArrayList<String> customCommandNames = new ArrayList<>();

    private CustomToolBuilder() {
        addCustomTools(
                Application.currentActivity
                        .get()
                        .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                        .getString(KEY_COMMAND_LIST, null)
        );
    }

    public static CustomToolBuilder getInstance() {
        if (instance == null) {
            instance = new CustomToolBuilder();

        }
        return instance;
    }

    public void addCustomTools(String commandJson) {

        // start from scratch (might be resource intensive don't care)
        toolPairs.clear();
        customCommandNames.clear();

        JsonArray json = JsonParser
                .parseString(commandJson)
                .getAsJsonArray();

        for (JsonElement element : json) {

            JsonObject object = element.getAsJsonObject();
            String commandList = object.get("droneCommands").toString();
            String triggerPhrase = object.get("triggerPhrase").toString().replace("\"", "");

            Log.d(TAG, "found triggerPhrase " + triggerPhrase);
            Log.d(TAG, "its commandList: " + commandList);

            // prevent duplicates (should not happen)
            if (customCommandNames.contains(triggerPhrase)) {
                continue;
            }

            customCommandNames.add(triggerPhrase);

            // This specifies the name of the tool. It takes no arguments.
            ToolSpecification toolSpecification = ToolSpecification.builder()
                    .name(triggerPhrase)
                    .description("Invoke upon receiving the command text '" + triggerPhrase + "'")
                    .build();


            // This defines what to execute when the tool is called.
            // For online model, all we need is to pass the command list to the model directly
            // as a separate thread since it does networking.
            ToolExecutor toolExecutor = (toolExecutionRequest, memoryId) -> {
                new Thread(() -> {
                    Objects.requireNonNull(OnlineConversionPipeline.getInstance()).runCustomCommandFromJson(commandList);
                }).start();

                Log.d(TAG, "Command name '" + triggerPhrase + "' is called successfully");
                return "Command name '" + triggerPhrase + "' is called successfully";
            };

            toolPairs.put(toolSpecification, toolExecutor);

        }

    }

    // Gets tool pairs to feed into the model
    public Map<ToolSpecification, ToolExecutor> getCustomTools() {
        return toolPairs;
    }
}
