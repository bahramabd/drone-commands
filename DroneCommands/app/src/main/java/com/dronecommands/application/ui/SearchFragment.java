package com.dronecommands.application.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.dronecommands.R;
import com.dronecommands.algorithm.Text;
import com.dronecommands.application.SettingsManager;

public class SearchFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.search_results, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        final var allSettingsListView = (LinearLayout) view.findViewById(R.id.all_settings_list);
        final SettingsManager.SettingWithUi[][] allSettings = {SettingsManager.Instance.addAllSettings(allSettingsListView)};

        final var searchBox = (EditText) view.findViewById(R.id.search_box);
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                final var distances = Text.textDistances(
                        s.toString(),
                        allSettings[0],
                        SettingsManager.SettingWithUi::description,
                        new Text.LevenshteinDistance(
                                c -> 0,
                                c -> 1,
                                (a, b) -> 1,
                                false
                        )
                );
                allSettingsListView.removeAllViews();
                distances.sort(Text.DistancePair::compareTo);
                for (final var distance_setting : distances) {
                    allSettingsListView.addView(distance_setting.data().container());
                    Log.d("DISTANCE", "Distance to " + distance_setting.data().name() + ": " + distance_setting.distance());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
}
