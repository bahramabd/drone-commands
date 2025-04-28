package com.dronecommands.customCommands;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AvailableDroneActions {

    public static final String PARAM_DISTANCE = "distance"; // for cm movement
    public static final String PARAM_ANGLE = "angle";       // for rotation
    public static final String PARAM_SPEED = "speed";       // for velocity
    public static final String PARAM_DIRECTION = "direction"; // for flip direction
    public static final String PARAM_X = "x";
    public static final String PARAM_Y = "y";
    public static final String PARAM_Z = "z";

    public static List<String> getAllActions() {
        return new ArrayList<>(getActionParameterMap().keySet());
    }

    public static Map<String, List<String>> getActionParameterMap() {
        Map<String, List<String>> actions = new HashMap<>();

        // No-parameter commands
        actions.put("takeoff", new ArrayList<>());
        actions.put("land", new ArrayList<>());
        actions.put("emergency", new ArrayList<>());
        actions.put("streamon", new ArrayList<>());
        actions.put("streamoff", new ArrayList<>());
        actions.put("stop", new ArrayList<>());

        // Single-parameter commands
        actions.put("up", Arrays.asList(PARAM_DISTANCE));
        actions.put("down", Arrays.asList(PARAM_DISTANCE));
        actions.put("left", Arrays.asList(PARAM_DISTANCE));
        actions.put("right", Arrays.asList(PARAM_DISTANCE));
        actions.put("forward", Arrays.asList(PARAM_DISTANCE));
        actions.put("back", Arrays.asList(PARAM_DISTANCE));
        actions.put("cw", Arrays.asList(PARAM_ANGLE));  // clockwise
        actions.put("ccw", Arrays.asList(PARAM_ANGLE)); // counter-clockwise
        actions.put("flip", Arrays.asList(PARAM_DIRECTION));

        // Multi-parameter commands (basic)
        actions.put("go", Arrays.asList(PARAM_X, PARAM_Y, PARAM_Z, PARAM_SPEED));
        actions.put("curve", Arrays.asList("x1", "y1", "z1", "x2", "y2", "z2", PARAM_SPEED));

        return actions;
    }

    public static boolean requiresParameter(String actionName) {
        List<String> params = getActionParameterMap().get(actionName);
        return params != null && !params.isEmpty();
    }

    public static List<String> getRequiredParameters(String actionName) {
        return getActionParameterMap().getOrDefault(actionName, new ArrayList<>());
    }
}


