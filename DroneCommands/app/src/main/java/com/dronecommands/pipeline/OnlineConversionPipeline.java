package com.dronecommands.pipeline;

import static com.dronecommands.pipeline.Secrets.OPENAI_API_KEY;
import static dev.langchain4j.model.openai.OpenAiChatModelName.GPT_4_O_MINI;

import android.util.Log;

import com.dronecommands.executor.DroneCommandExecutor;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;

public class OnlineConversionPipeline implements ConversionPipeline {

    private static final String TAG = "OnlineConversionPipeline";
    private static OnlineConversionPipeline instance = null;
    private final OpenAiChatModel model;
    private CommandExtractor extractor;

    private OnlineConversionPipeline() {
        // Create an OpenAI model
        model = OpenAiChatModel.builder()
                .apiKey(OPENAI_API_KEY)
                .modelName(GPT_4_O_MINI)
                .build();

        createExtractor();
    }


    /**
     * Global access point.
     **/
    public static OnlineConversionPipeline getInstance() {

        if (instance == null) {
            instance = new OnlineConversionPipeline();
        }
        return instance;
    }


    /**
     * Creates an extractor from scratch.
     **/
    public void createExtractor() {
        // This is the interface that runs the model.
        extractor = AiServices.builder(CommandExtractor.class)
                .chatLanguageModel(model)
                .tools(DroneCommandExecutor.getInstance()) // SDK commands
                .tools(CustomToolBuilder.getInstance().getCustomTools()) // Custom commands, if any.
                .build();
    }

    /**
     * Convert given text to command tool calls.
     * Tool calling is automatically made by the extractor.
     **/
    @Override
    public void textToCommand(String text) {
        String modelReply = extractor.extractCommands(text);
        Log.d(TAG, modelReply);
    }


    /**
     * Convert given json string to command tool calls.
     * Tool calling is automatically made by the extractor.
     **/
    @Override
    public void runCustomCommandFromJson(String jsonString) {
        extractor.extractCommandFromJson(jsonString);
    }


    /**
     * Gets called at start, and at each custom command update.
     **/
    @Override
    public void updateCustomTools(String commandJson) {
        CustomToolBuilder.getInstance().addCustomTools(commandJson);
        createExtractor();
    }

}
