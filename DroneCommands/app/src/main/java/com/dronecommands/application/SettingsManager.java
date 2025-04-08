package com.dronecommands.application;

import android.content.Context;
import android.util.TypedValue;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.dronecommands.R;
import com.dronecommands.algorithm.Text;
import com.dronecommands.voice.VoiceRecorder;

import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public enum SettingsManager {
    Instance(
            new TreeMap<>(Map.of(
                    "voice", VoiceRecorder.PAGE,
                    "video", new SettingsPage(
                            "Video",
                            new TreeMap<>(Map.of(
                                    "framerate",
                                    new MultiChoice(
                                            "Framerate",
                                            "The framerate of the drone video",
                                            "30",
                                            new TreeMap<>(Map.of(
                                                    "30", new MultiChoice.Choice("30", ""),
                                                    "60", new MultiChoice.Choice("60", "")
                                            )),
                                            null
                                    )
                            ))
                    )
            ))
    );

    final TreeMap<String, SettingsPage> pages;

    SettingsManager(TreeMap<String, SettingsPage> pages) {
        this.pages = pages;
    }

    @SuppressWarnings("unchecked") // Even though the try-catch the compiler cannot see the check
    public <T extends Setting> T getSetting(String pageId, String settingId) {
        final var page = pages.get(pageId);
        if (page == null) {
            return null;
        }
        final var setting = page.settings.get(settingId);
        if (setting == null) {
            return null;
        }

        try {
            return (T) setting;
        } catch (ClassCastException e) {
            return null;
        }
    }

    public final ArrayList<SettingWithUi> createSettings(
            @Nullable final Transformer<SettingWithUi, Double> priorityCalculator
    ) {
        final var settings = new ArrayList<SettingWithUi>();
        for (final var pageId : pages.keySet()) {
            final var createdSettings = createSettings(null, pageId);
            settings.addAll(createdSettings);
        }
        if (priorityCalculator != null) {
            final var values = settings.stream()
                    .map(setting -> new Text.DistancePair<>(priorityCalculator.transform(setting), setting))
                    .collect(Collectors.toList());
            values.sort(Text.DistancePair::compareTo);

            final var ret = new ArrayList<SettingWithUi>();
            ret.ensureCapacity(values.size());
            for (final var value : values) {
                ret.add(value.data());
            }

            return ret;
        } else {
            return settings;
        }
    }

    @NonNull
    public final ArrayList<SettingWithUi> createSettings(
            @Nullable final Transformer<SettingWithUi, Double> priorityCalculator,
            @NonNull final String pageId
    ) {
        final var context = Application.currentActivity.get();
        if (context == null) {
            return new ArrayList<>();
        }

        final var page = pages.get(pageId);
        if (page == null) {
            throw new IllegalArgumentException(pageId + " is not a valid page id");
        }

        final var settings = new ArrayList<SettingWithUi>();
        settings.ensureCapacity(page.settings().size());

        for (final var setting : page.settings().values()) {
            final var line = new LinearLayout(context);
            line.setOrientation(LinearLayout.HORIZONTAL);

            final var nameDescContainer = new LinearLayout(context);
            line.addView(nameDescContainer);
            final var nameDescLayout = nameDescContainer.getLayoutParams();
            nameDescLayout.width = 0;
            nameDescLayout.height = LinearLayout.LayoutParams.MATCH_PARENT;
            nameDescContainer.setOrientation(LinearLayout.VERTICAL);
            ((LinearLayout.LayoutParams) nameDescLayout).weight = 0.7f;

            final var name = new TextView(context);
            nameDescContainer.addView(name);
            final var nameLayout = name.getLayoutParams();
            nameLayout.width = LinearLayout.LayoutParams.MATCH_PARENT;
            nameLayout.height = LinearLayout.LayoutParams.WRAP_CONTENT;
            name.setText(setting.name);
            name.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);

            final var desc = new TextView(context);
            nameDescContainer.addView(desc);
            final var descLayout = desc.getLayoutParams();
            descLayout.width = LinearLayout.LayoutParams.MATCH_PARENT;
            descLayout.height = LinearLayout.LayoutParams.WRAP_CONTENT;
            desc.setText(setting.description);
            desc.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);

            setting.add(line, context);
            settings.add(new SettingWithUi(setting.name, setting.description, line));
        }

        if (priorityCalculator != null) {
            final var values = settings.stream()
                    .map(setting -> new Text.DistancePair<>(priorityCalculator.transform(setting), setting))
                    .collect(Collectors.toList());
            values.sort(Text.DistancePair::compareTo);

            final var ret = new ArrayList<SettingWithUi>();
            ret.ensureCapacity(values.size());
            for (final var value : values) {
                ret.add(value.data());
            }

            return ret;
        } else {
            return settings;
        }
    }

    public final void addSettingsToContainer(
            @NonNull final ArrayList<SettingWithUi> settings,
            @NonNull final LinearLayout container
    ) {
        container.removeAllViews();
        for (final var setting : settings) {
            final var line = setting.container();
            container.addView(line);
            final var lineLayout = line.getLayoutParams();
            lineLayout.width = LinearLayout.LayoutParams.MATCH_PARENT;
            lineLayout.height = LinearLayout.LayoutParams.WRAP_CONTENT;
        }
    }

    public interface Transformer<From, To> {
        To transform(From source);
    }

    public record SettingWithUi(String name, String description, LinearLayout container) {

    }

    public static abstract sealed class Setting permits MultiChoice {
        final String name;
        final String description;
        final Consumer<Object> onChange;

        public Setting(String name, String description, Consumer<Object> onChange) {
            this.name = name;
            this.description = description;
            this.onChange = onChange;
        }

        public abstract void add(
                @NonNull final LinearLayout line,
                @NonNull final Context context
        );
    }

    public static final class MultiChoice extends Setting {
        TreeMap<String, Choice> choices;
        String currentChoice;

        public MultiChoice(String name, String description, String currentChoice, TreeMap<String, Choice> choices, Consumer<Object> onChange) {
            super(name, description, onChange);
            this.choices = choices;
            this.currentChoice = currentChoice;
        }

        public TreeMap<String, Choice> getChoices() {
            return choices;
        }

        public void setChoices(TreeMap<String, Choice> choices) {
            this.choices = choices;
        }

        public String getCurrentChoice() {
            return currentChoice;
        }

        public void setCurrentChoice(String currentChoice) {
            this.currentChoice = currentChoice;
        }

        @Override
        public void add(
                @NonNull final LinearLayout line,
                @NonNull final Context context
        ) {
            final var spinner = getSpinner(context);
            line.addView(spinner);
            final var spinnerLayout = spinner.getLayoutParams();
            spinnerLayout.width = 0;
            spinnerLayout.height = LinearLayout.LayoutParams.MATCH_PARENT;
            ((LinearLayout.LayoutParams) spinnerLayout).weight = 0.3f;
        }

        public Choice getChoice(@NonNull final String id) {
            return choices.get(id);
        }

        public void setChoice(@NonNull final String id, @NonNull final Choice choice) {
            choices.put(id, choice);
        }

        private Spinner getSpinner(@NonNull final Context context) {
            final var box = new Spinner(context);
            final var choiceArray =
                    choices.values()
                            .stream()
                            .map(choice -> choice.name + (choice.description.isEmpty() ? "" : " (" + choice.description + ")"))
                            .toArray();
            final var adapter = new ArrayAdapter<>(context, R.layout.spinner_view, choiceArray);
            box.setAdapter(adapter);
            box.setSelection(getChoicePosition(currentChoice));
            box.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    final var oldValue = currentChoice;
                    final var newValue = getId(position);
                    if (oldValue.equals(newValue)) {
                        return;
                    }
                    currentChoice = newValue;
                    if (onChange != null) {
                        onChange.accept(newValue);
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
            return box;
        }

        private int getChoicePosition(@NonNull final String id) {
            var i = 0;
            for (final var choice : choices.keySet()) {
                if (choice.equals(id)) {
                    return i;
                }
                i += 1;
            }
            return 0;
        }

        private @Nullable String getId(final int position) {
            var i = 0;
            for (final var choice : choices.keySet()) {
                if (i == position) {
                    return choice;
                }
                i += 1;
            }
            return null;
        }

        public record Choice(String name, String description) {
        }
    }

    public record SettingsPage(String name, TreeMap<String, Setting> settings) {
    }

}
