package com.dronecommands.logging;

import android.net.Uri;
import android.util.Log;
import android.content.Context;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.io.File;

public class LogUploader {

    public static void uploadLogFile(Context context) {
        try {
            File logFile = AppLogger.get().getLogFile();
            if (logFile == null || !logFile.exists()) {
                Log.e("LogUploader", "Log file is missing or empty.");
                return;
            }

            FirebaseStorage storage = FirebaseStorage.getInstance();
            StorageReference storageRef = storage.getReference();
            Uri fileUri = Uri.fromFile(logFile);

            // Storage path: /logs/<session_id>.txt
            StorageReference logsRef = storageRef.child("logs/" + logFile.getName());

            logsRef.putFile(fileUri)
                    .addOnSuccessListener(taskSnapshot -> {
                        logsRef.getDownloadUrl().addOnSuccessListener(uri -> {
                            AppLogger.get().i("LogUploader", "Upload success. File URL: " + uri.toString());
                        }).addOnFailureListener(e -> {
                            AppLogger.get().e("LogUploader", "Failed to get download URL: " + e.getMessage());
                        });
                    })
                    .addOnFailureListener(e -> {
                        AppLogger.get().e("LogUploader", "Upload failed: " + e.getMessage());
                    });
        } catch (Exception e) {
            AppLogger.get().e("LogUploader", "Exception during upload: " + e.getMessage());
        }
    }
}
