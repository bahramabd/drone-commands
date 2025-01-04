package com.dronecommands;

import android.content.Context;
import android.speech.tts.Voice;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.Objects;

public enum SettingsManager {
    Instance;

    public interface Nameable {
        String getName();
    }

    public enum VoiceModel implements Nameable {
        Vosk, Gladia;

        @Override
        public String getName() {
            switch (this) {
                case Vosk:
                    return "Vosk (Offline)";
                case Gladia:
                    return "Gladia (Online)";
            }
            return "";
        }
    }

    public static class Setting {
        String name;
        String description;
        Class<?> value;

        public Setting(String name, String description, Class<?> value) {
            this.name = name;
            this.description = description;
            this.value = value;
        }
    }

    final Setting[] settings = {
            new Setting(
                    "Voice Model",
                    "The model to be used to recognize the voice of the user",
                    VoiceModel.class
            )
    };

    public void addAllSettings(LinearLayout container, Context context) {
        for(var setting : settings) {
            var line = new LinearLayout(context);
            container.addView(line);
            line.getLayoutParams().width = LinearLayout.LayoutParams.MATCH_PARENT;
            line.getLayoutParams().height = LinearLayout.LayoutParams.WRAP_CONTENT;
            line.setOrientation(LinearLayout.HORIZONTAL);
            
            var name_desc_container = new LinearLayout(context);
            line.addView(name_desc_container);
            name_desc_container.setOrientation(LinearLayout.VERTICAL);
            name_desc_container.getLayoutParams().width = 0;
            name_desc_container.getLayoutParams().height = LinearLayout.LayoutParams.MATCH_PARENT;
            ((LinearLayout.LayoutParams)(name_desc_container.getLayoutParams())).weight = 0.7f;
            
            var name = new TextView(context);
            name_desc_container.addView(name);
            name.getLayoutParams().width = LinearLayout.LayoutParams.MATCH_PARENT;
            name.getLayoutParams().height = LinearLayout.LayoutParams.WRAP_CONTENT;
            name.setText(setting.name);

            var desc = new TextView(context);
            name_desc_container.addView(desc);
            desc.getLayoutParams().width = LinearLayout.LayoutParams.MATCH_PARENT;
            desc.getLayoutParams().height = LinearLayout.LayoutParams.WRAP_CONTENT;
            desc.setText(setting.description);
            
            var spinner = getMultipleChoiceSpinner(setting.value, context);
            line.addView(spinner);
            spinner.getLayoutParams().width = 0;
            spinner.getLayoutParams().height = LinearLayout.LayoutParams.MATCH_PARENT;
            ((LinearLayout.LayoutParams)(spinner.getLayoutParams())).weight = 0.3f;
            
        }
    }
    
    private String[] getAllChoices(Class<?> choices) {
        if(!choices.isEnum()) {
            throw new IllegalArgumentException("Given class " + choices + " is not an enum");
        }
        if(!Nameable.class.isAssignableFrom(choices)) {
            throw new IllegalArgumentException("Given class " + choices + " does not have names");
        }
        var values = Objects.requireNonNull(choices.getEnumConstants());
        var ret = new String[values.length];
        for(int i = 0; i < values.length; i++) {
            ret[i] = ((Nameable)values[i]).getName();
        }
        return ret;
    }
    
    private Spinner getMultipleChoiceSpinner(Class<?> choices, Context context) {
        var box = new Spinner(context);
        var choice_array = getAllChoices(choices);
        var adapter = new ArrayAdapter<>(context, R.layout.spinner_view, choice_array);
        box.setAdapter(adapter);
        return box;
    }
}
