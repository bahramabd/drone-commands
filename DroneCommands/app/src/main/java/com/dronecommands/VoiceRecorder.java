package com.dronecommands;

import android.content.Context;
import android.media.MediaRecorder;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class VoiceRecorder {
    final private MediaRecorder mRecorder;
    private boolean mIsRecording = false;
    private File mOutputFile = null;
    final private Executor mExecutor;

    VoiceRecorder(Context context) {
        mRecorder = new MediaRecorder(context);
        mExecutor = Executors.newFixedThreadPool(8);
    }

    private void startRecordingTask(File directory) {
        try {
            mOutputFile = File.createTempFile("recording", ".ogg", directory);
            Log.d("CREATION", "Writing audio to " + mOutputFile.getPath());
            mRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mRecorder.setOutputFile(mOutputFile);
            mRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
            mRecorder.setAudioSamplingRate(16000);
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

    public void startRecording(File directory) {
        mOutputFile = null;
        mExecutor.execute(() -> startRecordingTask(directory));
    }

    private File stopRecordingTask() {
        if (!mIsRecording) {
            return null;
        }
        mRecorder.stop();
        mIsRecording = false;
        Log.d("RECORDING", "Stopped recording");
        return mOutputFile;
    }

    public File stopRecording() {
        return stopRecordingTask();
    }

    public void release() {
        mRecorder.release();
    }
}
