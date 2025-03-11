#version 300 es

precision mediump float;

uniform uint time;

uniform sampler2D image;

in vec2 pos;
in vec2 tex;

out vec4 out_color;

void main() {
    out_color = texture(image, tex);
}
