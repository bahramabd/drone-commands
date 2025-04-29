#version 300 es

precision mediump float;

layout (location = 0) in vec2 position;
layout (location = 1) in vec2 texcoord;

out vec2 pos;
out vec2 tex;

uniform vec4 rectangle;

void main() {
    vec2 bottom_left = rectangle.xy;
    vec2 rect_size = rectangle.zw;

    vec2 out_pos = (rect_size * texcoord + bottom_left) * 2.0f - 1.0f;
    pos = out_pos;
    tex = texcoord;
    gl_Position = vec4(out_pos, 0.0f, 1.0f);
}