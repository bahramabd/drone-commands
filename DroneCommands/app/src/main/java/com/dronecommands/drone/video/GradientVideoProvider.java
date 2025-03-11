package com.dronecommands.drone.video;

import android.app.Activity;

import com.dronecommands.application.ui.VideoSurface;

public class GradientVideoProvider implements VideoProvider {
    byte[] frame;
    final int width;
    final int height;
    long frameNumber = 0;
    final Activity activity;
    VideoSurface surface;
    boolean running = false;

    public GradientVideoProvider(int width, int height, Activity activity, VideoSurface surface) {
        this.width = width;
        this.height = height;
        this.activity = activity;
        this.surface = surface;
    }

    @Override
    public void start() {
        running = true;
        new Thread(() -> {
            final var frames = new byte[][]{new byte[width * height * 3], new byte[width * height * 3]};
            while (running) {
                final var activeFrame = (int) (frameNumber % 2);
                final var color = (byte) ((Math.abs(((frameNumber % 60) / 60.0) - 0.5)) * 255.0);
                for (int i = 0; i < height; i++) {
                    for (int j = 0; j < width; j++) {
                        final var r = (byte) ((i / (double) height) * 255.0);
                        final var g = (byte) ((j / (double) width) * 255.0);
                        final var index = (i * width + j) * 3;
                        frames[activeFrame][index] = r;
                        frames[activeFrame][index + 1] = color;
                        frames[activeFrame][index + 2] = color;
                    }
                }
                frameNumber += 1;
                swapFrame(frames[activeFrame]);
                surface.requestRender();
            }
        }).start();
    }

    @Override
    public void stop() {
        running = false;
    }

    @Override
    public synchronized byte[] getFrame() {
        return frame != null ? frame.clone() : null;
    }

    synchronized void swapFrame(byte[] newFrame) {
        frame = newFrame;
    }
}
