package com.dronecommands.pipeline;

import android.content.Context;
import android.util.Log;

import com.dronecommands.executor.DroneCommandExecutor;
import com.dronecommands.executor.ToastHandler;
import com.dronecommands.pipeline.Predict;
import java.util.List;
import java.util.Map;

import me.friwi.tello4j.api.world.MovementDirection;
import me.friwi.tello4j.api.world.TurnDirection;


public class OfflineConversionPipeline implements ConversionPipeline {

    private static final String TAG = "OfflineConversionPipeline";
    private static OfflineConversionPipeline instance = null;
    private Predict predict;  // Reference to the Predict class
    private DroneCommandExecutor executor;

    // Constructor
    private OfflineConversionPipeline(ToastHandler handler, Context context) {
        // Initialize the Predict class with context
        predict = new Predict(context);

        // Start the executor thread for executing the commands
        executor = DroneCommandExecutor.setInstance(handler, context);
    }

    // NOTE: call this once in MainActivity to pass handler and context. Afterwards, you can use getInstance().
    public static OfflineConversionPipeline setInstance(ToastHandler handler, Context context) {
        if (instance == null) {
            instance = new OfflineConversionPipeline(handler, context);
        }
        return instance;
    }

    public static OfflineConversionPipeline getInstance() {
        if (instance == null) {
            Log.e(TAG, "Do not use getInstance() before setInstance()!");
            return null;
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

    public void drawSquare() {
        // Assume the drone is initially facing in the correct direction
        // (e.g., facing forward along one side of the square)
          //  executeCommand("move up", 150);

            executeCommand("move forward", 250);
            executeCommand("rotate cw", 90);
            executeCommand("move forward", 250);
            executeCommand("rotate cw", 90);
            executeCommand("move forward", 250);
            executeCommand("rotate cw", 90);
            executeCommand("move forward", 250);
            executeCommand("rotate cw", 90);
    }
    /**
     * Process the input text using the offline model and return the predicted commands.
     */
    @Override
    public void textToCommand(String text) {
        // Get predictions from the offline model
        Log.d(TAG, text);

        text = text.replace("hundred thirty five", "135");
        text = text.replace("fifty", "50");
        text = text.replace("ninety", "90");
        text = text.replace("hundred", "100");
        text = text.replace("seventy", "70");
        Log.d(TAG, text);

        if (text.contains("make square")){
            drawSquare();
            return;
        }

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



    @Override
    public void runCustomCommandFromJson(String jsonString) {
        // The offline model is not currently handling JSON commands directly, but we could extend it to do so.
        Log.e(TAG, "Offline model does not support custom command from JSON yet.");
    }

    @Override
    public void updateCustomTools(String commandJson) {

    }
}
