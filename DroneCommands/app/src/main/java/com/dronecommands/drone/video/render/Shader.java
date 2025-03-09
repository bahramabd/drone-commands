package com.dronecommands.drone.video.render;

import android.opengl.GLES30;

public final class Shader {
    int program;

    public Shader(String vertex, String fragment) {
        program = loadProgram(vertex, fragment);
    }

    public void use() {
        GLES30.glUseProgram(program);
    }

    public int getUniformLocation(String name) {
        return GLES30.glGetUniformLocation(program, name);
    }

    static int loadShader(int type, String code) {
        var shader = GLES30.glCreateShader(type);
        GLES30.glShaderSource(shader, code);
        GLES30.glCompileShader(shader);

        var success = new int[1];
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, success, 0);
        if (success[0] == 0) {
            final var info = GLES30.glGetShaderInfoLog(shader);
            throw new RuntimeException(info);
        }

        return shader;
    }

    static int loadProgram(String vertex, String fragment) {
        var program = GLES30.glCreateProgram();
        var vertexShader = loadShader(GLES30.GL_VERTEX_SHADER, vertex);
        var fragmentShader = loadShader(GLES30.GL_FRAGMENT_SHADER, fragment);
        GLES30.glAttachShader(program, vertexShader);
        GLES30.glAttachShader(program, fragmentShader);
        GLES30.glLinkProgram(program);
        GLES30.glDeleteShader(vertexShader);
        GLES30.glDeleteShader(fragmentShader);

        var success = new int[1];
        GLES30.glGetProgramiv(program, GLES30.GL_LINK_STATUS, success, 0);
        if (success[0] == 0) {
            final var info = GLES30.glGetProgramInfoLog(program);
            throw new RuntimeException(info);
        }

        return program;
    }
}
