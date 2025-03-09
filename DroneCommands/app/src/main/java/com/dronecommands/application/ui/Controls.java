package com.dronecommands.application.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.TextureView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.dronecommands.R;
import com.dronecommands.drone.TelloControl;
import com.dronecommands.drone.video.TelloVideoStreamer;
import com.dronecommands.drone.video.VideoStreamer;

import java.util.function.Consumer;

public final class Controls extends Fragment {
    private TelloControl control;
    private VideoStreamer streamer;
    private Button connectButton, takeoffButton, landButton, enableVideoButton, getBatteryButton, rotateButton;
    private TextureView videoTextureView;

    private static class Logger implements TelloControl.DroneCommandCallback {
        private final @Nullable Consumer<String> success_cb;
        private final @Nullable Consumer<String> error_cb;

        public Logger() {
            success_cb = null;
            error_cb = null;
        }

        public Logger(@Nullable Consumer<String> success_callback, @Nullable Consumer<String> error_callback) {
            success_cb = success_callback;
            error_cb = error_callback;
        }

        @Override
        public void onSuccess(String message) {
            Log.d("TELLO", message);
            if (success_cb != null) {
                success_cb.accept(message);
            }
        }

        @Override
        public void onError(String errorMessage) {
            Log.e("TELLO", errorMessage);
            if (error_cb != null) {
                error_cb.accept(errorMessage);
            }
        }
    }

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

        control = new TelloControl();
        streamer = new TelloVideoStreamer();

        connectButton = view.findViewById(R.id.btn_connect);
        takeoffButton = view.findViewById(R.id.btn_take_off);
        landButton = view.findViewById(R.id.btn_land);
        enableVideoButton = view.findViewById(R.id.btn_enable_video);
        getBatteryButton = view.findViewById(R.id.btn_get_battery);
        rotateButton = view.findViewById(R.id.btn_rotate_cw);
        videoTextureView = view.findViewById(R.id.video_texture_view);

        connectButton.setOnClickListener(v -> new Logger(m -> enableButtons(), null));

        takeoffButton.setOnClickListener(v -> control.takeOff(new Logger()));
        landButton.setOnClickListener(v -> control.land(new Logger()));
        enableVideoButton.setOnClickListener(v -> {
            control.enableVideoStream(new Logger());
            streamer.startVideoStream(videoTextureView);
        });
        getBatteryButton.setOnClickListener(v -> control.getBatteryStatus(new Logger()));
        rotateButton.setOnClickListener(v -> control.rotateCW(90, new Logger()));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        control.shutdown();
        streamer.stopVideoStream();
    }

    private void enableButtons() {
        takeoffButton.setEnabled(true);
        landButton.setEnabled(true);
        enableVideoButton.setEnabled(true);
        getBatteryButton.setEnabled(true);
        rotateButton.setEnabled(true);
    }
}
