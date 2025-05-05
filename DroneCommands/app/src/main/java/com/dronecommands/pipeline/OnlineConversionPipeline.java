package com.dronecommands.pipeline;

import static com.dronecommands.pipeline.Secrets.OPENAI_API_KEY;
import static dev.langchain4j.model.openai.OpenAiChatModelName.GPT_4_O_MINI;

import android.content.Context;
import android.util.Log;

import com.dronecommands.executor.DroneCommandExecutor;
import com.dronecommands.executor.ToastHandler;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;

public class OnlineConversionPipeline implements ConversionPipeline {

    private static final String TAG = "OnlineConversionPipeline";
    private static OnlineConversionPipeline instance = null;
    private CommandExtractor extractor;
    private OpenAiChatModel model;
    private DroneCommandExecutor executor;

    private OnlineConversionPipeline(ToastHandler handler, Context context) {
        // Create an OpenAI model
        model = OpenAiChatModel.builder()
                .apiKey(OPENAI_API_KEY)
                .modelName(GPT_4_O_MINI)
                .build();

        // Start the executor thread
        executor = DroneCommandExecutor.setInstance(handler, context);
    }

    // NOTE: call this once in mainActivity to pass handler and context. Afterwards you can use getInstance() instead.
    public static OnlineConversionPipeline setInstance(ToastHandler handler, Context context) {
        if (instance == null) {
            instance = new OnlineConversionPipeline(handler, context);
        }
        return instance;
    }

    public static OnlineConversionPipeline getInstance() {

        if (instance == null) {
            Log.e(TAG, "Do not use getInstance() before setInstance()!");
            return null;
        }
        return instance;
    }


    // Creates an extractor from scratch. Gets called at start, and at each command update.
    public void createExtractor() {
        // This is the interface that runs the model.
        extractor = AiServices.builder(CommandExtractor.class)
                .chatLanguageModel(model)
                .tools(executor) // SDK commands
                .tools(CustomToolBuilder.getInstance().getCustomTools()) // Custom commands, if any.
                .build();
    }

    /**
     * Convert given text to a command tool call.
     * Tool calling is automatically made by the extractor.
     **/
    @Override
    public void textToCommand(String text) {
        String modelReply = extractor.extractCommands(text);
        Log.d(TAG, modelReply);
    }

    @Override
    public void runCustomCommandFromJson(String jsonString) {
        extractor.extractCommandFromJson(jsonString);
    }

    @Override
    public void updateCustomTools(String commandJson) {
        CustomToolBuilder.getInstance().addCustomTools(commandJson);
        createExtractor();
    }

}
