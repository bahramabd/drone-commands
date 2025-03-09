#version 300 es

precision mediump float;

layout (location = 0) in vec2 position;

out vec2 pos;

void main() {
    pos = (position + 1.0f) / 2.0f;
    gl_Position = vec4(position, 0.0f, 1.0f);
}