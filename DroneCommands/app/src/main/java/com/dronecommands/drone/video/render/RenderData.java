package com.dronecommands.drone.video.render;

public record RenderData(Shader shader, long time, Texture texture, int width, int height) {
}
