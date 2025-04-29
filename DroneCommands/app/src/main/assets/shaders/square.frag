#version 300 es

precision mediump float;

uniform uint time;

uniform sampler2D image;

uniform vec2 border_width;

in vec2 pos;
in vec2 tex;

out vec4 out_color;

void main() {
    vec2 texcoord = vec2(tex.x, 1.0f - tex.y);
    if (border_width != vec2(0.0f, 0.0f)) {
        if(!(any(lessThan(tex, border_width)) || any(greaterThan(tex, (1.0f - border_width))))) {
            discard;
        } else {
            out_color = vec4(1.0f);
        }
    } else {
        out_color = texture(image, texcoord);
    }
}
