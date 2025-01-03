package com.dronecommands;

import android.view.TextureView;

public interface VideoStreamer {
    void startVideoStream(TextureView videoTextureView);
    void stopVideoStream();
}
