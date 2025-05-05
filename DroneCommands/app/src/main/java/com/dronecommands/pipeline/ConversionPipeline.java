package com.dronecommands.pipeline;

public interface ConversionPipeline {
    public void textToCommand(String text);

    public void runCustomCommandFromJson(String jsonString);


    // Called at each custom command update.
    public void updateCustomTools(String commandJson);
}
