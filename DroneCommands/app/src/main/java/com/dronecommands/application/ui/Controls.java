package com.dronecommands.application.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.dronecommands.R;
import com.dronecommands.executor.DroneCommandExecutor;
import com.dronecommands.localization.LocalizationManager;

import java.util.Objects;

public final class Controls extends Fragment {
    private Button connectButton;
    private TextureView videoTextureView;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.controls_view, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setButtons(view);
        videoTextureView = view.findViewById(R.id.video_texture_view);

        connectButton.setOnClickListener(v -> {
            Objects.requireNonNull(DroneCommandExecutor.getInstance()).newDroneAndConnect();
        });

    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }


    private void setButtons(View view) {
        connectButton = view.findViewById(R.id.btn_connect);
        connectButton.setText(LocalizationManager.getString("connect_btn"));

    }

}
