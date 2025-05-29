package com.dronecommands.executor;

import android.util.Log;
import android.widget.Toast;

import com.dronecommands.application.Application;
import com.dronecommands.localization.LocalizationManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentLinkedQueue;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import me.friwi.tello4j.api.drone.TelloDrone;
import me.friwi.tello4j.api.drone.WifiDroneFactory;
import me.friwi.tello4j.api.state.StateListener;
import me.friwi.tello4j.api.state.TelloDroneState;
import me.friwi.tello4j.api.world.FlipDirection;
import me.friwi.tello4j.api.world.MovementDirection;
import me.friwi.tello4j.api.world.TurnDirection;

public class DroneCommandExecutor {
    private static final String TAG = "DroneCommandExecutor";
    private static DroneCommandExecutor instance = null;
    private final Queue<Runnable> commandQueue = new ConcurrentLinkedQueue<>();
    private final Map<String, DronePosition> locationMap = new HashMap<>(); // Stores named locations
    private final List<String> commandHistory = new ArrayList<>();
    private TelloDrone drone;
    private Timer keepAliveTimer;

    // Once the executor is created, connection to the drone is established.
    private DroneCommandExecutor() {
        processCommandQueue();
    }

    public static DroneCommandExecutor getInstance() {
        if (instance == null) {
            instance = new DroneCommandExecutor();
        }
        return instance;
    }

    private void queueDroneCommand(Runnable command) {
        commandQueue.add(command);
    }

    public void newDroneAndConnect() {

        if (drone != null) {

            if (drone.isConnected()) {
                drone.disconnect();
            }
            drone.close();
        }
        drone = new WifiDroneFactory().build();

        drone.addStateListener(new StateListener() {
            long lastUpdate = System.nanoTime();

            @Override
            public void onStateChanged(TelloDroneState oldState, TelloDroneState newState) {
                long currentTime = System.nanoTime();
                double dt = (currentTime - lastUpdate) / 1_000_000_000.0; // in seconds
                lastUpdate = currentTime;
                // SessionManager.getInstance().updatePosition(newState, dt);
            }
        });
        connect();
        setVideo(true);
    }


    /**
     * While connecting to the drone, turn cellular internet off since it prevents drone connection.
     * You can safely open it after drone connection is established.
     */

    @Tool("Establish a new drone connection.")
    public void connect() {
        queueDroneCommand(() -> {
            try {
                drone.connect();
                startKeepAliveTimer();
                SessionManager.getInstance().setDroneStatus("Idle");
                showToast(LocalizationManager.getString("connection_success"));
            } catch (Exception e) {
                Log.e(TAG, "Connection failed! Reason: " + e.getMessage());
                showToast(LocalizationManager.getString("connection_failed"));
            }
        });
    }

    @Tool("Drone takeoff")
    public void takeoff() {
        queueDroneCommand(() -> {
            try {
                drone.takeoff();
                SessionManager.getInstance().setDroneStatus("Flying");
                showToast(LocalizationManager.getString("takeoff_success"));
            } catch (Exception e) {
                Log.e(TAG, "Takeoff failed! Reason: " + e.getMessage());
                SessionManager.getInstance().setDroneStatus("Idle");
                showToast(LocalizationManager.getString("takeoff_failed"));
            }
        });
    }

    @Tool("Initiate drone landing.")
    public void land() {
        queueDroneCommand(() -> {
            try {
                drone.land();
                SessionManager.getInstance().setDroneStatus("Idle");
                showToast(LocalizationManager.getString("landing_success"));

            } catch (Exception e) {
                Log.e(TAG, "Landing failed! Reason: " + e.getMessage());
                SessionManager.getInstance().setDroneStatus("Flying");
                showToast(LocalizationManager.getString("landing_failed"));
            }
        });
    }

    @Tool("Executes a flip command.")
    public void flip(FlipDirection direction) {

        queueDroneCommand(() -> {
            try {
                drone.flip(direction);
            } catch (Exception e) {
                Log.e(TAG, "Error executing a flip command! Reason: " + e.getMessage());
                showToast(LocalizationManager.getString("flip_failed"));
            }
        });

    }

    @Tool("Returns the barometer value of the drone.")
    public void getBarometer() {

        queueDroneCommand(() -> {
            try {
                double baro = drone.fetchBarometer();
                Log.d(TAG, "Barometer value: " + baro);
                showToast(String.format(LocalizationManager.getString("barometer_success"), baro));
            } catch (Exception e) {
                Log.e(TAG, "Failed to get barometer value! Reason: " + e.getMessage());
                showToast(LocalizationManager.getString("barometer_failed"));
            }
        });

    }

