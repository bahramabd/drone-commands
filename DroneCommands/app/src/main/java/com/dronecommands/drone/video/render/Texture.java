package com.dronecommands.drone.video.render;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES30;

import java.nio.IntBuffer;

public class Texture {
    final int texture;
    final int width;
    final int height;

    public Texture(int width, int height) {
        this.width = width;
        this.height = height;
        final var texturePtr = new int[1];
        GLES30.glGenTextures(1, texturePtr, 0);
        texture = texturePtr[0];

        GLES30.glActiveTexture(GLES30.GL_TEXTURE0);

        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_REPEAT);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_REPEAT);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR);

        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_SWIZZLE_R, GLES30.GL_BLUE);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_SWIZZLE_G, GLES30.GL_GREEN);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_SWIZZLE_B, GLES30.GL_RED);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_SWIZZLE_A, GLES30.GL_ALPHA);

        GLES30.glTexImage2D(
                GLES30.GL_TEXTURE_2D,
                0,
                GLES30.GL_RGBA,
                width,
                height,
                0,
                GLES30.GL_RGBA,
                GLES30.GL_UNSIGNED_BYTE,
                null
        );
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0);
    }

    public Texture(Bitmap image) {
        this(image.getWidth(), image.getHeight());
        this.setTexture(image);
    }

    public Texture(byte[] data) {
        this(BitmapFactory.decodeByteArray(data, 0, data.length));
    }

    public void use(int index) {
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0 + index);
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture);
    }

    public void setTexture(Bitmap new_data) {
        if (new_data == null) {
            return;
        }
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture);
        final var pixels = new int[new_data.getWidth() * new_data.getHeight()];
        new_data.getPixels(pixels, 0, width, 0, 0, width, height);
        GLES30.glTexSubImage2D(
                GLES30.GL_TEXTURE_2D,
                0,
                0,
                0,
                new_data.getWidth(),
                new_data.getHeight(),
                GLES30.GL_RGBA,
                GLES30.GL_UNSIGNED_BYTE,
                IntBuffer.wrap(pixels)
        );
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0);
    }
}
