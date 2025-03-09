package com.dronecommands.drone.video;

import android.media.MediaCodec;
import android.media.MediaFormat;
import android.util.Log;
import android.view.Surface;
import android.view.TextureView;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.ByteBuffer;

public final class TelloVideoStreamer implements VideoStreamer {

    private static final String TAG = "TelloVideoStreamer";
    private static final int TELLO_VIDEO_PORT = 11111;

    private DatagramSocket videoSocket;

    public void startVideoStream(TextureView videoTextureView) {
        new Thread(() -> {
            try {
                videoSocket = new DatagramSocket(TELLO_VIDEO_PORT);
                byte[] buffer = new byte[2048];

                MediaCodec codec = MediaCodec.createDecoderByType("video/avc");
                MediaFormat format = MediaFormat.createVideoFormat("video/avc", 1280, 720);
                codec.configure(format, new Surface(videoTextureView.getSurfaceTexture()), null, 0);
                codec.start();

                while (!videoSocket.isClosed()) {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    videoSocket.receive(packet);

                    byte[] videoData = packet.getData();
                    Log.d(TAG, "Received video packet of size: " + videoData.length);

                    int inputIndex = codec.dequeueInputBuffer(10000);
                    if (inputIndex >= 0) {
                        ByteBuffer inputBuffer = codec.getInputBuffer(inputIndex);
                        if (inputBuffer != null) {
                            inputBuffer.clear();
                            inputBuffer.put(videoData, 0, packet.getLength());
                            codec.queueInputBuffer(inputIndex, 0, packet.getLength(), System.nanoTime() / 1000, 0);
                        }
                    }

                    MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();
                    int outputIndex = codec.dequeueOutputBuffer(bufferInfo, 10000);
                    if (outputIndex >= 0) {
                        codec.releaseOutputBuffer(outputIndex, true);
                    }
                }
            } catch (IOException e) {
                Log.e(TAG, "Error receiving video packets", e);
            }
        }).start();
    }

    public void stopVideoStream() {
        if (videoSocket != null && !videoSocket.isClosed()) {
            videoSocket.close();
        }
    }
}
