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
import com.dronecommands.algorithm.Text;
import com.dronecommands.application.Application;
import com.dronecommands.application.SettingsManager;

import java.lang.ref.WeakReference;

public class SearchFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.search_results, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Application.editDistanceCalculator = new Text.DamerauLevenshteinDistance(
                c -> 0,
                c -> 1,
                (a, b) -> 1,
                (a, b) -> 1,
                false
        );

        final var allSettingsListView = (LinearLayout) view.findViewById(R.id.all_settings_list);
        Application.settingPage.push(new WeakReference<>(allSettingsListView));
        SettingsManager.Instance.addSettingsToContainer(
                SettingsManager.Instance.createSettings(null),
                Application.settingPage.peek().get()
        );

        final var searchBox = (EditText) view.findViewById(R.id.search_box);
        searchBox.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                Application.query = s.toString();
                SettingsManager.Instance.addSettingsToContainer(
                        SettingsManager.Instance.createSettings(Application.settingPriorityCalculator()),
                        Application.settingPage.peek().get()
                );
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Application.settingPage.pop();
        Application.query = null;
        Application.editDistanceCalculator = null;
    }
}
