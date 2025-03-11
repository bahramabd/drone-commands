package com.dronecommands.application.ui;

import android.app.Activity;
import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;

import com.dronecommands.drone.video.GradientVideoProvider;
import com.dronecommands.drone.video.render.VideoRenderer;

public final class VideoSurface extends GLSurfaceView {
    private final Renderer renderer;

    public VideoSurface(Context context, AttributeSet attrs) {
        super(context, attrs);

        setEGLContextClientVersion(2);

        renderer = new VideoRenderer(
                context,
                new GradientVideoProvider(1280, 720, (Activity) context, this),
                this
        );
        setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
    }
}
