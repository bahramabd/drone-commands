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
        final var allSettingsListView = (LinearLayout)view.findViewById(R.id.all_settings_list);

        final var allSettingsListView = (LinearLayout) view.findViewById(R.id.all_settings_list);
        final var allSettings = SettingsManager.Instance.addAllSettings(allSettingsListView);

        for(int i = 0; i < 100; i++) {
            final var txt = new TextView(view.getContext());
            txt.setText("zort: " + i);
            allSettingsListView.addView(txt);
        }
    }
}
