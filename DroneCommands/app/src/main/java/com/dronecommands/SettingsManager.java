package com.dronecommands;

import android.content.Context;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

public enum SettingsManager {
    Instance;

    public interface Nameable {
        String getName();
    }

    public static class Setting {
        String description;
        Class<?> option;
        int value;

        public Setting(String description, Enum<?> value) {
            this.description = description;
            this.option = value.getClass();
            this.value = value.ordinal();
        }
    }

    final Map<String, Map<String, Setting>> settings = Map.of(
            "Voice",
            Map.of("Voice Model", new Setting(
                            "The model to be used to recognize the voice of the user",
                            VoiceRecorder.VoiceModel.Vosk
                    ),
                    "Language", new Setting(
                            "The language to be used in the model",
                            VoiceRecorder.VoiceLanguage.Turkish
                    )
            )
    );

    public void addAllSettings(String setting_page_name, LinearLayout container, Context context, Map<String, Consumer<Object>> selection_callbacks) {
        var setting_page = settings.get(setting_page_name);
        for (var setting_name : getSortedKeys(setting_page)) {
            var setting = setting_page.get(setting_name);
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
            ((LinearLayout.LayoutParams) (name_desc_container.getLayoutParams())).weight = 0.7f;

            var name = new TextView(context);
            name_desc_container.addView(name);
            name.getLayoutParams().width = LinearLayout.LayoutParams.MATCH_PARENT;
            name.getLayoutParams().height = LinearLayout.LayoutParams.WRAP_CONTENT;
            name.setText(setting_name);
            name.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);

            var desc = new TextView(context);
            name_desc_container.addView(desc);
            desc.getLayoutParams().width = LinearLayout.LayoutParams.MATCH_PARENT;
            desc.getLayoutParams().height = LinearLayout.LayoutParams.WRAP_CONTENT;
            desc.setText(setting.description);
            desc.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);

            var spinner = getMultipleChoiceSpinner(setting, context, selection_callbacks.get(setting_name));
            line.addView(spinner);
            spinner.getLayoutParams().width = 0;
            spinner.getLayoutParams().height = LinearLayout.LayoutParams.MATCH_PARENT;
            ((LinearLayout.LayoutParams) (spinner.getLayoutParams())).weight = 0.3f;
        }
    }

    private static String[] getNamesOfEnum(Class<? extends Enum<?>> e) {
        return Arrays.stream(e.getEnumConstants()).map(Enum::name).toArray(String[]::new);
    }

    private String[] getAllChoices(Class<?> choices) {
        if (!choices.isEnum()) {
            throw new IllegalArgumentException("Given class " + choices + " is not an enum");
        }
        if (!Nameable.class.isAssignableFrom(choices)) {
            return getNamesOfEnum((Class<? extends Enum<?>>) choices);
        } else {
            var values = Objects.requireNonNull(choices.getEnumConstants());
            var ret = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                ret[i] = ((Nameable) values[i]).getName();
            }
            return ret;
        }
    }

    private Spinner getMultipleChoiceSpinner(Setting setting, Context context, Consumer<Object> selection_callback) {
        var box = new Spinner(context);
        var choice_array = getAllChoices(setting.option);
        var adapter = new ArrayAdapter<>(context, R.layout.spinner_view, choice_array);
        box.setAdapter(adapter);
        box.setSelection(setting.value);
        box.setOnItemSelectedListener(
                new Spinner.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        var new_value = setting.option.getEnumConstants()[position];
                        setting.value = position;
                        if (selection_callback != null) {
                            selection_callback.accept(new_value);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {

                    }
                }
        );
        return box;
    }

    private String[] getSortedKeys(Map<String, ?> dict) {
        var ret = dict.keySet().toArray(new String[0]);
        Arrays.sort(ret);
        return ret;
    }
}
