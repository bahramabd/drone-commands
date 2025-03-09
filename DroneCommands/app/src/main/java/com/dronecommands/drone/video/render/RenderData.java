package com.dronecommands.drone.video.render;

public final class RenderData {
    public Shader shader;
    public long time;

    public RenderData(Shader shader, long time) {
        this.shader = shader;
        this.time = time;
    }
}
