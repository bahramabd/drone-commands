package com.dronecommands.customCommands;

import java.io.Serializable;

import java.util.ArrayList;
import java.util.List;

public class UserDefinedCommand implements Serializable{

    private String triggerPhrase;
    private List<DroneCommand> droneCommands;

    public UserDefinedCommand() {
        this.droneCommands = new ArrayList<>();
    }

    public UserDefinedCommand(String triggerPhrase) {
        this.triggerPhrase = triggerPhrase;
        this.droneCommands = new ArrayList<>();
    }

    public UserDefinedCommand(String triggerPhrase, List<DroneCommand> droneCommands) {
        this.triggerPhrase = triggerPhrase;
        this.droneCommands = droneCommands;
    }

    public String getTriggerPhrase() {
        return triggerPhrase;
    }

    public void setTriggerPhrase(String triggerPhrase) {
        this.triggerPhrase = triggerPhrase;
    }

    public List<DroneCommand> getDroneCommands() {
        return droneCommands;
    }

    public void setDroneCommands(List<DroneCommand> droneCommands) {
        this.droneCommands = droneCommands;
    }

    public void addDroneCommand(DroneCommand command) {
        this.droneCommands.add(command);
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        UserDefinedCommand other = (UserDefinedCommand) obj;
        return triggerPhrase.equals(other.triggerPhrase);
    }

    @Override
    public int hashCode() {
        return triggerPhrase.hashCode();
    }

}

