package com.dronecommands.drone.video.render;

import android.opengl.GLES30;

import java.nio.ByteBuffer;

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
        GLES30.glTexImage2D(
                GLES30.GL_TEXTURE_2D,
                0,
                GLES30.GL_RGB,
                width,
                height,
                0,
                GLES30.GL_RGB,
                GLES30.GL_UNSIGNED_BYTE,
                null
        );
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0);
    }

    public void use() {
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture);
    }

    public void setTexture(byte[] new_data) {
        if (new_data == null) {
            return;
        }
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture);
        final var buf = ByteBuffer.wrap(new_data);
        GLES30.glTexSubImage2D(
                GLES30.GL_TEXTURE_2D,
                0,
                0,
                0,
                width,
                height,
                GLES30.GL_RGB,
                GLES30.GL_UNSIGNED_BYTE,
                buf
        );
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, 0);
    }
}
