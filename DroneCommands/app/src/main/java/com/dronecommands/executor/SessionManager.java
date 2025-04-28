package com.dronecommands.executor;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

public class SessionManager {
    private static final String TAG = "SessionManager";
    private static final String PREF_NAME = "DroneSessionPrefs";
    private static SessionManager instance;
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    private String sessionId;
    private String droneStatus;
    private double latitude;
    private double longitude;
    private double altitude;
    private String lastCommand;
    private long lastUpdateTime;

    private SessionListener listener; // For UI updates

    private SessionManager(Context context) {

        if (context != null) {
            sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            editor = sharedPreferences.edit();

            // Load previous session data (if exists)
            loadSessionData();
        }

    }

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context);
        }
        return instance;
    }

    // Generate session ID based on time
    private String generateSessionId() {
        return "Session-" + System.currentTimeMillis();
    }

    // Load previous session from SharedPreferences
    private void loadSessionData() {
        this.sessionId = sharedPreferences.getString("sessionId", generateSessionId());
        this.droneStatus = sharedPreferences.getString("droneStatus", "Idle");
        this.latitude = Double.longBitsToDouble(sharedPreferences.getLong("latitude", 0));
        this.longitude = Double.longBitsToDouble(sharedPreferences.getLong("longitude", 0));
        this.altitude = Double.longBitsToDouble(sharedPreferences.getLong("altitude", 0));
        this.lastCommand = sharedPreferences.getString("lastCommand", "None");
        this.lastUpdateTime = sharedPreferences.getLong("lastUpdateTime", System.currentTimeMillis());

        Log.d(TAG, "Loaded previous session: " + sessionId);
    }

    // Save session state persistently
    private void saveSessionData() {
        editor.putString("sessionId", sessionId);
        editor.putString("droneStatus", droneStatus);
        editor.putLong("latitude", Double.doubleToRawLongBits(latitude));
        editor.putLong("longitude", Double.doubleToRawLongBits(longitude));
        editor.putLong("altitude", Double.doubleToRawLongBits(altitude));
        editor.putString("lastCommand", lastCommand);
        editor.putLong("lastUpdateTime", System.currentTimeMillis());
        editor.apply();

        Log.d(TAG, "Session state saved.");
    }

    public void updatePosition(double deltaLat, double deltaLon, double deltaAlt, boolean isRelative) {
        if (isRelative) {
            this.latitude += deltaLat;
            this.longitude += deltaLon;
            this.altitude += deltaAlt;
        } else {
            this.latitude = deltaLat;
            this.longitude = deltaLon;
            this.altitude = deltaAlt;
        }

        // Ensure the drone does not go below ground level
        if (this.altitude < 0) {
            this.altitude = 0;
            Log.w(TAG, "Warning: Drone cannot go below ground level.");
        }

        saveSessionData();
        notifyListener();

        Log.d(TAG, "Position Updated: Lat=" + latitude + ", Lon=" + longitude + ", Alt=" + altitude);
    }

    public String getDroneStatus() {
        return droneStatus;
    }

    public void setDroneStatus(String status) {
        this.droneStatus = status;
        saveSessionData();
        notifyListener();
        Log.d(TAG, "Drone Status Updated: " + status);
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public double getAltitude() {
        return altitude;
    }

    public String getLastCommand() {
        return lastCommand;
    }

    public void setLastCommand(String command) {
        this.lastCommand = command;
        saveSessionData();
        notifyListener();
        Log.d(TAG, "Last Command Set: " + command);
    }

    public String getSessionId() {
        return sessionId;
    }

    public long getLastUpdateTime() {
        return lastUpdateTime;
    }

    // Auto-reset 10 mins
    public void checkSessionTimeout() {
        long currentTime = System.currentTimeMillis();
        if ((currentTime - lastUpdateTime) > 600000) { // 10 minutes
            resetSession();
        }
    }

    // Reset session if needed
    public void resetSession() {
        sessionId = generateSessionId();
        droneStatus = "Idle";
        latitude = 0.0;
        longitude = 0.0;
        altitude = 0.0;
        lastCommand = "None";
        lastUpdateTime = System.currentTimeMillis();
        saveSessionData();
        Log.d(TAG, "Session Reset: New Session ID - " + sessionId);
    }

    // Set listener for UI updates
    public void setSessionListener(SessionListener listener) {
        this.listener = listener;
    }

    private void notifyListener() {
        if (listener != null) {
            listener.onSessionUpdated();
        }
    }

    // Interface for UI updates
    public interface SessionListener {
        void onSessionUpdated();
    }
}
