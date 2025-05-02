package com.dronecommands.logging;


import android.content.Context;
import android.content.ContextWrapper;
import android.os.Environment;
import android.util.Log;
import android.content.Context;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AppLogger {

    private static final String LOG_DIR_NAME = "DroneCommandLogs";
    private static final SimpleDateFormat fileDateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US);
    private static final SimpleDateFormat logDateFormat = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);
    private static AppLogger instance;
    private BufferedWriter writer;
    private String sessionId;

    private Context context;

    private File logFile;

    private AppLogger(Context context) {
        try {
            sessionId = fileDateFormat.format(new Date());
            File logDir = new File(context.getExternalFilesDir(null), LOG_DIR_NAME);
            if (!logDir.exists()) {
                logDir.mkdirs();
            }

            logFile = new File(logDir, "log_" + sessionId + ".txt"); // Save reference
            writer = new BufferedWriter(new FileWriter(logFile, true));
            log("INFO", "AppLogger", "Logging started. Session: " + sessionId);
        } catch (IOException e) {
            Log.e("AppLogger", "Failed to initialize log file", e);
        }
    }

    public File getLogFile() {
        return logFile;
    }

    public File getCurrentLogFile2() {
        return new File(context.getExternalFilesDir(null), "DroneCommandLogs/log_" + sessionId + ".txt");
    }

    public File getCurrentLogFile() {
        try {
            File logDir = new File(Environment.getExternalStorageDirectory(), LOG_DIR_NAME);
            return new File(logDir, "log_" + sessionId + ".txt");
        } catch (Exception e) {
            Log.e("AppLogger", "Error getting current log file", e);
            return null;
        }
    }



    public static void init(Context context) {
        if (instance == null) {
            instance = new AppLogger(context);
        }
    }

    public static AppLogger get() {
        if (instance == null) {
            throw new IllegalStateException("AppLogger not initialized. Call AppLogger.init(context) first.");
        }
        return instance;
    }

    public void d(String tag, String message) {
        log("DEBUG", tag, message);
    }

    public void i(String tag, String message) {
        log("INFO", tag, message);
    }

    public void e(String tag, String message) {
        log("ERROR", tag, message);
    }

    public void w(String tag, String message) {
        log("WARN", tag, message);
    }

    private void log(String level, String tag, String message) {
        String timestamp = logDateFormat.format(new Date());
        String logLine = timestamp + " [" + level + "] " + tag + ": " + message;

        // Logcat
        switch (level) {
            case "DEBUG": Log.d(tag, message); break;
            case "INFO": Log.i(tag, message); break;
            case "WARN": Log.w(tag, message); break;
            case "ERROR": Log.e(tag, message); break;
        }

        // File
        try {
            if (writer != null) {
                writer.write(logLine);
                writer.newLine();
                writer.flush();
            }
        } catch (IOException e) {
            Log.e("AppLogger", "Failed to write log to file", e);
        }
    }
}

