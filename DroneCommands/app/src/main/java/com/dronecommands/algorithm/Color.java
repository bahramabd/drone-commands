package com.dronecommands.algorithm;

import android.graphics.Bitmap;
import android.media.Image;

public final class Color {
    public static Bitmap convertYUV420ToRGB(Image image) {
        if (image == null) {
            return null;
        }

        final int width = image.getWidth();
        final int height = image.getHeight();

        final Image.Plane[] planes = image.getPlanes();

        final var yBuffer = planes[0].getBuffer();
        final var uBuffer = planes[1].getBuffer();
        final var vBuffer = planes[2].getBuffer();

        final int yRowStride = planes[0].getRowStride();
        final int uvRowStride = planes[1].getRowStride();
        final int uvPixelStride = planes[1].getPixelStride();

        final var yBytes = new byte[yBuffer.remaining()];
        final var uBytes = new byte[uBuffer.remaining()];
        final var vBytes = new byte[vBuffer.remaining()];
        yBuffer.get(yBytes);
        uBuffer.get(uBytes);
        vBuffer.get(vBytes);

        final var pixels = new int[width * height];

        for (int y = 0; y < height; y++) {
            final int yPos = (y) * width;
            final int uvPos = (y / 2) * uvRowStride;
            for (int x = 0; x < width; x++) {
                final int yIndex = y * yRowStride + x;
                final int uvIndex = uvPos + (x / 2) * uvPixelStride;

                final int Y = yBytes[yIndex] & 0xFF;
                final int U = uBytes[uvIndex] & 0xFF;
                final int V = vBytes[uvIndex] & 0xFF;

                final int C = Math.max(0, Y - 16);
                final int D = U - 128;
                final int E = V - 128;

                final int R_ = (298 * C + 409 * E + 128) >> 8;
                final int G_ = (298 * C - 100 * D - 208 * E + 128) >> 8;
                final int B_ = (298 * C + 516 * D + 128) >> 8;

                final int R = Math.max(0, Math.min(R_, 255));
                final int G = Math.max(0, Math.min(G_, 255));
                final int B = Math.max(0, Math.min(B_, 255));

                final int base = (yPos + x) * 3;

                final int pixel = 0xFF000000 | (R << 16) | (G << 8) | B;
                pixels[yPos + x] = pixel;
            }
        }

        final var bitmap = Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888);
        return bitmap;
    }
}
