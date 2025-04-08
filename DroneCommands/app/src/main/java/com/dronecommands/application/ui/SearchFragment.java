package com.dronecommands.application.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.dronecommands.R;
import com.dronecommands.application.SettingsManager;

import java.util.Arrays;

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
        final var allSettings = SettingsManager.Instance.addAllSettings(allSettingsListView);
        final boolean[] b = {false};

        final var searchBox = (EditText) view.findViewById(R.id.search_box);
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                allSettingsListView.removeAllViews();
                Arrays.sort(allSettings,
                        b[0]
                                ? (a, b) -> a.name().compareTo(b.name())
                                : (a, b) -> b.name().compareTo(a.name())
                );
                for (final var setting : allSettings) {
                    allSettingsListView.addView(setting.container());
                }
                b[0] = !b[0];
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
}
