package com.dronecommands;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.provider.MediaStore;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class RawRecorder {
    private boolean mIsRecording = false;
    private AudioRecord mRecorder = null;
    private File mOutputFile = null;
    final private Executor mExecutor;
    final private Context mContext;

    static final private int SAMPLE_RATE = 44100;
    static final private int CHANNELS = AudioFormat.CHANNEL_IN_STEREO;
    static final private int AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT;
    static final private int BUFFER_SIZE = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNELS, AUDIO_FORMAT);

    RawRecorder(Context context) {
        mExecutor = Executors.newFixedThreadPool(8);
        mContext = context;
    }

    private void initializeRecorder() {
        if (ActivityCompat.checkSelfPermission(mContext, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            throw new SecurityException("Cannot record audio without permission");
        }
        mRecorder = new AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                CHANNELS,
                AUDIO_FORMAT,
                BUFFER_SIZE
        );
        if (mRecorder.getState() != AudioRecord.STATE_INITIALIZED) {
            throw new IllegalStateException("Cannot initialize recorder");
        }
        mRecorder.startRecording();
        mIsRecording = true;
    }

    static private byte[] shortToByte(short[] shortData, int length) {
        byte[] byteData = new byte[length * 2];
        for (int i = 0; i < length; i++) {
            byteData[i * 2] = (byte) (shortData[i] & 0xFF);
            byteData[i * 2 + 1] = (byte) (shortData[i] >> 8);
        }
        return byteData;
    }

    private void writeWavHeader(FileOutputStream outputStream) throws IOException {
        Log.d("Recording", "Writing the WAV header");
        int bitsPerSample = AUDIO_FORMAT == AudioFormat.ENCODING_PCM_16BIT ? 16 : 8;
        final int channels = CHANNELS == AudioFormat.CHANNEL_IN_STEREO ? 2 : 1;
        int byteRate = SAMPLE_RATE * channels * (bitsPerSample / 8);

        byte[] header = new byte[44];
        header[0] = 'R';  // RIFF/WAVE header
        header[1] = 'I';
        header[2] = 'F';
        header[3] = 'F';
        header[4] = 0;  // Placeholder for file size
        header[5] = 0;
        header[6] = 0;
        header[7] = 0;
        header[8] = 'W';
        header[9] = 'A';
        header[10] = 'V';
        header[11] = 'E';
        header[12] = 'f';  // 'fmt ' chunk
        header[13] = 'm';
        header[14] = 't';
        header[15] = ' ';
        header[16] = 16;  // Subchunk1Size for PCM
        header[17] = 0;
        header[18] = 0;
        header[19] = 0;
        header[20] = 1;  // AudioFormat (PCM)
        header[21] = 0;
        header[22] = (byte) (channels);
        header[23] = 0;
        header[24] = (byte) (SAMPLE_RATE & 0xff);
        header[25] = (byte) ((SAMPLE_RATE >> 8) & 0xff);
        header[26] = (byte) ((SAMPLE_RATE >> 16) & 0xff);
        header[27] = (byte) ((SAMPLE_RATE >> 24) & 0xff);
        header[28] = (byte) (byteRate & 0xff);
        header[29] = (byte) ((byteRate >> 8) & 0xff);
        header[30] = (byte) ((byteRate >> 16) & 0xff);
        header[31] = (byte) ((byteRate >> 24) & 0xff);
        header[32] = (byte) (channels * (bitsPerSample / 8));  // BlockAlign
        header[33] = 0;
        header[34] = (byte) bitsPerSample;
        header[35] = 0;
        header[36] = 'd';  // Data chunk
        header[37] = 'a';
        header[38] = 't';
        header[39] = 'a';
        header[40] = 0;  // Placeholder for data size
        header[41] = 0;
        header[42] = 0;
        header[43] = 0;

        outputStream.write(header, 0, 44);
        Log.d("Recording", "Wrote the WAV header");
    }

    private void updateWavHeader(int totalAudioLength) throws IOException {
        Log.d("Recording", "Fixing the WAV header of " + totalAudioLength);
        long totalDataLength = totalAudioLength + 36;

        try (var f = new RandomAccessFile(mOutputFile, "rw")) {
            f.seek(4);
            f.write(new byte[]{
                    (byte) (totalDataLength & 0xff),
                    (byte) ((totalDataLength >> 8) & 0xff),
                    (byte) ((totalDataLength >> 16) & 0xff),
                    (byte) ((totalDataLength >> 24) & 0xff)
            });

            f.seek(40);
            f.write(new byte[]{
                    (byte) (totalAudioLength & 0xff),
                    (byte) ((totalAudioLength >> 8) & 0xff),
                    (byte) ((totalAudioLength >> 16) & 0xff),
                    (byte) ((totalAudioLength >> 24) & 0xff)
            });
        }
        Log.d("Recording", "Fixed the WAV header");
    }

    private void writeToFile() throws IOException {
        short[] buffer = new short[BUFFER_SIZE / 2];
        int totalAudioLength = 0;
        try (var outputStream = new FileOutputStream(mOutputFile)) {
            writeWavHeader(outputStream);

            while (mIsRecording) {
                int readSize = mRecorder.read(buffer, 0, buffer.length);
                if (readSize <= 0) {
                    continue;
                }
                byte[] byteData = shortToByte(buffer, readSize);
                outputStream.write(byteData);
                totalAudioLength += readSize * 2;
            }

            updateWavHeader(totalAudioLength);
        }
    }

    private void startRecordingTask(File directory) throws IOException {
        if (mIsRecording) {
            Log.d("Recording", "Record request while recording is active");
            return;
        }
        mOutputFile = File.createTempFile("recording", ".wav", directory);
        Log.d("Recording", "Writing to file " + mOutputFile.getName());

        initializeRecorder();
        writeToFile();
    }

    public void startRecording(File directory) {
        mOutputFile = null;
        mExecutor.execute(() -> {
            try {
                startRecordingTask(directory);
            } catch (Exception e) {
                Log.e("Recording", e.getMessage(), e);
            }
        });
    }

    public @Nullable File stopRecording() {
        if (!mIsRecording) {
            Log.d("Recording", "Record stop request while not recording");
            return null;
        }
        mIsRecording = false;
        mRecorder.stop();
        mRecorder.release();
        mRecorder = null;
        return mOutputFile;
    }
}
