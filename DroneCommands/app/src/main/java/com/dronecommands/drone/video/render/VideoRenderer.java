package com.dronecommands.drone.video.render;

import android.content.Context;
import android.graphics.RectF;
import android.opengl.GLES30;
import android.opengl.GLSurfaceView;
import android.os.SystemClock;
import android.util.Log;

import com.dronecommands.algorithm.ObjectDetection;
import com.dronecommands.application.Application;
import com.dronecommands.application.ui.VideoSurface;
import com.dronecommands.drone.video.VideoProvider;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Timer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public final class VideoRenderer implements GLSurfaceView.Renderer {
    static final double ASPECT_RATIO = 960.0 / 720.0;
    final Context context;
    final VideoProvider provider;
    final VideoSurface surface;
    Shader squareShader;
    Square square;
    Texture videoTexture;
    Texture fontTexture;
    long frameNumber = 0;
    ObjectDetection detector;
    int width, height;
    Timer timer;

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
            return;
        }
        square = new Square();
        videoTexture = new Texture(960, 720);
        try {
            fontTexture = new Texture(Application.getRawAsset(context, "font.png"));
        } catch (IOException e) {
            Log.e("TEXTURE", "Font texture creation error", e);
            return;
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
        var start = SystemClock.elapsedRealtime();
        final var frameData = provider.getFrame();
        if (frameData == null) {
            return;
        }
        squareShader.use();
        final var renderData = new ArrayList<RenderData>();
        videoTexture.setTexture(frameData);

        videoTexture.use(Renderable.SCREEN_TEXTURE);
        fontTexture.use(Renderable.FONT_TEXTURE);

        final var screenTextureLocation = squareShader.getUniformLocation("screen_texture");
        final var fontTextureLocation = squareShader.getUniformLocation("font_texture");
        GLES30.glUniform1i(screenTextureLocation, Renderable.SCREEN_TEXTURE);
        GLES30.glUniform1i(fontTextureLocation, Renderable.FONT_TEXTURE);

        screenQuad(renderData);

        final var detections = detector.detect(frameData);
//        final var detections = new ArrayList<ObjectDetection.Result>();
        if (!detections.isEmpty()) {
            Log.d("Detection", "Detected " + detections.size() + " humans");
            final var detection = detections.get(0);
            Log.d("Detection", "Detected " + detection.category() + " at " + detection.location());
        }
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT);

        for (final var detection : detections) {
            final var rect = detection.location();
            final var type = detection.category();
            match(renderData, type.toUpperCase(), rect);
        }

        square.render(renderData);
        frameNumber += 1;
        var end = SystemClock.elapsedRealtime();
        Log.d("Render", String.valueOf(1000.0 / (end - start)));
    }

    public void start() {
        provider.start();
    }

    public void stop() {
        provider.stop();
    }

    void screenQuad(ArrayList<RenderData> renderData) {
        renderData.add(
                new RenderData(
                        0f, 0f,
                        1f, 1f,
                        0f, 0f,
                        1f, 1f,
                        0f, 0f,
                        Renderable.SCREEN_TEXTURE, RenderData.SCREEN
                )
        );
    }

    void frame(ArrayList<RenderData> renderData, float offsetX, float offsetY, float width, float height, int border) {
        renderData.add(
                new RenderData(
                        offsetX, 1.0f - offsetY,
                        width, height,
                        0, 0,
                        1, 1,
                        border / (width * 960f), border / (height * 720f),
                        Renderable.SCREEN_TEXTURE, RenderData.FRAME
                )
        );
    }

    void match(ArrayList<RenderData> renderData, String type, RectF rect) {
        final var width = rect.right - rect.left;
        final var height = rect.bottom - rect.top;
        frame(
                renderData,
                rect.left / 960f, rect.bottom / 720f,
                width / 960f, height / 720f,
                4
        );

        Text.render(renderData, type, 32, rect.left / 960f, 1f - (rect.top / 720f));
    }
}
