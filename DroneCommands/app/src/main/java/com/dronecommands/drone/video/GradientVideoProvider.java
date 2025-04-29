package com.dronecommands.drone.video;

import android.graphics.Bitmap;
import android.util.Log;

import com.dronecommands.application.ui.VideoSurface;

public class GradientVideoProvider implements VideoProvider {
    final int width;
    final int height;
    Bitmap frame;
    long frameNumber = 0;
    VideoSurface surface;
    boolean running = false;

    public GradientVideoProvider(int width, int height, VideoSurface surface) {
        this.width = width;
        this.height = height;
        this.surface = surface;
    }

    @Override
    public void start() {
        running = true;
        new Thread(() -> {
            final var frames = new Bitmap[]{
                    Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888),
                    Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            };
            final var buffer = new int[width * height];
            while (running) {
                final var activeFrame = (int) (frameNumber % 2);
                final var color = (int) ((Math.abs(((frameNumber % 60) / 60.0) - 0.5)) * 255.0);
                for (int i = 0; i < height; i++) {
                    for (int j = 0; j < width; j++) {
                        final var r = (int) ((i / (double) height) * 255.0);
                        final var g = (int) ((j / (double) width) * 255.0);
                        final var b = color;
                        final var index = i * width + j;
                        buffer[index] = 0xFF000000 | (r << 16) | (g << 8) | b;
                    }
                }
                frameNumber += 1;
                frames[activeFrame].setPixels(buffer, 0, width, 0, 0, width, height);
                swapFrame(frames[activeFrame]);
                surface.requestRender();
                Log.d("Render", "Render requested");
            }
        }).start();
    }

    @Override
    public void stop() {
        running = false;
    }

    @Override
    public synchronized Bitmap getFrame() {
        return frame != null ? frame.copy(Bitmap.Config.ARGB_8888, false) : null;
    }

    synchronized void swapFrame(Bitmap newFrame) {
        frame = newFrame;
    }
}
