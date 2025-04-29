package com.dronecommands.drone.video;

import android.graphics.Bitmap;
import android.media.Image;
import android.media.MediaCodec;
import android.media.MediaFormat;
import android.util.Log;

import com.dronecommands.algorithm.Color;
import com.dronecommands.application.ui.VideoSurface;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.concurrent.ArrayBlockingQueue;

public class DroneVideoProvider implements VideoProvider {

    private static final String TAG = "TelloVideoProvider";
    private static final int VIDEO_PORT = 11111;
    private static final int WIDTH = 960;
    private static final int HEIGHT = 720;
    private final ArrayBlockingQueue<byte[]> nalQueue = new ArrayBlockingQueue<>(100);
    private final ArrayBlockingQueue<Bitmap> frameQueue = new ArrayBlockingQueue<>(2); // store 2 latest frames
    private final ByteBuffer frameBuffer = ByteBuffer.allocate(1_000_000);
    private final byte[] startCode = {0, 0, 0, 1};
    VideoSurface surface;
    private DatagramSocket socket;
    private MediaCodec decoder;
    private Thread receiverThread;
    private Thread decoderThread;
    private volatile boolean running = false;
    private byte[] sps = null;
    private byte[] pps = null;

    public DroneVideoProvider(VideoSurface surface) {
        this.surface = surface;
    }

    @Override
    public void start() {
        try {
            socket = new DatagramSocket(VIDEO_PORT);

            decoder = MediaCodec.createDecoderByType("video/avc");
            MediaFormat format = MediaFormat.createVideoFormat("video/avc", WIDTH, HEIGHT);
            decoder.configure(format, null, null, 0);
            decoder.start();

            running = true;

            receiverThread = new Thread(this::receiveLoop, "TelloReceiverThread");
            decoderThread = new Thread(this::decodeLoop, "TelloDecoderThread");

            receiverThread.start();
            decoderThread.start();
        } catch (IOException e) {
            Log.e(TAG, "Failed to start: " + e.getMessage());
        }
    }

    @Override
    public void stop() {
        running = false;

        if (receiverThread != null) receiverThread.interrupt();
        if (decoderThread != null) decoderThread.interrupt();

        if (decoder != null) {
            decoder.stop();
            decoder.release();
            decoder = null;
        }

        if (socket != null) {
            socket.close();
            socket = null;
        }

        nalQueue.clear();
        frameQueue.clear();
    }

    @Override
    public Bitmap getFrame() {
        return frameQueue.poll(); // return frame or null if none available
    }

    private void receiveLoop() {
        try {
            byte[] recvBuffer = new byte[65536];
            DatagramPacket packet = new DatagramPacket(recvBuffer, recvBuffer.length);

            while (running) {
                socket.receive(packet);
                int length = packet.getLength();
                byte[] data = Arrays.copyOf(packet.getData(), length);

                frameBuffer.put(data);

                // Search for complete NAL units
                while (true) {
                    int startPos = findNalStart(frameBuffer.array(), 0, frameBuffer.position());
                    if (startPos < 0) break;

                    int nextStart = findNalStart(frameBuffer.array(), startPos + 4, frameBuffer.position());
                    if (nextStart > 0) {
                        int nalSize = nextStart - startPos;
                        byte[] nalUnit = Arrays.copyOfRange(frameBuffer.array(), startPos, startPos + nalSize);
                        handleNalUnit(nalUnit);

                        // Shift remaining buffer
                        int remaining = frameBuffer.position() - nextStart;
                        System.arraycopy(frameBuffer.array(), nextStart, frameBuffer.array(), 0, remaining);
                        frameBuffer.position(remaining);
                    } else {
                        break;
                    }
                }

                // Handle overflow
                if (frameBuffer.position() > frameBuffer.capacity() - 2000) {
                    Log.w(TAG, "Frame buffer overflow, clearing");
                    frameBuffer.clear();
                }
            }
        } catch (IOException e) {
            if (running) {
                Log.e(TAG, "Receive error: " + e.getMessage());
            }
        }
    }

    private void decodeLoop() {
        MediaCodec.BufferInfo bufferInfo = new MediaCodec.BufferInfo();

        while (running) {
            try {
                byte[] nal = nalQueue.poll();
                if (nal == null) {
                    Thread.sleep(5);
                    continue;
                }

                int inputIndex = decoder.dequeueInputBuffer(10000);
                if (inputIndex >= 0) {
                    ByteBuffer inputBuffer = decoder.getInputBuffer(inputIndex);
                    if (inputBuffer != null) {
                        inputBuffer.clear();

                        // Prepend SPS/PPS if IDR frame
                        if (isIdrFrame(nal) && sps != null && pps != null) {
                            inputBuffer.put(startCode);
                            inputBuffer.put(sps, 4, sps.length - 4);
                            inputBuffer.put(startCode);
                            inputBuffer.put(pps, 4, pps.length - 4);
                        }

                        inputBuffer.put(nal);
                        decoder.queueInputBuffer(inputIndex, 0, inputBuffer.position(), System.nanoTime() / 1000, 0);
                    }
                }

                int outputIndex = decoder.dequeueOutputBuffer(bufferInfo, 10000);
                if (outputIndex >= 0) {
                    Image image = decoder.getOutputImage(outputIndex);
                    if (image != null) {
                        // You will later convert this to RGB here
                        final Bitmap imageFrame = Color.convertYUV420ToRGB(image);

                        // Clear old frames if full
//                        if (!frameQueue.offer(imageFrame)) {
//                            frameQueue.poll();
                        frameQueue.offer(imageFrame);
//                        }

                        image.close();
                        surface.requestRender();
                    }
                    decoder.releaseOutputBuffer(outputIndex, false);
                } else if (outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    Log.d(TAG, "Output format changed: " + decoder.getOutputFormat());
                }
            } catch (Exception e) {
                Log.e(TAG, "Decode error: " + e.getMessage());
            }
        }
    }

    private void handleNalUnit(byte[] nalUnit) {
        if (isSps(nalUnit)) {
            sps = Arrays.copyOf(nalUnit, nalUnit.length);
            Log.d(TAG, "SPS updated");
        } else if (isPps(nalUnit)) {
            pps = Arrays.copyOf(nalUnit, nalUnit.length);
            Log.d(TAG, "PPS updated");
        }

        if (!nalQueue.offer(nalUnit)) {
            Log.w(TAG, "NAL queue full, dropping NAL");
        }
    }

    private int findNalStart(byte[] data, int offset, int limit) {
        for (int i = offset; i < limit - 4; i++) {
            if (data[i] == 0 && data[i + 1] == 0 && data[i + 2] == 0 && data[i + 3] == 1) {
                return i;
            }
        }
        return -1;
    }

    private boolean isSps(byte[] data) {
        return (data.length > 4) && ((data[4] & 0x1F) == 7);
    }

    private boolean isPps(byte[] data) {
        return (data.length > 4) && ((data[4] & 0x1F) == 8);
    }

    private boolean isIdrFrame(byte[] data) {
        return (data.length > 4) && ((data[4] & 0x1F) == 5);
    }
}