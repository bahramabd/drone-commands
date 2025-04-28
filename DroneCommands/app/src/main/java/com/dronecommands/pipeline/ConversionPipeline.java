package com.dronecommands.pipeline;

public interface ConversionPipeline {
    public void textToCommand(String text);

    public void runCustomCommandFromJson(String jsonString);
}
