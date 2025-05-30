package com.dronecommands.pipeline;

import android.content.Context;
import android.util.Log;

import com.dronecommands.application.Application;
import com.dronecommands.executor.DroneCommandExecutor;

import java.util.List;
import java.util.Map;

import me.friwi.tello4j.api.world.MovementDirection;
import me.friwi.tello4j.api.world.TurnDirection;

import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.service.tool.ToolExecutor;

public class OfflineConversionPipeline implements ConversionPipeline {

    private static final String TAG = "OfflineConversionPipeline";
    private static OfflineConversionPipeline instance = null;
    private Predict predict;  // Reference to the Predict class

    private CommandExtractor extractor;


    // Constructor
    private OfflineConversionPipeline(Context context) {
        // Initialize the Predict class with context
        predict = new Predict(context);

    }

    // NOTE: call this once in MainActivity to pass handler and context. Afterwards, you can use getInstance().
    public static OfflineConversionPipeline getInstance() {
        if (instance == null) {
            instance = new OfflineConversionPipeline(Application.currentActivity.get());
        }
        return instance;
    }


    public void executeCommand(String command, int distanceOrDegrees) {
        if (command.contains("move")) {
            // Extract the direction and distance from the command
            MovementDirection direction = getMovementDirection(command);
            short distance = (short) distanceOrDegrees; // Assuming distance is passed as `distanceOrDegrees`

            // Execute the move command
            DroneCommandExecutor.getInstance().move(direction, distance);
            Log.d(TAG, "Executed move command: " + direction + " for distance " + distance);
        } else if (command.contains("rotate")) {
            // Extract the direction and degrees from the command
            TurnDirection turnDirection = command.contains("cw") ? TurnDirection.RIGHT : TurnDirection.LEFT;
            int degrees = distanceOrDegrees; // Assuming degrees is passed as `distanceOrDegrees`

            // Execute the rotate command
            DroneCommandExecutor.getInstance().rotate(turnDirection, degrees);
            Log.d(TAG, "Executed rotate command: " + turnDirection + " for degrees " + degrees);
        } else {
            Log.d(TAG, "Invalid command: " + command);
        }
    }

    /**
     * Process the input text using the offline model and return the predicted commands.
     */
    @Override
    public void textToCommand(String text) {
        // Get predictions from the offline model
        Log.d(TAG, text);

        text = WordToNumberConverter.convertNumberWordsInText(text);

        Log.d(TAG, text);

        List<Map<String, Object>> results = predict.predict(List.of(text));

        // Log the results (or do something else with them, like executing commands)
        Log.d(TAG, results.toString());

        // Now, we process the results and execute commands accordingly
        for (Map<String, Object> result : results) {

            if (result.containsKey("error")) {
                // Skip the current iteration if there is an error key
                continue;
            }

            String command = (String) result.get("command");
            Map<String, Object> parameters = (Map<String, Object>) result.get("parameters");

            // Check if the command contains the key (e.g., "up", "down", etc.)
            if (command.contains("takeoff")) {
                // Execute takeoff
                DroneCommandExecutor.getInstance().takeoff();
            } else if (command.contains("land")) {
                // Execute land
                DroneCommandExecutor.getInstance().land();
            } else if (command.contains("battery?")) {
                // Execute battery check
                DroneCommandExecutor.getInstance().getBattery();
            } else if (command.contains("speed?")) {
                // Execute speed check
                DroneCommandExecutor.getInstance().getSpeed();
            } else if (command.contains("up") || command.contains("down") ||
                    command.contains("forward") || command.contains("back") ||
                    command.contains("left") || command.contains("right")) {
                // Handle movement commands
                int distanceInt = (Integer) parameters.getOrDefault("distance", 0); // Get distance as Integer
                short distance = (short) distanceInt; // Convert to short
                MovementDirection direction = getMovementDirection(command);
                DroneCommandExecutor.getInstance().move(direction, distance);
            } else if (command.contains("cw") || command.contains("ccw")) {
                // Handle rotation commands
                int degrees = (int) parameters.getOrDefault("degrees", 90);  // Default to 90 degrees if not provided
                TurnDirection turnDirection = command.contains("cw") ? TurnDirection.RIGHT : TurnDirection.LEFT;
                DroneCommandExecutor.getInstance().rotate(turnDirection, degrees);
            } else {
                Log.d(TAG, "Unknown command: " + command);
            }
        }
    }

    // Helper method to map text-based movement commands to MovementDirection
    private MovementDirection getMovementDirection(String command) {
        if (command.contains("up")) {
            return MovementDirection.UP;
        } else if (command.contains("down")) {
            return MovementDirection.DOWN;
        } else if (command.contains("forward")) {
            return MovementDirection.FORWARD;
        } else if (command.contains("back")) {
            return MovementDirection.BACKWARD;
        } else if (command.contains("left")) {
            return MovementDirection.LEFT;
        } else if (command.contains("right")) {
            return MovementDirection.RIGHT;
        }
        throw new IllegalArgumentException("Invalid movement direction: " + command);
    }

