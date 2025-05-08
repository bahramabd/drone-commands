package com.dronecommands.executor;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.dronecommands.application.Application;

import java.util.Timer;
import java.util.TimerTask;

import me.friwi.tello4j.api.state.TelloDroneState;

public class SessionManager {
    private static final String TAG = "SessionManager";
    private static final String PREF_NAME = "DroneSessionPrefs";
    private Timer sessionSaveTimer;
    private boolean isTimerStart = false;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private String sessionId;
    private String droneStatus;
    private double posX;
    private double posY;
    private double posZ;
    private String lastCommand;
    private long lastUpdateTime;

    private SessionManager() {

        sharedPreferences = Application.currentActivity.get().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();

        // Load previous session data (if exists)
        loadSessionData();
        startSessionSaveTask(2000, 2000);

    }

    public static synchronized SessionManager getInstance() {
        return Holder.INSTANCE;
    }

    // Generate session ID based on time
    private String generateSessionId() {
        return "Session-" + System.currentTimeMillis();
    }

    // Load previous session from SharedPreferences
    private void loadSessionData() {
        this.sessionId = sharedPreferences.getString("sessionId", generateSessionId());
        this.droneStatus = sharedPreferences.getString("droneStatus", "Idle");
        this.posX = Double.longBitsToDouble(sharedPreferences.getLong("posX", 0));
        this.posY = Double.longBitsToDouble(sharedPreferences.getLong("posY", 0));
        this.posZ = Double.longBitsToDouble(sharedPreferences.getLong("posZ", 0));
        this.lastCommand = sharedPreferences.getString("lastCommand", "None");
        this.lastUpdateTime = sharedPreferences.getLong("lastUpdateTime", System.currentTimeMillis());

        Log.d(TAG, "Loaded previous session: " + sessionId);
    }

    public void updatePosition(TelloDroneState state, double dt) {
        posX += state.getSpeedX() * dt;
        posY += state.getSpeedY() * dt;
        posZ += state.getSpeedZ() * dt;

        if (posZ < 0) {
            Log.w(TAG, "Warning: Drone below start point: " + posZ);
        }

        Log.d(TAG, "Position Updated: posX=" + posX + ", posY=" + posY + ", posZ=" + posZ);
    }

    public void setDroneStatus(String status) {
        this.droneStatus = status;
        Log.d(TAG, "Drone Status Updated: " + status);
    }

    public double getPosX() {
        return posX;
    }

    public double getPosY() {
        return posY;
    }

    public double getPosZ() {
        return posZ;
    }

    public void setLastCommand(String command) {
        this.lastCommand = command;
        Log.d(TAG, "Last Command Set: " + command);
    }


    /**
     * Save session
     */
    public void saveSession() {
        editor.putString("sessionId", sessionId);
        editor.putString("droneStatus", droneStatus);
        editor.putLong("posX", Double.doubleToRawLongBits(posX));
        editor.putLong("posY", Double.doubleToRawLongBits(posY));
        editor.putLong("posZ", Double.doubleToRawLongBits(posZ));
        editor.putString("lastCommand", lastCommand);
        editor.putLong("lastUpdateTime", System.currentTimeMillis());
        editor.apply();
        Log.d(TAG, "Session state saved.");
    }

    /**
     * Schedule session saving in given intervals.
     */
    private void startSessionSaveTask(long delay, long period) {
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                saveSession();
            }
        };
        sessionSaveTimer = new Timer();
        sessionSaveTimer.schedule(timerTask, delay, period);
        isTimerStart = true;
    }

    /**
     * Gets called before app is closed.
     */
    public void stopSession() {
        if (isTimerStart) {
            sessionSaveTimer.cancel();
            isTimerStart = false;
        }
        saveSession();
    }

    private static class Holder {
        private static final SessionManager INSTANCE = new SessionManager();
    }

}
