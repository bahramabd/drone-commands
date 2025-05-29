#version 300 es

precision mediump float;

layout (location = 0) in vec2 local;
layout (location = 1) in vec4 rect;
layout (location = 2) in vec4 tex_rect;
layout (location = 3) in vec4 details;

out vec2 texture_coordinates;
flat out vec2 border_width;
flat out int type;

void main() {
    vec2 rect_position = rect.xy;
    vec2 rect_size = rect.zw;
    vec2 tex_position = tex_rect.xy;
    vec2 tex_size = tex_rect.zw;
    border_width = details.xy;
    type = int(details.w);

    vec2 out_pos = (rect_size * local + rect_position) * 2.0f - 1.0f;
    vec2 out_tex = (tex_size * vec2(local.s, 1.0f - local.t) + tex_position);
    gl_Position = vec4(out_pos, 0.0f, 1.0f);
    texture_coordinates = vec2(out_tex.s, out_tex.t);
}