package com.dronecommands.drone.video;

import android.graphics.Bitmap;

public interface VideoProvider {
    void start();

    void stop();

    Bitmap getFrame();
}
