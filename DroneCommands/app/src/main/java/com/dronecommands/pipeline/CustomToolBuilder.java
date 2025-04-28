package com.dronecommands.pipeline;

import android.util.Log;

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


    // Load stored commands upon creation.
    private CustomToolBuilder() {
        loadCustomTools();
    }

    public static CustomToolBuilder getInstance() {
        if (instance == null) {
            instance = new CustomToolBuilder();
        }
        return instance;
    }

    public void addCustomTool(String commandName, String commandJson) {

        // First check if a command with the same name exists. If not, continue.
        if (customCommandNames.contains(commandName)) {
            return;
        } else {
            customCommandNames.add(commandName);
        }


        // This specifies the name of the tool. It takes no arguments.
        ToolSpecification toolSpecification = ToolSpecification.builder()
                .name(commandName)
                .description("Invoke upon receiving the command text '" + commandName + "'")
                .build();


        // This defines what to execute when the tool is called.
        // For online model, all we need is to pass the command list to the model directly
        // as a separate thread since it does networking.
        ToolExecutor toolExecutor = (toolExecutionRequest, memoryId) -> {
            new Thread(() -> {
                Objects.requireNonNull(OnlineConversionPipeline.getInstance()).runCustomCommandFromJson(commandJson);
            }).start();

            Log.d(TAG, "Command name '" + commandName + "' is called successfully");
            return "Command name '" + commandName + "' is called successfully";
        };

        toolPairs.put(toolSpecification, toolExecutor);
    }


    // Gets tool pairs to feed into the model
    public Map<ToolSpecification, ToolExecutor> getCustomTools() {
        return toolPairs;
    }


    //  Gets previously saved custom commands from SharedPreferences.
    public void loadCustomTools() {
        // TODO load existing tools
    }
}
