package com.dronecommands.customCommands;

import java.io.Serializable;

import java.util.HashMap;
import java.util.Map;

public class DroneCommand implements Serializable{

    private String actionName;
    private Map<String, Float> parameters;

    public DroneCommand() {
        this.parameters = new HashMap<>();
    }

    public DroneCommand(String actionName) {
        this.actionName = actionName;
        this.parameters = new HashMap<>();
    }

    public DroneCommand(String actionName, Map<String, Float> parameters) {
        this.actionName = actionName;
        this.parameters = parameters;
    }

    public String getActionName() {
        return actionName;
    }

    public void setActionName(String actionName) {
        this.actionName = actionName;
    }

    public Map<String, Float> getParameters() {
        return parameters;
    }

    public void setParameters(Map<String, Float> parameters) {
        this.parameters = parameters;
    }

    public void addParameter(String key, float value) {
        this.parameters.put(key, value);
    }
}

