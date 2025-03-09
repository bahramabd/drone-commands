package com.dronecommands.application.ui;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;

import com.dronecommands.drone.video.render.VideoRenderer;

public final class VideoSurface extends GLSurfaceView {
    private final Renderer renderer;

    public VideoSurface(Context context) {
        super(context);

        setEGLContextClientVersion(3);

        renderer = new VideoRenderer(context);
        setRenderer(renderer);
    }

    public VideoSurface(Context context, AttributeSet attrs) {
        super(context, attrs);

        setEGLContextClientVersion(2);

        renderer = new VideoRenderer(context);
        setRenderer(renderer);
    }
}
