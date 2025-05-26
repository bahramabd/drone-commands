package com.dronecommands.drone.video.render;

import android.content.Context;
import android.graphics.BitmapFactory;
import android.opengl.GLES30;

import com.dronecommands.application.Application;

import java.io.IOException;
import java.util.HashMap;

public record Text(Shader shader, Square square, Texture fontAtlas) {
    static final int ADVANCE = 32;
    static HashMap<Character, FontData> FONT_DATA = new HashMap<>();

    static {
        FONT_DATA.put('0', new FontData(856.0f, 47.0f, 30.0f, 38.0f, 7.0f, 29.0f));
        FONT_DATA.put('1', new FontData(975.0f, 47.0f, 27.0f, 38.0f, 7.0f, 29.0f));
        FONT_DATA.put('2', new FontData(886.0f, 47.0f, 30.0f, 38.0f, 7.0f, 29.0f));
        FONT_DATA.put('3', new FontData(546.0f, 47.0f, 31.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('4', new FontData(577.0f, 47.0f, 31.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('5', new FontData(916.0f, 47.0f, 30.0f, 38.0f, 7.0f, 29.0f));
        FONT_DATA.put('6', new FontData(32.0f, 47.0f, 30.0f, 39.0f, 7.0f, 30.0f));
        FONT_DATA.put('7', new FontData(92.0f, 47.0f, 33.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('8', new FontData(608.0f, 47.0f, 31.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('9', new FontData(639.0f, 47.0f, 31.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put(' ', new FontData(845.0f, 86.0f, 18.0f, 18.0f, 9.0f, 9.0f));
        FONT_DATA.put('!', new FontData(1002.0f, 47.0f, 22.0f, 38.0f, 3.0f, 29.0f));
        FONT_DATA.put('\"', new FontData(649.0f, 86.0f, 27.0f, 28.0f, 5.0f, 32.0f));
        FONT_DATA.put('#', new FontData(946.0f, 0.0f, 32.0f, 39.0f, 8.0f, 30.0f));
        FONT_DATA.put('$', new FontData(82.0f, 0.0f, 32.0f, 45.0f, 8.0f, 33.0f));
        FONT_DATA.put('%', new FontData(564.0f, 0.0f, 33.0f, 40.0f, 8.0f, 30.0f));
        FONT_DATA.put('&', new FontData(597.0f, 0.0f, 33.0f, 40.0f, 8.0f, 31.0f));
        FONT_DATA.put('\'', new FontData(676.0f, 86.0f, 22.0f, 28.0f, 3.0f, 32.0f));
        FONT_DATA.put('(', new FontData(114.0f, 0.0f, 28.0f, 45.0f, 5.0f, 32.0f));
        FONT_DATA.put(')', new FontData(142.0f, 0.0f, 28.0f, 45.0f, 7.0f, 32.0f));
        FONT_DATA.put('*', new FontData(351.0f, 86.0f, 33.0f, 34.0f, 8.0f, 26.0f));
        FONT_DATA.put('+', new FontData(530.0f, 86.0f, 32.0f, 32.0f, 8.0f, 24.0f));
        FONT_DATA.put(',', new FontData(562.0f, 86.0f, 23.0f, 29.0f, 4.0f, 13.0f));
        FONT_DATA.put('-', new FontData(814.0f, 86.0f, 31.0f, 20.0f, 7.0f, 18.0f));
        FONT_DATA.put('.', new FontData(759.0f, 86.0f, 22.0f, 22.0f, 3.0f, 13.0f));
        FONT_DATA.put('/', new FontData(278.0f, 0.0f, 30.0f, 43.0f, 7.0f, 31.0f));
        FONT_DATA.put(':', new FontData(508.0f, 86.0f, 22.0f, 34.0f, 3.0f, 25.0f));
        FONT_DATA.put(';', new FontData(823.0f, 0.0f, 23.0f, 40.0f, 4.0f, 25.0f));
        FONT_DATA.put('<', new FontData(291.0f, 86.0f, 30.0f, 35.0f, 7.0f, 26.0f));
        FONT_DATA.put('=', new FontData(618.0f, 86.0f, 31.0f, 28.0f, 8.0f, 22.0f));
        FONT_DATA.put('>', new FontData(321.0f, 86.0f, 30.0f, 35.0f, 6.0f, 26.0f));
        FONT_DATA.put('?', new FontData(62.0f, 47.0f, 30.0f, 39.0f, 7.0f, 30.0f));
        FONT_DATA.put('@', new FontData(308.0f, 0.0f, 33.0f, 42.0f, 8.0f, 29.0f));
        FONT_DATA.put('A', new FontData(125.0f, 47.0f, 33.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('B', new FontData(290.0f, 47.0f, 32.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('C', new FontData(158.0f, 47.0f, 33.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('D', new FontData(322.0f, 47.0f, 32.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('E', new FontData(670.0f, 47.0f, 31.0f, 38.0f, 7.0f, 29.0f));
        FONT_DATA.put('F', new FontData(701.0f, 47.0f, 31.0f, 38.0f, 7.0f, 29.0f));
        FONT_DATA.put('G', new FontData(191.0f, 47.0f, 33.0f, 38.0f, 9.0f, 29.0f));
        FONT_DATA.put('H', new FontData(354.0f, 47.0f, 32.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('I', new FontData(946.0f, 47.0f, 29.0f, 38.0f, 7.0f, 29.0f));
        FONT_DATA.put('J', new FontData(386.0f, 47.0f, 32.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('K', new FontData(978.0f, 0.0f, 32.0f, 39.0f, 7.0f, 29.0f));
        FONT_DATA.put('L', new FontData(732.0f, 47.0f, 31.0f, 38.0f, 7.0f, 29.0f));
        FONT_DATA.put('M', new FontData(763.0f, 47.0f, 31.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('N', new FontData(794.0f, 47.0f, 31.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('O', new FontData(224.0f, 47.0f, 33.0f, 38.0f, 9.0f, 29.0f));
        FONT_DATA.put('P', new FontData(825.0f, 47.0f, 31.0f, 38.0f, 7.0f, 29.0f));
        FONT_DATA.put('Q', new FontData(341.0f, 0.0f, 33.0f, 41.0f, 8.0f, 29.0f));
        FONT_DATA.put('R', new FontData(0.0f, 47.0f, 32.0f, 39.0f, 8.0f, 29.0f));
        FONT_DATA.put('S', new FontData(418.0f, 47.0f, 32.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('T', new FontData(450.0f, 47.0f, 32.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('U', new FontData(482.0f, 47.0f, 32.0f, 38.0f, 8.0f, 29.0f));
        FONT_DATA.put('V', new FontData(880.0f, 0.0f, 33.0f, 39.0f, 9.0f, 30.0f));
        FONT_DATA.put('W', new FontData(846.0f, 0.0f, 34.0f, 39.0f, 9.0f, 30.0f));
        FONT_DATA.put('X', new FontData(630.0f, 0.0f, 33.0f, 40.0f, 9.0f, 30.0f));
        FONT_DATA.put('Y', new FontData(913.0f, 0.0f, 33.0f, 39.0f, 8.0f, 30.0f));
        FONT_DATA.put('Z', new FontData(257.0f, 47.0f, 33.0f, 38.0f, 9.0f, 29.0f));
        FONT_DATA.put('[', new FontData(56.0f, 0.0f, 26.0f, 46.0f, 3.0f, 32.0f));
        FONT_DATA.put('\\', new FontData(247.0f, 0.0f, 31.0f, 43.0f, 7.0f, 31.0f));
        FONT_DATA.put(']', new FontData(29.0f, 0.0f, 27.0f, 46.0f, 7.0f, 32.0f));
        FONT_DATA.put('^', new FontData(585.0f, 86.0f, 33.0f, 28.0f, 8.0f, 26.0f));
        FONT_DATA.put('_', new FontData(781.0f, 86.0f, 33.0f, 20.0f, 8.0f, 6.0f));
        FONT_DATA.put('`', new FontData(698.0f, 86.0f, 28.0f, 27.0f, 6.0f, 32.0f));
        FONT_DATA.put('a', new FontData(132.0f, 86.0f, 32.0f, 35.0f, 8.0f, 25.0f));
        FONT_DATA.put('b', new FontData(502.0f, 0.0f, 31.0f, 41.0f, 7.0f, 31.0f));
        FONT_DATA.put('c', new FontData(384.0f, 86.0f, 32.0f, 34.0f, 8.0f, 25.0f));
        FONT_DATA.put('d', new FontData(533.0f, 0.0f, 31.0f, 41.0f, 8.0f, 31.0f));
        FONT_DATA.put('e', new FontData(416.0f, 86.0f, 31.0f, 34.0f, 8.0f, 25.0f));
        FONT_DATA.put('f', new FontData(729.0f, 0.0f, 32.0f, 40.0f, 7.0f, 31.0f));
        FONT_DATA.put('g', new FontData(374.0f, 0.0f, 32.0f, 41.0f, 8.0f, 25.0f));
        FONT_DATA.put('h', new FontData(406.0f, 0.0f, 32.0f, 41.0f, 7.0f, 31.0f));
        FONT_DATA.put('i', new FontData(663.0f, 0.0f, 33.0f, 40.0f, 8.0f, 31.0f));
        FONT_DATA.put('j', new FontData(0.0f, 0.0f, 29.0f, 47.0f, 8.0f, 31.0f));
        FONT_DATA.put('k', new FontData(438.0f, 0.0f, 32.0f, 41.0f, 7.0f, 32.0f));
        FONT_DATA.put('l', new FontData(696.0f, 0.0f, 33.0f, 40.0f, 8.0f, 31.0f));
        FONT_DATA.put('m', new FontData(32.0f, 86.0f, 34.0f, 35.0f, 9.0f, 26.0f));
        FONT_DATA.put('n', new FontData(66.0f, 86.0f, 33.0f, 35.0f, 8.0f, 26.0f));
        FONT_DATA.put('o', new FontData(447.0f, 86.0f, 31.0f, 34.0f, 8.0f, 25.0f));
        FONT_DATA.put('p', new FontData(761.0f, 0.0f, 31.0f, 40.0f, 7.0f, 25.0f));
        FONT_DATA.put('q', new FontData(792.0f, 0.0f, 31.0f, 40.0f, 7.0f, 25.0f));
        FONT_DATA.put('r', new FontData(260.0f, 86.0f, 31.0f, 35.0f, 7.0f, 26.0f));
        FONT_DATA.put('s', new FontData(478.0f, 86.0f, 30.0f, 34.0f, 7.0f, 25.0f));
        FONT_DATA.put('t', new FontData(514.0f, 47.0f, 32.0f, 38.0f, 7.0f, 29.0f));
        FONT_DATA.put('u', new FontData(164.0f, 86.0f, 32.0f, 35.0f, 8.0f, 25.0f));
        FONT_DATA.put('v', new FontData(196.0f, 86.0f, 32.0f, 35.0f, 9.0f, 26.0f));
        FONT_DATA.put('w', new FontData(99.0f, 86.0f, 33.0f, 35.0f, 9.0f, 26.0f));
        FONT_DATA.put('x', new FontData(0.0f, 86.0f, 32.0f, 36.0f, 8.0f, 26.0f));
        FONT_DATA.put('y', new FontData(470.0f, 0.0f, 32.0f, 41.0f, 8.0f, 25.0f));
        FONT_DATA.put('z', new FontData(228.0f, 86.0f, 32.0f, 35.0f, 8.0f, 26.0f));
        FONT_DATA.put('{', new FontData(170.0f, 0.0f, 28.0f, 45.0f, 5.0f, 32.0f));
        FONT_DATA.put('|', new FontData(226.0f, 0.0f, 21.0f, 45.0f, 3.0f, 33.0f));
        FONT_DATA.put('}', new FontData(198.0f, 0.0f, 28.0f, 45.0f, 6.0f, 32.0f));
        FONT_DATA.put('~', new FontData(726.0f, 86.0f, 33.0f, 23.0f, 8.0f, 20.0f));
    }

    public Text(Context context) throws IOException {
        this(
                new Shader(Application.getAsset(context, "shaders/text.vert"), Application.getAsset(context, "shaders/text.frag")),
                new Square(),
                new Texture(1024, 128)
        );
        final var fontData = Application.getRawAsset(context, "font.png");
        fontAtlas.setTexture(BitmapFactory.decodeByteArray(fontData, 0, fontData.length));
    }

    void render(String text) {
        shader.use();
        fontAtlas.use();

        final var chars = text.toCharArray();

        var minOffsetX = Float.POSITIVE_INFINITY;
        var minOffsetY = Float.POSITIVE_INFINITY;
        for (final var c : chars) {
            final var offsetX = FONT_DATA.get(c).offsetX();
            final var offsetY = FONT_DATA.get(c).offsetY();
            if (offsetX < minOffsetX) {
                minOffsetX = offsetX;
            }
            if (offsetY < minOffsetY) {
                minOffsetY = offsetY;
            }
        }

        final var rect_uniform = shader.getUniformLocation("rect");
        final var text_uniform = shader.getUniformLocation("text");
        final var image_uniform = shader.getUniformLocation("image");

        final var rect_buffer = new float[chars.length * 4];
        final var text_buffer = new float[chars.length * 4];

        final var height = (72.0 / 720.0);

        for (int i = 0; i < chars.length; i++) {
            final var charData = FONT_DATA.get(chars[i]);
            final var aspectRatio = charData.width() / charData.height();
            final var width = aspectRatio * height * (720.0f / 960.0f);

            rect_buffer[4 * i] = ((i * ADVANCE) + (charData.offsetX() - minOffsetX)) / 960.0f;
            rect_buffer[4 * i + 1] = ((charData.offsetY() - minOffsetY) / 720.0f);
            rect_buffer[4 * i + 2] = (float) width;
            rect_buffer[4 * i + 3] = (float) height;

            text_buffer[4 * i] = charData.x() / fontAtlas.width;
            text_buffer[4 * i + 1] = charData.y() / fontAtlas.height;
            text_buffer[4 * i + 2] = charData.width() / fontAtlas.width;
            text_buffer[4 * i + 3] = charData.height() / fontAtlas.height;

        }

        GLES30.glUniform4fv(rect_uniform, chars.length, rect_buffer, 0);
        GLES30.glUniform4fv(text_uniform, chars.length, text_buffer, 0);
        GLES30.glUniform1i(image_uniform, 0);

        GLES30.glBindVertexArray(square.vao);
        GLES30.glDrawElementsInstanced(GLES30.GL_TRIANGLES, Square.elements.length, GLES30.GL_UNSIGNED_SHORT, 0, chars.length);
    }
}

record FontData(float x, float y, float width, float height, float offsetX, float offsetY) {
}
