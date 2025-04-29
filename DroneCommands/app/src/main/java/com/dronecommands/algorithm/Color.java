package com.dronecommands.algorithm;

import android.media.Image;

public final class Color {
    public static byte[] convertYUV420ToRGB(Image image) {
        if (image == null) {
            return null;
        }

        final int width = image.getWidth();
        final int height = image.getHeight();

        final var rgbBuffer = new byte[width * height * 3]; // 3 channels

        final Image.Plane[] planes = image.getPlanes();

        final var yBuffer = planes[0].getBuffer();
        final var uBuffer = planes[1].getBuffer();
        final var vBuffer = planes[2].getBuffer();

        final int yRowStride = planes[0].getRowStride();
        final int uvRowStride = planes[1].getRowStride();
        final int uvPixelStride = planes[1].getPixelStride();

        final var yBytes = new byte[yBuffer.remaining()];
        yBuffer.get(yBytes);
        final var uBytes = new byte[uBuffer.remaining()];
        uBuffer.get(uBytes);
        final var vBytes = new byte[vBuffer.remaining()];
        vBuffer.get(vBytes);

        for (int y = 0; y < height; y++) {
            final int yPos = (height - 1 - y) * width;
            final int uvPos = (height / 2 - 1 - y / 2) * uvRowStride;
            for (int x = 0; x < width; x++) {
                final int yIndex = y * yRowStride + x;
                final int uvIndex = uvPos + (x / 2) * uvPixelStride;

                final int Y = yBytes[yIndex] & 0xFF;
                final int U = (uBytes[uvIndex] & 0xFF) - 128;
                final int V = (vBytes[uvIndex] & 0xFF) - 128;

                final int R_ = (int) (Y + 1.370705f * V);
                final int G_ = (int) (Y - 0.337633f * U - 0.698001f * V);
                final int B_ = (int) (Y + 1.732446f * U);

                final int R = Math.max(0, Math.min(R_, 255));
                final int G = Math.max(0, Math.min(G_, 255));
                final int B = Math.max(0, Math.min(B_, 255));

                final int base = (yPos + x) * 3;

                rgbBuffer[base] = (byte) R;
                rgbBuffer[base + 1] = (byte) G;
                rgbBuffer[base + 2] = (byte) B;
            }
        }
        return rgbBuffer;
    }
}
