package com.dronecommands.application.ui;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;

import com.dronecommands.drone.video.DroneVideoProvider;
import com.dronecommands.drone.video.GradientVideoProvider;
import com.dronecommands.drone.video.ImageVideoProvider;
import com.dronecommands.drone.video.VideoProvider;
import com.dronecommands.drone.video.render.VideoRenderer;

import java.io.IOException;

public final class VideoSurface extends GLSurfaceView {
    VideoRenderer renderer;

    public VideoSurface(Context context, AttributeSet attrs) throws IOException {
        super(context, attrs);

        setEGLContextClientVersion(2);
        VideoProvider provider;
        provider = new GradientVideoProvider(960, 720, this);
        provider = new ImageVideoProvider(960, 720, this);
        provider = new DroneVideoProvider(this);

        renderer = new VideoRenderer(context, provider, this);
        setRenderer(renderer);
        setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);
    }

    public void start() {
        renderer.start();
    }

    public void stop() {
        renderer.stop();
    }
}
