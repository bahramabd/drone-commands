package com.dronecommands.drone.video.render;

import android.content.Context;
import android.opengl.GLES30;
import android.opengl.GLSurfaceView;
import android.util.Log;

import com.dronecommands.algorithm.ObjectDetection;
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
    ObjectDetection detector;
    int width, height;
    Text text;

    public VideoRenderer(Context context, VideoProvider provider, VideoSurface surface) throws IOException {
        this.context = context;
        this.provider = provider;
        this.surface = surface;
        this.detector = new ObjectDetection(context);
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
        try {
            text = new Text(context);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        final var renderHeight = this.height;
        final var renderWidth = (int) (ASPECT_RATIO * this.height);
        final var blackBoxWidth = this.width - renderWidth;

        GLES30.glEnable(GLES30.GL_BLEND);
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA);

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
        //final var detections = detector.detectHuman(frameData);
        //Log.d("Detection", "Detected " + detections.size() + " hyumans");
        //if (!detections.isEmpty()) {
        //    final var detection = detections.get(0);
        //    Log.d("Detection", "Detected " + detection.category() + " at " + detection.location());
        //}
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT);
        videoTexture.setTexture(frameData);

        square.render(new RenderData(squareShader, frameNumber, videoTexture, width, height));

        text.render("zortium");

        //frame.borderWidth(4);
        //for (final var detection : detections) {
        //final var r = detection.location();
        //frame.rect(new RectF(r.left / width, 1.0f - r.top / height, r.right / width, 1.0f - r.bottom / height));
        //frame.render(new RenderData(squareShader, frameNumber, null, width, height));
        //}

        frameNumber += 1;
    }

    public void start() {
        provider.start();
    }

    public void stop() {
        provider.stop();
    }
}
