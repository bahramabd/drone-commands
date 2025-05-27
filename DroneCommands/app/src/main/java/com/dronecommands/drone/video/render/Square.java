package com.dronecommands.drone.video.render;

import android.opengl.GLES30;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

public record Square(int vbo, int ebo, int vao) {
    public static final int MAX_RENDERABLE_SQUARE_NUMBER = 256;
    static final float[] COORDS = {
            0.0f, 0.0f, // Bottom left
            1.0f, 0.0f, // Bottom right
            1.0f, 1.0f, // Top right
            0.0f, 1.0f, // Top left
    };
    static final short[] ELEMENTS = {
            0, 1, 2,
            2, 3, 0,
    };
    static final int COORDS_PER_VERTEX = 2;
    static final int VERTEX_STRIDE = COORDS_PER_VERTEX * 4;

    public Square() {
        this(createBuffer(), createBuffer(), createArray());

        var buf = ByteBuffer.allocateDirect(COORDS.length * 4).order(ByteOrder.nativeOrder());
        final var vertexBuffer = buf.asFloatBuffer().put(COORDS).position(0);

        buf = ByteBuffer.allocateDirect(ELEMENTS.length * 2).order(ByteOrder.nativeOrder());
        final var elementBuffer = buf.asShortBuffer().put(ELEMENTS).position(0);

        GLES30.glBindVertexArray(vao);
        {
            GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo);
            GLES30.glBufferData(
                    GLES30.GL_ARRAY_BUFFER,
                    (COORDS.length * 4) + (MAX_RENDERABLE_SQUARE_NUMBER * RenderData.TOTAL_COMPONENT_COUNT * 4),
                    null,
                    GLES30.GL_STATIC_DRAW
            );
            GLES30.glEnableVertexAttribArray(0);
            GLES30.glEnableVertexAttribArray(1);
            GLES30.glEnableVertexAttribArray(2);
            GLES30.glEnableVertexAttribArray(3);

            GLES30.glBufferSubData(GLES30.GL_ARRAY_BUFFER, 0, COORDS.length * 4, vertexBuffer);

            GLES30.glVertexAttribPointer(
                    0,
                    COORDS_PER_VERTEX, GLES30.GL_FLOAT,
                    false,
                    VERTEX_STRIDE,
                    0
            );

            GLES30.glVertexAttribPointer(
                    1,
                    RenderData.RECT_COMPONENT_COUNT, GLES30.GL_FLOAT,
                    false,
                    RenderData.TOTAL_COMPONENT_COUNT * 4,
                    (COORDS.length * 4)
            );
            GLES30.glVertexAttribDivisor(1, 1);

            GLES30.glVertexAttribPointer(
                    2,
                    RenderData.TEXTURE_COMPONENT_COUNT, GLES30.GL_FLOAT,
                    false,
                    RenderData.TOTAL_COMPONENT_COUNT * 4,
                    (COORDS.length + RenderData.RECT_COMPONENT_COUNT) * 4
            );
            GLES30.glVertexAttribDivisor(2, 1);

            GLES30.glVertexAttribPointer(
                    3,
                    RenderData.DETAIL_COMPONENT_COUNT, GLES30.GL_FLOAT,
                    false,
                    RenderData.TOTAL_COMPONENT_COUNT * 4,
                    (COORDS.length + RenderData.RECT_COMPONENT_COUNT + RenderData.TEXTURE_COMPONENT_COUNT) * 4
            );
            GLES30.glVertexAttribDivisor(3, 1);

            GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, ebo);
            GLES30.glBufferData(
                    GLES30.GL_ELEMENT_ARRAY_BUFFER,
                    ELEMENTS.length * 2,
                    elementBuffer,
                    GLES30.GL_STATIC_DRAW
            );
        }
        GLES30.glBindVertexArray(0);
    }

    static int createArray() {
        final var array = new int[1];
        GLES30.glGenVertexArrays(1, array, 0);
        return array[0];
    }

    static int createBuffer() {
        final var buffer = new int[1];
        GLES30.glGenBuffers(1, buffer, 0);
        return buffer[0];
    }

    public void render(ArrayList<RenderData> renderData) {
        this.uploadRenderData(renderData);

        GLES30.glBindVertexArray(vao);

        GLES30.glDrawElementsInstanced(GLES30.GL_TRIANGLES, Square.ELEMENTS.length, GLES30.GL_UNSIGNED_SHORT, 0, renderData.size());

        GLES30.glBindVertexArray(0);
    }

    void uploadRenderData(ArrayList<RenderData> renderData) {
        final var size = renderData.size() * RenderData.TOTAL_COMPONENT_COUNT * 4;
        final var buf = ByteBuffer.allocateDirect(size).order(ByteOrder.nativeOrder());
        final var buffer = buf.asFloatBuffer();
        for (final var data : renderData) {
            buffer.put(data.x());
            buffer.put(data.y());
            buffer.put(data.width());
            buffer.put(data.height());

            buffer.put(data.textureX());
            buffer.put(data.textureY());
            buffer.put(data.textureWidth());
            buffer.put(data.textureHeight());

            buffer.put(data.borderWidthX());
            buffer.put(data.borderWidthY());
            buffer.put(data.texture());
            buffer.put(data.type());
        }
        buffer.position(0);
        GLES30.glBindVertexArray(vao);
        {
            GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo);
            GLES30.glBufferSubData(GLES30.GL_ARRAY_BUFFER, COORDS.length * 4, size, buffer);
        }
        GLES30.glBindVertexArray(0);
    }
}
