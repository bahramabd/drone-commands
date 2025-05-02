package com.dronecommands.customCommands;

import java.util.HashMap;
import java.util.Map;
import java.io.Serializable;
public class ActionItemViewModel implements Serializable {

    private String actionName;
    private boolean isSelected;
    private Map<String, Float> floatParams = new HashMap<>();
    private Map<String, String> stringParams = new HashMap<>();

    public ActionItemViewModel(String actionName) {
        this.actionName = actionName;
        this.isSelected = false;
    }

    public String getActionName() {
        return actionName;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }

    public void setFloatParam(String key, float value) {
        floatParams.put(key, value);
    }

    public Float getFloatParam(String key) {
        return floatParams.get(key);
    }

    public void setStringParam(String key, String value) {
        stringParams.put(key, value);
    }

    public String getStringParam(String key) {
        return stringParams.get(key);
    }

    public Map<String, Float> getFloatParams() {
        return floatParams;
    }

    public Map<String, String> getStringParams() {
        return stringParams;
    }
}