package com.dronecommands.customCommands;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.dronecommands.pipeline.OnlineConversionPipeline;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CommandStorageManager {

    public static final String KEY_COMMAND_LIST = "command_list";
    public static final String PREF_NAME = "user_defined_commands";
    private static final String TAG = "CommandStorageManager";

    private SharedPreferences sharedPreferences;
    private Gson gson;

    public CommandStorageManager(Context context) {
        try {
            this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            this.gson = new Gson();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing CommandStorageManager", e);
        }
    }

    public void saveCommandList(List<UserDefinedCommand> commandList) {
        try {
            if (commandList != null && sharedPreferences != null && gson != null) {
                String json = gson.toJson(commandList);
                sharedPreferences.edit().putString(KEY_COMMAND_LIST, json).apply();

                // Pipelines should update their custom method data.
                // Online pipeline updates their custom tool pairs.
                Objects.requireNonNull(OnlineConversionPipeline.getInstance()).updateCustomTools(json);

                // TODO Toghrul
                //OfflineConversionPipeline.getInstance().updateCustomTools(json);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving command list", e);
        }
    }

    public List<UserDefinedCommand> loadCommandList() {
        try {
            if (sharedPreferences != null) {
                String json = sharedPreferences.getString(KEY_COMMAND_LIST, null);
                if (json != null && gson != null) {
                    Type type = new TypeToken<List<UserDefinedCommand>>() {
                    }.getType();
                    List<UserDefinedCommand> list = gson.fromJson(json, type);
                    return (list != null) ? list : new ArrayList<>();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading command list", e);
        }
        return new ArrayList<>();
    }

    public void addCommand(UserDefinedCommand command) {
        try {
            if (command != null) {
                List<UserDefinedCommand> commandList = loadCommandList();
                commandList.add(command);
                saveCommandList(commandList);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error adding command", e);
        }
    }

    public void clearAllCommands() {
        try {
            if (sharedPreferences != null) {
                sharedPreferences.edit().remove(KEY_COMMAND_LIST).apply();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error clearing all commands", e);
        }
    }

    public void updateCommandAtIndex(int index, UserDefinedCommand updatedCommand) {
        try {
            List<UserDefinedCommand> commandList = loadCommandList();
            if (index >= 0 && index < commandList.size()) {
                commandList.set(index, updatedCommand);
                saveCommandList(commandList);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating command", e);
        }
    }


    public void deleteCommand(UserDefinedCommand commandToRemove) {
        try {
            if (commandToRemove != null) {
                List<UserDefinedCommand> list = loadCommandList();
                list.remove(commandToRemove);
                saveCommandList(list);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error deleting command", e);
        }
    }
}
