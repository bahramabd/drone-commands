#version 300 es

precision mediump float;

in vec2 texture_coordinates;
flat in vec2 border_width;
flat in int type;

uniform sampler2D screen_texture;
uniform sampler2D font_texture;

out vec4 out_color;

vec4 text() {
    vec2 texcoord = vec2(texture_coordinates.s, texture_coordinates.t);
    vec4 color = texture(font_texture, texture_coordinates);
    ivec2 sz = ivec2(1024, 128);
    vec2 d = vec2(dFdx(texcoord.x) * float(sz.x), dFdy(texcoord.y) * float(sz.y));
    float to_pixels = 8.0f * inversesqrt(d.x * d.x + d.y * d.y);
    float signed_distance = color.r;
    float w = fwidth(signed_distance);
    float opacity = smoothstep(0.5f - w, 0.5 + w, signed_distance);
    float text_color = smoothstep(0.0f, 1.0f, opacity - 0.1f);
    return vec4(text_color, text_color, text_color, opacity);
}

vec4 screen() {
    vec4 color = texture(screen_texture, texture_coordinates);
    return color;
}

vec4 border() {
    if (!(any(lessThan(texture_coordinates, border_width)) || any(greaterThan(texture_coordinates, (1.0f - border_width))))) {
        return vec4(0);
    } else {
        return vec4(1.0f);
    }
}

void main() {
    switch (type) {
        case 0:
            out_color = text();
            break;
        case 1:
            out_color = screen();
            break;
        case 2:
            out_color = border();
            break;
    }
}
