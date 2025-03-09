package com.dronecommands.drone.video.render;

import android.content.Context;
import android.opengl.GLES30;
import android.opengl.GLSurfaceView;
import android.util.Log;

import com.dronecommands.application.Application;

import java.io.IOException;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public final class VideoRenderer implements GLSurfaceView.Renderer {
    Shader squareShader;
    Renderable square;
    final Context context;
    long frame = 0;

    public VideoRenderer(Context context) {
        this.context = context;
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

        GLES30.glClearColor(1.0f, 0.0f, 1.0f, 1.0f);
    }

    @Override
    public void onSurfaceChanged(GL10 unused, int width, int height) {
        GLES30.glViewport(0, 0, width, height);
    }

    @Override
    public void onDrawFrame(GL10 unused) {
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT);
        square.render(new RenderData(squareShader, frame));
        frame += 1;
    }
}