    @Tool("Returns the temperature of the drone.")
    public void getTemperature() {
        queueDroneCommand(() -> {
            try {
                int temp = drone.fetchTemperature();
                Log.d(TAG, "Temperature: " + temp);
                showToast(String.format(LocalizationManager.getString("temp_success"), temp));
            } catch (Exception e) {
                Log.e(TAG, "Failed to get temperature! Reason: " + e.getMessage());
                showToast(LocalizationManager.getString("temp_failed"));
            }
        });

    }

    @Tool("Get height value of the drone.")
    public void getHeight() {
        queueDroneCommand(() -> {
            try {
                int height = drone.fetchHeight();
                Log.d(TAG, "Drone height: " + height);
                showToast(LocalizationManager.getString("height_success") + height);
            } catch (Exception e) {
                Log.e(TAG, "Failed to get height value! Reason: " + e.getMessage());
                showToast(LocalizationManager.getString("height_failed"));
            }

        });
    }

    @Tool("Get battery level.")
    public void getBattery() {
        queueDroneCommand(() -> {
            try {
                int battery = drone.fetchBattery();
                showToast(String.format(LocalizationManager.getString("battery_success"), battery));
                showToast("Battery level is " + battery);
            } catch (Exception e) {
                Log.e(TAG, "Failed to get battery level. Reason: " + e.getMessage());
                showToast(LocalizationManager.getString("battery_failed"));
            }
        });

    }

    @Tool("Get attitude values of the drone.")
    public void getAttitude() {

        queueDroneCommand(() -> {
            try {
                int[] result = drone.fetchAttitude();
                showToast(String.format(LocalizationManager.getString("attitude_success"), result[0], result[1], result[2]));
            } catch (Exception e) {
                Log.e(TAG, "Failed to get attitude value! Reason: " + e.getMessage());
                showToast(LocalizationManager.getString("attitude_failed"));
            }
        });


    }

    @Tool("Get drone speed.")
    public void getSpeed() {

        queueDroneCommand(() -> {
            try {
                double speed = drone.fetchSpeed();
                Log.d(TAG, "Drone speed is " + speed);
                showToast(LocalizationManager.getString("speed_success") + speed);
            } catch (Exception e) {
                Log.e(TAG, "Failed to get speed! Reason: " + e.getMessage());
                showToast(LocalizationManager.getString("speed_failed"));
            }
        });

    }

    @Tool("Get the motor time of the drone.")
    public void getTime() {

        queueDroneCommand(() -> {
            try {
                int motorTime = drone.fetchMotorTime();
                Log.d(TAG, "Motor time: " + motorTime);
                showToast(LocalizationManager.getString("time_success") + motorTime);
            } catch (Exception e) {
                Log.e(TAG, "Failed to get time! Reason: " + e.getMessage());
                showToast(LocalizationManager.getString("time_failed"));
            }
        });

    }

    @Tool("Executes a movement command.")
    public void move(MovementDirection direction, short distance) {
        if (distance < 20) {
            Log.e(TAG, "Move failed! Reason: Minimum distance for " + direction + " movement is 20 cm");
            showToast(LocalizationManager.getString("move_failed_1"));
            return;
        }

        queueDroneCommand(() -> {
            short remainingDistance = distance;
            while (remainingDistance > 0) {
                short step = (short) Math.min(remainingDistance, 500);
                try {
                    drone.moveDirection(direction, step);
                    SessionManager.getInstance().setLastCommand("Fly " + direction + " " + distance + " cm");
                    showToast(String.format(LocalizationManager.getString("move_success"), step));

                } catch (Exception e) {
                    Log.e(TAG, "Failed to move " + direction + "!" + " reason: " + e.getMessage());
                    showToast(LocalizationManager.getString("move_failed"));
                    break;
                }
                remainingDistance -= step;
            }
        });
    }

    @Tool("Executes a rotation/turn command.")
    public void rotate(TurnDirection direction, int degrees) {
        if (degrees < 1) {
            Log.d(TAG, "Minimum rotation " + direction + " is 1 degree");
            return;
        }

        queueDroneCommand(() -> {
            int remainingDegrees = degrees;
            while (remainingDegrees > 0) {
                int step = Math.min(remainingDegrees, 360);

                try {
                    drone.turn(direction, step);
                    SessionManager.getInstance().setLastCommand("Rotate " + direction + " " + degrees + "°");
                    showToast(String.format(LocalizationManager.getString("rotate_success"), step));

                } catch (Exception e) {
                    Log.e(TAG, "Failed to rotate " + direction + "! reason: " + e.getMessage());
                    showToast(LocalizationManager.getString("rotate_failed"));
                }
                remainingDegrees -= step;

            }
        });
    }


    @Tool("Fly at a curve according to the two given coordinates at given speed.")
    public void curve(int x1, int y1, int z1, int x2, int y2, int z2, @P("Drone speed in cm/s") int speed) {

        queueDroneCommand(() -> {
            try {
                drone.curve(x1, y1, z1, x2, y2, z2, speed);
            } catch (Exception e) {
                Log.e(TAG, "Curve command failed! Reason: " + e.getMessage());
                showToast(LocalizationManager.getString("curve_failed"));
            }
        });

    }


