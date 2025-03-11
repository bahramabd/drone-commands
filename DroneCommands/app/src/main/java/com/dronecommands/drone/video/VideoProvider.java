package com.dronecommands.drone.video;

public interface VideoProvider {
    void start();

    void stop();

    byte[] getFrame();
}
