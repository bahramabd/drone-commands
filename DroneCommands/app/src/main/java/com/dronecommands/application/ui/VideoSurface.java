package com.dronecommands.application.ui;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;

import com.dronecommands.drone.video.DroneVideoProvider;
import com.dronecommands.drone.video.GradientVideoProvider;
import com.dronecommands.drone.video.render.VideoRenderer;

public final class VideoSurface extends GLSurfaceView {

    public VideoSurface(Context context, AttributeSet attrs) {
        super(context, attrs);

        setEGLContextClientVersion(2);

        Renderer renderer = new VideoRenderer(
                context,
                new GradientVideoProvider(960, 720, this),
                this
        );
        setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
    }
}