    @Tool("Set drone speed to given value in cm/s.")
    public void setSpeed(int speed) {

        if (speed > 100) {
            Log.e(TAG, "Requested drone speed is too high!");
            showToast(LocalizationManager.getString("speed_set_too_high"));
            return;
        } else if (speed < 10) {
            Log.e(TAG, "Requested drone speed is too low!");
            showToast(LocalizationManager.getString("speed_set_too_low"));
            return;
        }

        queueDroneCommand(() -> {
            try {
                drone.setSpeed(speed);
                showToast(String.format(LocalizationManager.getString("speed_set_success"), speed));
            } catch (Exception e) {
                Log.e(TAG, "Set drone speed failed! Reason: " + e.getMessage());
                showToast(LocalizationManager.getString("speed_set_failed"));
            }
        });
    }

    @Tool("Sets video stream on/off.")
    public void setVideo(boolean enabled) {
        queueDroneCommand(() -> {
            try {
                drone.setStreaming(enabled);
                Log.d(TAG, "Video stream " + (enabled ? "on!" : "off!"));
                showToast(LocalizationManager.getString(enabled ? "video_on_success" : "video_off_success"));
            } catch (Exception e) {
                Log.e(TAG, "Video stream " + (enabled ? "on" : "off") + " failed! Reason : " + e.getMessage());
                showToast(LocalizationManager.getString(enabled ? "video_on_failed" : "video_off_failed"));
            }
        });
    }

    // TODO testing
    @Tool("Move to the given point referred by its point name.")
    public void moveToPoint(@P("Name of the point") String pointName) {

        DronePosition target = getLocation(pointName);
        if (target == null) {
            Log.e(TAG, "Error: Location '" + pointName + "' not found.");
            showToast(String.format(LocalizationManager.getString("point_move_failed"), pointName));
            return;
        }

        Log.d(TAG, "Moving to point " + pointName);
        showToast(String.format(LocalizationManager.getString("point_move_success"), pointName));


        SessionManager sessionManager = SessionManager.getInstance();
        short pathX = (short) (target.getPosX() - sessionManager.getPosX());
        short pathY = (short) (target.getPosY() - sessionManager.getPosY());
        short pathZ = (short) (target.getPosZ() - sessionManager.getPosZ());


        // TODO: Test it before actually moving the drone.
        Log.d(TAG, "Target: {" + "pointName: " + pointName + ", pathX: " + pathX + ", pathY: " + pathY + ", pathZ: " + pathZ + "}");

        // move(pathX < 0 ? MovementDirection.LEFT : MovementDirection.RIGHT, pathX);
        // move(pathY < 0 ? MovementDirection.BACKWARD : MovementDirection.FORWARD, pathY);
        // move(pathZ < 0 ? MovementDirection.DOWN : MovementDirection.UP, pathZ);
    }


    @Tool("Set current point as given point name.")
    public void setLocation(@P("Name of the point") String pointName) {
        SessionManager sessionManager = SessionManager.getInstance();

        // Allow overwrites
        locationMap.put(pointName, new DronePosition(sessionManager.getPosX(), sessionManager.getPosY(), sessionManager.getPosZ()));
        showToast(String.format(LocalizationManager.getString("point_save_success"), pointName));
    }


    // This is called only ONCE!
    private synchronized void processCommandQueue() {
        new Thread(() -> {

            while (!Thread.interrupted()) {
                Runnable command = commandQueue.poll();
                if (command != null) {
                    try {
                        command.run();
                        Thread.sleep(2000); // is this necessary? No idea.
                    } catch (Exception e) {
                        Log.d(TAG, "Error executing drone command");
                    }
                }
            }
        }).start();
    }


    // Retrieve a location
    public DronePosition getLocation(String name) {
        return locationMap.get(name);
    }

    private void logCommand(String command) {
        commandHistory.add(command);
        if (commandHistory.size() > 50) { // Limit history to last 50 commands
            commandHistory.remove(0);
        }
        Log.d(TAG, "Command Logged: " + command);
    }


    private void showToast(String message) {
        Application.currentActivity.get().runOnUiThread(new ToastExecutor(message));
    }

    private void startKeepAliveTimer() {
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                getBattery();
            }
        };
        keepAliveTimer = new Timer();
        keepAliveTimer.schedule(timerTask, 5000, 5000);
    }

    private class ToastExecutor implements Runnable {

        private final String message;

        ToastExecutor(String message) {
            this.message = message;
        }

        @Override
        public void run() {
            Toast.makeText(Application.currentActivity.get(), message, Toast.LENGTH_SHORT).show();
        }
    }

}