    public void createExtractor() {
        // Create a local implementation of CommandExtractor for offline processing
        extractor = new CommandExtractor() {
            @Override
            public String extractCommands(String text) {
                Log.d(TAG, "Processing command with offline extractor: " + text);

                // Convert number words to digits
                String processedText = WordToNumberConverter.convertNumberWordsInText(text);

                // Check if this matches any custom commands first
                Map<ToolSpecification, ToolExecutor> customTools = CustomToolBuilder.getInstance().getCustomTools();

                StringBuilder result = new StringBuilder();
                int callCount = 1;
                boolean foundCustomCommand = false;

                // Check for custom commands
                for (Map.Entry<ToolSpecification, ToolExecutor> entry : customTools.entrySet()) {
                    String triggerPhrase = entry.getKey().name();
                    if (processedText.toLowerCase().contains(triggerPhrase.toLowerCase())) {
                        // Execute the custom command
                        entry.getValue().execute(null, null);
                        result.append("Called ").append(callCount++).append(": ").append(triggerPhrase).append("()\n");
                        foundCustomCommand = true;
                    }
                }

                // If no custom command found, use the offline prediction model
                if (!foundCustomCommand) {
                    List<Map<String, Object>> predictions = predict.predict(List.of(processedText));

                    for (Map<String, Object> prediction : predictions) {
                        if (prediction.containsKey("error")) {
                            continue;
                        }

                        String command = (String) prediction.get("command");
                        Map<String, Object> parameters = (Map<String, Object>) prediction.get("parameters");

                        // Execute the predicted command and log it
                        String toolCall = executeAndLogPredictedCommand(command, parameters);
                        if (!toolCall.isEmpty()) {
                            result.append("Called ").append(callCount++).append(": ").append(toolCall).append("\n");
                        }
                    }
                }

                if (result.length() == 0) {
                    return "No valid commands found in the text: " + text;
                }

                return result.toString().trim();
            }

            @Override
            public String extractCommandFromJson(String json) {
                Log.d(TAG, "Processing JSON command with offline extractor: " + json);

                try {
                    // Parse the JSON array similar to how CustomToolBuilder does it
                    com.google.gson.JsonArray jsonArray = com.google.gson.JsonParser.parseString(json).getAsJsonArray();

                    for (com.google.gson.JsonElement element : jsonArray) {
                        com.google.gson.JsonObject commandObj = element.getAsJsonObject();
                        String actionName = commandObj.get("actionName").getAsString();

                        // Execute based on action name
                        if ("takeoff".equals(actionName)) {
                            DroneCommandExecutor.getInstance().takeoff();
                        } else if ("land".equals(actionName)) {
                            DroneCommandExecutor.getInstance().land();
                        } else if ("move".equals(actionName)) {
                            com.google.gson.JsonObject params = commandObj.getAsJsonObject("parameters");
                            String direction = params.get("direction").getAsString();
                            int cm = params.get("cm").getAsInt();

                            MovementDirection movementDir = getMovementDirectionFromString(direction);
                            DroneCommandExecutor.getInstance().move(movementDir, (short) cm);
                        } else if ("rotate".equals(actionName)) {
                            com.google.gson.JsonObject params = commandObj.getAsJsonObject("parameters");
                            String direction = params.get("direction").getAsString();
                            int degrees = params.get("degrees").getAsInt();

                            TurnDirection turnDir = "cw".equals(direction) ? TurnDirection.RIGHT : TurnDirection.LEFT;
                            DroneCommandExecutor.getInstance().rotate(turnDir, degrees);
                        }
                    }

                    return "Custom command call successful";

                } catch (Exception e) {
                    Log.e(TAG, "Error parsing JSON command: " + e.getMessage());
                    return "Error parsing JSON command: " + e.getMessage();
                }
            }
        };
    }

    /**
     * Helper method to execute predicted commands and return the tool call string
     */
    private String executeAndLogPredictedCommand(String command, Map<String, Object> parameters) {
        try {
            if (command.contains("takeoff")) {
                DroneCommandExecutor.getInstance().takeoff();
                return "takeoff()";
            } else if (command.contains("land")) {
                DroneCommandExecutor.getInstance().land();
                return "land()";
            } else if (command.contains("battery?")) {
                DroneCommandExecutor.getInstance().getBattery();
                return "getBattery()";
            } else if (command.contains("speed?")) {
                DroneCommandExecutor.getInstance().getSpeed();
                return "getSpeed()";
            } else if (command.contains("up") || command.contains("down") ||
                    command.contains("forward") || command.contains("back") ||
                    command.contains("left") || command.contains("right")) {

                int distanceInt = (Integer) parameters.getOrDefault("distance", 20);
                short distance = (short) distanceInt;
                MovementDirection direction = getMovementDirection(command);

                DroneCommandExecutor.getInstance().move(direction, distance);
                return String.format("move(%s, %d)", direction.toString(), distance);

            } else if (command.contains("cw") || command.contains("ccw")) {
                int degrees = (int) parameters.getOrDefault("degrees", 90);
                TurnDirection turnDirection = command.contains("cw") ? TurnDirection.RIGHT : TurnDirection.LEFT;

                DroneCommandExecutor.getInstance().rotate(turnDirection, degrees);
                return String.format("rotate(%s, %d)", turnDirection.toString(), degrees);
            }

            return "";
        } catch (Exception e) {
            Log.e(TAG, "Error executing predicted command: " + e.getMessage());
            return "";
        }
    }

    /**
     * Helper method to convert string direction to MovementDirection enum
     */
    private MovementDirection getMovementDirectionFromString(String direction) {
        switch (direction.toLowerCase()) {
            case "up": return MovementDirection.UP;
            case "down": return MovementDirection.DOWN;
            case "forward": return MovementDirection.FORWARD;
            case "backward":
            case "back": return MovementDirection.BACKWARD;
            case "left": return MovementDirection.LEFT;
            case "right": return MovementDirection.RIGHT;
            default: throw new IllegalArgumentException("Invalid movement direction: " + direction);
        }
    }

    @Override
    public void runCustomCommandFromJson(String jsonString) {
        // The offline model is not currently handling JSON commands directly, but we could extend it to do so.
        extractor.extractCommandFromJson(jsonString);
    }

    @Override
    public void updateCustomTools(String commandJson) {
        CustomToolBuilder.getInstance().addCustomTools(commandJson);
        createExtractor();
    }
}
