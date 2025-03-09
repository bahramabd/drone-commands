package com.dronecommands.drone.video;

import android.view.TextureView;

public interface VideoStreamer {
    void startVideoStream(TextureView videoTextureView);

    void stopVideoStream();
}
