package com.dronecommands.drone;

import android.util.Log;

import com.tello.Tello;
import com.tello.connection.impl.TelloController;

public final class TelloControl {

    private static final String TAG = "TelloControl";

    private Tello tello;
    private TelloController controller;

    public void connect(DroneCommandCallback callback) {
        new Thread(() -> {
            try {
                tello = new Tello();
                controller = tello.getController();
                controller.enterSDKMode();
                controller.enableVideoStream();
                Log.d(TAG, "Connected to the drone and entered SDK mode");
                callback.onSuccess("Connected to the drone!");
            } catch (Exception e) {
                Log.e(TAG, "Failed to connect", e);
                callback.onError("Failed to connect to the drone");
            }
        }).start();
    }

    public void takeOff(DroneCommandCallback callback) {
        executeCommand(() -> {
            if (controller.takeoff()) {
                callback.onSuccess("Drone is taking off!");
            } else {
                callback.onError("Takeoff failed!");
            }
        });
    }

    public void land(DroneCommandCallback callback) {
        executeCommand(() -> {
            if (controller.land()) {
                callback.onSuccess("Drone is landing!");
            } else {
                callback.onError("Landing failed!");
            }
        });
    }

    public void rotateCW(int degrees, DroneCommandCallback callback) {
        executeCommand(() -> {
            if (controller.rotate(degrees)) {
                callback.onSuccess("Drone rotated " + degrees + " degrees!");
            } else {
                callback.onError("Rotation failed!");
            }
        });
    }

    public void enableVideoStream(DroneCommandCallback callback) {
        executeCommand(() -> {
            if (controller.enableVideoStream()) {
                callback.onSuccess("Video stream enabled!");
            } else {
                callback.onError("Failed to enable video stream!");
            }
        });
    }

    public void getBatteryStatus(DroneCommandCallback callback) {
        executeCommand(() -> {
            int batteryLevel = controller.getBattery();
            if (batteryLevel >= 0) {
                callback.onSuccess("Battery level: " + batteryLevel + "%");
            } else {
                callback.onError("Failed to retrieve battery level.");
            }
        });
    }

    private void executeCommand(Runnable command) {
        new Thread(() -> {
            try {
                command.run();
            } catch (Exception e) {
                Log.e(TAG, "Command execution error", e);
            }
        }).start();
    }

    public void shutdown() {
        if (tello != null) {
            tello.shutdownGracefully();
        }
    }

    public interface DroneCommandCallback {
        void onSuccess(String message);

        void onError(String errorMessage);
    }
}
