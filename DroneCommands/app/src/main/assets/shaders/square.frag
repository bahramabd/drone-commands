#version 300 es

precision mediump float;

uniform uint time;

in vec2 pos;
out vec4 out_color;

void main() {
    float sec = float(time) / 60.0f;
    float t = abs(fract(sec) - 0.5f);
    out_color = vec4(pos, t, 1.0f);
}
