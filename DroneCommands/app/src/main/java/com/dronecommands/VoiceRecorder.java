package com.dronecommands;

import android.content.Context;
import android.media.MediaRecorder;
import android.util.Log;

import java.io.File;
import java.io.IOException;

public class VoiceRecorder {
    final private MediaRecorder mRecorder;
    private boolean mIsRecording = false;

    VoiceRecorder(Context context) {
        mRecorder = new MediaRecorder(context);
    }
    
    public void startRecording(File directory) {
        try {
            var file = File.createTempFile("recording", ".ogg", directory);
            Log.d("CREATION", "Writing audio to " + file.getPath());
            mRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mRecorder.setOutputFile(file);
            mRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            mRecorder.prepare();
        } catch (IOException e) {
            Log.e("CREATION", "Error in preparation", e);
        }
        Log.d("RECORDING", "Starting...");
        try {
            mRecorder.start();
            mIsRecording = true;
            Log.d("RECORDING", "Started recording");
        } catch (IllegalStateException e) {
            Log.e("RECORDING", "Cannot start", e);
        } catch (Exception e) {
            Log.e("RECORDING", "Unexpected exception", e);
        }
    }

    public void stopRecording() {
        if (!mIsRecording) {
            return;
        }
        mRecorder.stop();
        mIsRecording = false;
        Log.d("RECORDING", "Stopped recording");
    }

    public void release() {
        mRecorder.release();
    }
}
