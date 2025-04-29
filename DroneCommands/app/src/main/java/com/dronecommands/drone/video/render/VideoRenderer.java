package com.dronecommands.drone.video.render;

import android.content.Context;
import android.opengl.GLES30;
import android.opengl.GLSurfaceView;
import android.util.Log;

import com.dronecommands.application.Application;
import com.dronecommands.application.ui.VideoSurface;
import com.dronecommands.drone.video.VideoProvider;

import java.io.IOException;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public final class VideoRenderer implements GLSurfaceView.Renderer {
    static final double ASPECT_RATIO = 960.0 / 720.0;
    final Context context;
    final VideoProvider provider;
    final VideoSurface surface;
    Shader squareShader;
    Square square;
    Square frame;
    Texture videoTexture;
    long frameNumber = 0;
    int width, height;

    public VideoRenderer(Context context, VideoProvider provider, VideoSurface surface) throws IOException {
        this.context = context;
        this.provider = provider;
        this.surface = surface;
        this.width = surface.getWidth();
        this.height = surface.getHeight();
    }

    @Override
    public void onSurfaceCreated(GL10 unused, EGLConfig config) {
        try {
            squareShader = new Shader(
                    Application.getAsset(context, "shaders/square.vert"),
                    Application.getAsset(context, "shaders/square.frag")
            );
            Log.d("SHADER", "Successfully created shaders");
        } catch (IOException e) {
            Log.e("SHADER", "Shader creation error", e);
        }
        square = new Square();
        frame = new Square();
        videoTexture = new Texture(960, 720);

        final var renderHeight = this.height;
        final var renderWidth = (int) (ASPECT_RATIO * this.height);
        final var blackBoxWidth = this.width - renderWidth;
        GLES30.glViewport(blackBoxWidth / 2, 0, renderWidth, renderHeight);
        GLES30.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
    }

    @Override
    public void onSurfaceChanged(GL10 unused, int width, int height) {
        this.width = width;
        this.height = height;

        final var renderHeight = this.height;
        final var renderWidth = (int) (ASPECT_RATIO * this.height);
        final var blackBoxWidth = this.width - renderWidth;
        GLES30.glViewport(blackBoxWidth / 2, 0, renderWidth, renderHeight);
    }

    @Override
    public void onDrawFrame(GL10 unused) {
        final var frameData = provider.getFrame();
        if (frameData == null) {
            return;
        }
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT);
        videoTexture.setTexture(frameData);

        square.render(new RenderData(squareShader, frameNumber, videoTexture, width, height));

        frameNumber += 1;
    }

    public void start() {
        provider.start();
    }

    public void stop() {
        provider.stop();
    }
}
