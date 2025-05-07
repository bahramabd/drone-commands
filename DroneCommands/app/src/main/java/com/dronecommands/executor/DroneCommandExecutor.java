package com.dronecommands.executor;

import android.util.Log;
import android.widget.Toast;

import com.dronecommands.application.Application;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentLinkedQueue;

import dev.langchain4j.agent.tool.Tool;
import me.friwi.tello4j.api.drone.TelloDrone;
import me.friwi.tello4j.api.drone.WifiDroneFactory;
import me.friwi.tello4j.api.world.FlipDirection;
import me.friwi.tello4j.api.world.MovementDirection;
import me.friwi.tello4j.api.world.TurnDirection;

public class DroneCommandExecutor {
    private static final String TAG = "DroneCommandExecutor";
    private static DroneCommandExecutor instance = null;
    private final Queue<Runnable> commandQueue = new ConcurrentLinkedQueue<>();
    private final SessionManager sessionManager;
    private final Map<String, DronePosition> locationMap = new HashMap<>(); // Stores named locations
    private final List<String> commandHistory = new ArrayList<>();
    private TelloDrone drone;
    private Timer keepAliveTimer;

    // Once the executor is created, connection to the drone is established.
    private DroneCommandExecutor() {
        this.sessionManager = SessionManager.getInstance(Application.currentActivity.get());
        processCommandQueue();
    }

    public static DroneCommandExecutor getInstance() {
        if (instance == null) {
            instance = new DroneCommandExecutor();
        }
        return instance;
    }

    public void newDroneAndConnect() {
        this.drone = new WifiDroneFactory().build();
        connect();
        setVideo(true);
    }

    // Open the app without cellular internet since it prevents drone connection.
    // You can safely open it after drone connection is established.
    @Tool("Establish a new drone connection.")
    public void connect() {
        queueDroneCommand(() -> {
            try {
                drone.connect();
                startKeepAliveTimer();
                sessionManager.setDroneStatus("Idle");
                showToast("Connected!");
            } catch (Exception e) {
                Log.e(TAG, "Connection failed! Reason: " + e.getMessage());
                showToast("Connection failed! Try again.");
            }
        });
    }

    @Tool("Drone takeoff")
    public void takeoff() {
        queueDroneCommand(() -> {
            try {
                drone.takeoff();
                sessionManager.setDroneStatus("Flying");
                showToast("Taking off!");
            } catch (Exception e) {
                Log.e(TAG, "Takeoff failed! Reason: " + e.getMessage());
                sessionManager.setDroneStatus("Idle");
                showToast("Takeoff failed!");
            }
        });
    }

    @Tool("Initiate drone landing.")
    public void land() {
        queueDroneCommand(() -> {
            try {
                drone.land();
                sessionManager.setDroneStatus("Idle");
                showToast("Landing!");

            } catch (Exception e) {
                Log.e(TAG, "Landing failed! Reason: " + e.getMessage());
                sessionManager.setDroneStatus("Flying");
                showToast("Could not land!");
            }
        });
    }

    // TODO session manager
    @Tool("Executes a flip command.")
    public void flip(FlipDirection direction) {
        // TODO Flip logic
        try {
            drone.flip(direction);
        } catch (Exception e) {
            Log.e(TAG, "Error executing a flip command! Reason: " + e.getMessage());
            showToast("Flip failed!");
        }
    }

    @Tool("Returns the barometer value of the drone.")
    public void getBarometer() {

        queueDroneCommand(() -> {
            try {
                showToast("Barometer value is " + drone.fetchBarometer());
            } catch (Exception e) {
                Log.e(TAG, "Failed to get barometer value! Reason: " + e.getMessage());
                showToast("Failed to get barometer value!");
            }
        });

    }

    @Tool("Returns the temperature of the drone.")
    public void getTemp() {

        queueDroneCommand(() -> {
            try {
                showToast("Temperature: " + drone.fetchTemperature());
            } catch (Exception e) {
                Log.e(TAG, "Failed to get temperature! Reason: " + e.getMessage());
                showToast("Failed to get temperature!");
            }
        });

    }

    @Tool("Get height value of the drone.")
    public void getHeight() {

        queueDroneCommand(() -> {
            try {
                showToast("Drone height: " + drone.fetchHeight());
            } catch (Exception e) {
                Log.e(TAG, "Failed to get height value! Reason: " + e.getMessage());
                showToast("Failed to get height value!");
            }

        });
    }

    @Tool("Get battery level.")
    public void getBattery() {
        queueDroneCommand(() -> {
            try {
                showToast("Battery level is " + drone.fetchBattery());
            } catch (Exception e) {
                Log.e(TAG, "Failed to get battery level. Reason: " + e.getMessage());
                showToast("Failed to get battery level!");
            }
        });

    }

    @Tool("Get attitude values of the drone.")
    public void getAttitude() {

        queueDroneCommand(() -> {
            try {
                int[] result = drone.fetchAttitude();
                showToast("Attitude {x:" + result[0] + " y:" + result[1] + " z:" + result[2] + "}");
            } catch (Exception e) {
                Log.e(TAG, "Failed to get attitude value! Reason: " + e.getMessage());
                showToast("Failed to get attitude value!");
            }
        });


    }

