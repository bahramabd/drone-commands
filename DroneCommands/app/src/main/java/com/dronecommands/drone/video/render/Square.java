package com.dronecommands.drone.video.render;

import android.graphics.RectF;
import android.opengl.GLES30;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public final class Square implements Renderable {
    static final float[] coords = {
            -1.0f, -1.0f, 0.0f, 0.0f, // Bottom left
            +1.0f, -1.0f, 1.0f, 0.0f, // Bottom right
            +1.0f, +1.0f, 1.0f, 1.0f, // Top right
            -1.0f, +1.0f, 0.0f, 1.0f, // Top left
    };
    static final short[] elements = {
            0, 1, 2,
            2, 3, 0,
    };
    static final int COORDS_PER_VERTEX = 2;
    static final int TEXCOORDS_PER_VERTEX = 2;
    static final int VERTEX_STRIDE = (COORDS_PER_VERTEX + TEXCOORDS_PER_VERTEX) * 4;
    final int vbo;
    final int ebo;
    final int vao;
    RectF m_rect = new RectF(0.0f, 1.0f, 1.0f, 0.0f);
    int m_borderWidth = 0;

    public Square() {
        var buf = ByteBuffer.allocateDirect(coords.length * 4);
        buf.order(ByteOrder.nativeOrder());
        var vertexBuffer = buf.asFloatBuffer();

        vertexBuffer.put(coords);
        vertexBuffer.position(0);

        buf = ByteBuffer.allocateDirect(elements.length * 2);
        buf.order(ByteOrder.nativeOrder());
        var elementBuffer = buf.asShortBuffer();

        elementBuffer.put(elements);
        elementBuffer.position(0);

        var glArrays = new int[1];
        GLES30.glGenVertexArrays(1, glArrays, 0);
        vao = glArrays[0];

        GLES30.glBindVertexArray(vao);

        var glBuffers = new int[2];
        GLES30.glGenBuffers(2, glBuffers, 0);
        vbo = glBuffers[0];
        ebo = glBuffers[1];

        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vbo);
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, coords.length * 4, vertexBuffer, GLES30.GL_STATIC_DRAW);
        GLES30.glVertexAttribPointer(
                0,
                COORDS_PER_VERTEX,
                GLES30.GL_FLOAT,
                false,
                VERTEX_STRIDE,
                0
        );
        GLES30.glVertexAttribPointer(
                1,
                TEXCOORDS_PER_VERTEX,
                GLES30.GL_FLOAT,
                false,
                VERTEX_STRIDE,
                COORDS_PER_VERTEX * 4
        );
        GLES30.glEnableVertexAttribArray(0);
        GLES30.glEnableVertexAttribArray(1);

        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, ebo);
        GLES30.glBufferData(
                GLES30.GL_ELEMENT_ARRAY_BUFFER,
                elements.length * 2,
                elementBuffer,
                GLES30.GL_STATIC_DRAW
        );

        GLES30.glBindVertexArray(0);
    }

    public RectF rect() {
        return m_rect;
    }

    public void rect(RectF r) {
        m_rect = r;
    }

    public int borderWidth() {
        return m_borderWidth;
    }

    public void borderWidth(int w) {
        m_borderWidth = w;
    }

    @Override
    public void render(RenderData data) {
        data.shader().use();
        if (data.texture() != null) {
            data.texture().use();
        }

        GLES30.glBindVertexArray(vao);

        final var width = m_rect.right - m_rect.left;
        final var height = m_rect.top - m_rect.bottom;

        final var color = data.shader().getUniformLocation("time");
        GLES30.glUniform1ui(color, (int) data.time());
        final var image = data.shader().getUniformLocation("image");
        GLES30.glUniform1i(image, 0);
        final var rectangle = data.shader().getUniformLocation("rectangle");
        GLES30.glUniform4f(rectangle, m_rect.left, m_rect.bottom, width, height);
        final var border = data.shader().getUniformLocation("border_width");
        GLES30.glUniform2f(border, (float) m_borderWidth / (width * data.width()), (float) m_borderWidth / (height * data.height()));

        GLES30.glDrawElements(GLES30.GL_TRIANGLES, elements.length, GLES30.GL_UNSIGNED_SHORT, 0);

        GLES30.glBindVertexArray(0);
    }
}
