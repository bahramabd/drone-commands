package com.dronecommands.drone.video.render;

public class Frame {
    public int width;
    public int height;
    public byte[] data;

    public Frame(int width, int height, byte[] data) {
        this.width = width;
        this.height = height;
        this.data = data;
    }
}
