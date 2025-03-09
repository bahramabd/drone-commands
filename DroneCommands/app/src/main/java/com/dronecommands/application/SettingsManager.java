package com.dronecommands.application;

import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.dronecommands.R;
import com.dronecommands.voice.VoiceRecorder;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Consumer;

public enum SettingsManager {
    Instance;

    public interface Nameable {
        String getName();
    }

    public static class Setting {
        String name;
        String description;
        Class<?> option;
        int value;
        Consumer<Object> callback;

        public Setting(String name, String description, Enum<?> value, Consumer<Object> callback) {
            this.name = name;
            this.description = description;
            this.option = value.getClass();
            this.value = value.ordinal();
            this.callback = callback;
        }

        public <T> T getValue() {
            return (T) (option.getEnumConstants()[value]);
        }

        public void setValue(Enum<?> value) {
            this.option = value.getClass();
            this.value = value.ordinal();
        }
    }

    public static final class Settings {
        public static final class Voice {
            public static WeakReference<Context> context;
            public static WeakReference<LinearLayout> container;
            public static final Setting Model = new Setting(
                    "Model",
                    "The model to be used to recognize the voice of the user",
                    VoiceRecorder.VoiceModel.Vosk,
                    VoiceRecorder.Instance::changeModel
            );
            public static final Setting Language = new Setting(
                    "Language",
                    "The language to be recognized",
                    VoiceRecorder.VoskVoiceLanguage.English,
                    VoiceRecorder.Instance::setLanguage
            );
        }
    }

    public void refreshSettings(Class<?> setting_page) {
        try {
            var ctx = ((WeakReference<Context>) setting_page.getField("context").get(null)).get();
            var cont = ((WeakReference<LinearLayout>) setting_page.getField("container").get(null)).get();
            addAllSettings(setting_page, cont, ctx);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void addAllSettings(Class<?> setting_page, LinearLayout container, Context context)
            throws IllegalAccessException {
        var fields = setting_page.getDeclaredFields();
        container.removeAllViews();
        try {
            setting_page.getField("context").set(null, new WeakReference<>(context));
            setting_page.getField("container").set(null, new WeakReference<>(container));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        for (var setting_field : fields) {
            if (!setting_field.getType().equals(Setting.class)) {
                continue;
            }
            var setting = (Setting) setting_field.get(null);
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
            name.setText(setting.name);
            name.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);

            var desc = new TextView(context);
            name_desc_container.addView(desc);
            desc.getLayoutParams().width = LinearLayout.LayoutParams.MATCH_PARENT;
            desc.getLayoutParams().height = LinearLayout.LayoutParams.WRAP_CONTENT;
            desc.setText(setting.description);
            desc.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);

            var spinner = getMultipleChoiceSpinner(setting, context);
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

    private Spinner getMultipleChoiceSpinner(Setting setting, Context context) {
        var box = new Spinner(context);
        var choice_array = getAllChoices(setting.option);
        var adapter = new ArrayAdapter<>(context, R.layout.spinner_view, choice_array);
        box.setAdapter(adapter);
        box.setSelection(setting.value);
        box.setOnItemSelectedListener(
                new Spinner.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        var old_value = setting.getValue();
                        var new_value = setting.option.getEnumConstants()[position];
                        if (old_value.equals(new_value)) {
                            return;
                        }
                        setting.value = position;
                        if (setting.callback != null) {
                            setting.callback.accept(new_value);
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {

                    }
                }
        );
        return box;
    }
}
