package com.dronecommands.drone.video.render;

public final class RenderData {
    public Shader shader;
    public long time;
    public Texture texture;

    public RenderData(Shader shader, long time, Texture texture) {
        this.shader = shader;
        this.time = time;
        this.texture = texture;
    }
}
