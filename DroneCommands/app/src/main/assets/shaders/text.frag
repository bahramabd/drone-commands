#version 300 es

precision mediump float;

uniform sampler2D image;

in vec2 pos;
in vec2 tex;

out vec4 out_color;

void main() {
    vec2 texcoord = vec2(tex.s, tex.t);
    vec4 color = texture(image, texcoord);
    ivec2 sz = ivec2(1024, 128);
    vec2 d = vec2(dFdx(texcoord.x) * float(sz.x), dFdy(texcoord.y) * float(sz.y));
    float to_pixels = 8.0f * inversesqrt(d.x * d.x + d.y * d.y);
    float signed_distance = color.r;
    float w = fwidth(signed_distance);
    float opacity = smoothstep(0.5f - w, 0.5 + w, signed_distance);

    out_color = vec4(0, 0, 0, opacity);
//    out_color = vec4(0, 0, 0, 1);
}