    @Tool("Get drone speed.")
    public void getSpeed() {

        queueDroneCommand(() -> {
            try {
                showToast("Drone speed is " + drone.fetchSpeed());
            } catch (Exception e) {
                Log.e(TAG, "Failed to get speed! Reason: " + e.getMessage());
                showToast("Failed to get speed!");
            }
        });

    }

    @Tool("Get the motor time of the drone.")
    public void getTime() {

        queueDroneCommand(() -> {
            try {
                showToast("Motor time: " + drone.fetchMotorTime());
            } catch (Exception e) {
                Log.e(TAG, "Failed to get time! Reason: " + e.getMessage());
                showToast("Failed to get time!");
            }
        });

    }

    @Tool("Executes a movement command.")
    public void move(MovementDirection direction, short distance) {
        if (distance < 20) {
            Log.d(TAG, "Minimum distance for " + direction + " movement is 20 cm");
            return;
        }


        // TODO this does not account for positioning.
        final double latFactor = direction.equals(MovementDirection.RIGHT) ? 0.0001 : -0.0001;
        final double lonFactor = direction.equals(MovementDirection.FORWARD) ? 0.0001 : -0.0001;
        final double altFactor = direction.equals(MovementDirection.UP) ? 1 : -1;

        queueDroneCommand(() -> {
            short remainingDistance = distance;
            while (remainingDistance > 0) {
                short step = (short) Math.min(remainingDistance, 500);
                try {
                    drone.moveDirection(direction, step);
                    sessionManager.setLastCommand("Fly " + direction + " " + distance + " cm");
                    Log.d(TAG, "Drone moved " + direction + " " + step + " cm");

                    // Convert cm to lat/lon/alt change
                    double latChange = step * latFactor * 0.00001;
                    double lonChange = step * lonFactor * 0.00001;
                    double altChange = step * altFactor * 0.01;

                    sessionManager.updatePosition(latChange, lonChange, altChange, true);
                } catch (Exception e) {
                    Log.e(TAG, "Failed to move " + direction + "!" + " reason: " + e.getMessage());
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
                    sessionManager.setLastCommand("Rotate " + direction + " " + degrees + "°");
                    Log.d(TAG, "Drone rotated " + direction + " " + step + " degrees");

                } catch (Exception e) {
                    Log.d(TAG, "Failed to rotate " + direction + "! reason: " + e.getMessage());
                }
                remainingDegrees -= step;

            }
        });
    }

    // Utility methods
    private void queueDroneCommand(Runnable command) {
        commandQueue.add(command);
    }


    // TODO make it a tool
    public void handleGoToCommand(String command) {
        String pointName = command.replace("go to ", "").trim();

        if (pointName.isEmpty()) {
            Log.e(TAG, "Error: Missing location name for 'go to' command.");
            return;
        }

        DronePosition target = getLocation(pointName);
        if (target == null) {
            Log.e(TAG, "Error: Location '" + pointName + "' not found.");
            return;
        }

        // Get current position
        double currentLat = sessionManager.getLatitude();
        double currentLon = sessionManager.getLongitude();
        double currentAlt = sessionManager.getAltitude();

        Log.d(TAG, "Moving drone to " + pointName);

        // Call DroneCommandExecutor for actual movement
        moveDroneToTarget(currentLat, currentLon, currentAlt, target);
    }


    // TODO make it a tool
    public void moveDroneToTarget(double startLat, double startLon, double startAlt, DronePosition target) {
        double targetLat = target.getLatitude();
        double targetLon = target.getLongitude();
        double targetAlt = target.getAltitude();

        double latDifference = targetLat - startLat;
        double lonDifference = targetLon - startLon;
        double altDifference = targetAlt - startAlt;


        // TODO move commands

        Log.d(TAG, "Drone has moved to: " + targetLat + ", " + targetLon + ", " + targetAlt);
    }

    // TODO make it a tool
    public void handleSetLocationCommand(String command) {
        String pointName = command.replace("set this as ", "").trim();

        if (pointName.isEmpty()) {
            Log.e(TAG, "Error: Missing location name for 'set this as' command.");
            return;
        }

        double lat = sessionManager.getLatitude();
        double lon = sessionManager.getLongitude();
        double alt = sessionManager.getAltitude();
        setLocation(pointName, lat, lon, alt);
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

    // Save a location with a name
    public void setLocation(String name, double latitude, double longitude, double altitude) {
        locationMap.put(name, new DronePosition(latitude, longitude, altitude));
        Log.d(TAG, "Location '" + name + "' set at Lat: " + latitude + ", Lon: " + longitude + ", Alt: " + altitude);
    }

    private void logCommand(String command) {
        commandHistory.add(command);
        if (commandHistory.size() > 50) { // Limit history to last 50 commands
            commandHistory.remove(0);
        }
        Log.d(TAG, "Command Logged: " + command);
    }

    public void setVideo(boolean enabled) {
        queueDroneCommand(() -> {
            try {
                drone.setStreaming(enabled);
            } catch (Exception e) {
                Log.e(TAG, "Connection failed! Reason: " + e.getMessage());
            }
        });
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
