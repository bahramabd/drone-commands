#version 300 es

precision mediump float;

layout (location = 0) in vec2 position;
layout (location = 1) in vec2 texcoord;

out vec2 pos;
out vec2 tex;

uniform vec4 rect;
uniform vec4 text;

void main() {
    vec2 rectangle_position = rect.xy;
    vec2 rectangle_size = rect.zw;
    vec2 texture_position = text.xy;
    vec2 texture_size = text.zw;

    vec2 out_pos = (rectangle_size * texcoord + rectangle_position);
    vec2 out_tex = (texture_size * vec2(texcoord.s, 1.0f - texcoord.t) + texture_position);
    pos = out_pos;
    tex = out_tex;
    gl_Position = vec4(out_pos, 0.0f, 1.0f);
}