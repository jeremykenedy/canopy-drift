package com.jeremykenedy.canopydrift;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.os.SystemClock;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class ForestRenderer extends GLSurfaceView implements GLSurfaceView.Renderer {
    private static final int STRIDE = NatureWorld.STRIDE * 4;
    private final SceneSettings settings;
    private final float[] projection = new float[16],
            view = new float[16],
            combined = new float[16];
    private final float[] eye = new float[3], sky = new float[3], light = new float[3];
    private int program, buffer, vertices, transparent, width = 1, height = 1;
    private int uMatrix, uEye, uTime;
    private int atlas, foliage, skyProgram, skyPosition, skyTime, skyResolution, skyNight;
    private final FloatBuffer skyVertices =
            ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder()).asFloatBuffer();
    private final int[] attributes = new int[5];
    private long began, pausedAt;
    private volatile boolean running;
    private final Runnable frame =
            new Runnable() {
                @Override
                public void run() {
                    if (!running) return;
                    requestRender();
                    postDelayed(this, 1000 / settings.frameRate);
                }
            };

    ForestRenderer(Context context, SceneSettings settings) {
        super(context);
        this.settings = settings;
        skyVertices.put(new float[] {-1, -1, 1, -1, -1, 1, 1, 1}).position(0);
        setEGLContextClientVersion(2);
        setEGLConfigChooser(8, 8, 8, 0, 16, 0);
        setPreserveEGLContextOnPause(true);
        setRenderer(this);
        setRenderMode(RENDERMODE_WHEN_DIRTY);
    }

    void start() {
        if (running) return;
        if (pausedAt != 0) began += SystemClock.uptimeMillis() - pausedAt;
        pausedAt = 0;
        running = true;
        onResume();
        removeCallbacks(frame);
        post(frame);
    }

    void stop() {
        if (!running) return;
        running = false;
        pausedAt = SystemClock.uptimeMillis();
        removeCallbacks(frame);
        onPause();
    }

    private String asset(String name) {
        try (InputStream input = getContext().getAssets().open(name)) {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] bytes = new byte[4096];
            int n;
            while ((n = input.read(bytes)) != -1) output.write(bytes, 0, n);
            return output.toString("UTF-8");
        } catch (IOException error) {
            throw new IllegalStateException("Scene shader could not load", error);
        }
    }

    private static int shader(int type, String source) {
        int id = GLES20.glCreateShader(type);
        GLES20.glShaderSource(id, source);
        GLES20.glCompileShader(id);
        int[] ok = new int[1];
        GLES20.glGetShaderiv(id, GLES20.GL_COMPILE_STATUS, ok, 0);
        if (ok[0] == 0) throw new IllegalStateException(GLES20.glGetShaderInfoLog(id));
        return id;
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        int vertex = shader(GLES20.GL_VERTEX_SHADER, asset("nature.vert"));
        int fragment = shader(GLES20.GL_FRAGMENT_SHADER, asset("nature.frag"));
        program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, vertex);
        GLES20.glAttachShader(program, fragment);
        GLES20.glLinkProgram(program);
        int[] ok = new int[1];
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, ok, 0);
        if (ok[0] == 0) throw new IllegalStateException(GLES20.glGetProgramInfoLog(program));
        GLES20.glDeleteShader(vertex);
        GLES20.glDeleteShader(fragment);

        int skyVertex = shader(GLES20.GL_VERTEX_SHADER, asset("sky.vert"));
        int skyFragment = shader(GLES20.GL_FRAGMENT_SHADER, asset("sky.frag"));
        skyProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(skyProgram, skyVertex);
        GLES20.glAttachShader(skyProgram, skyFragment);
        GLES20.glLinkProgram(skyProgram);
        GLES20.glGetProgramiv(skyProgram, GLES20.GL_LINK_STATUS, ok, 0);
        if (ok[0] == 0) throw new IllegalStateException(GLES20.glGetProgramInfoLog(skyProgram));
        GLES20.glDeleteShader(skyVertex);
        GLES20.glDeleteShader(skyFragment);
        skyPosition = GLES20.glGetAttribLocation(skyProgram, "position");
        skyTime = GLES20.glGetUniformLocation(skyProgram, "time");
        skyResolution = GLES20.glGetUniformLocation(skyProgram, "resolution");
        skyNight = GLES20.glGetUniformLocation(skyProgram, "night");
        int[] textures = new int[2];
        GLES20.glGenTextures(2, textures, 0);
        atlas = textures[0];
        foliage = textures[1];
        for (int i = 0; i < 2; i++) {
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textures[i]);
            GLES20.glTexParameteri(
                    GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(
                    GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(
                    GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(
                    GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
            try (InputStream input =
                    getContext()
                            .getAssets()
                            .open(i == 0 ? "forest-materials.png" : "leaf-materials.png")) {
                Bitmap bitmap = BitmapFactory.decodeStream(input);
                if (bitmap == null)
                    throw new IllegalStateException("Scene materials could not load");
                GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0);
                bitmap.recycle();
            } catch (IOException error) {
                throw new IllegalStateException("Scene materials could not load", error);
            }
        }
        GLES20.glUseProgram(program);
        float[] data =
                new NatureWorld(
                                settings.waterfall,
                                settings.environment,
                                settings.season,
                                settings.species,
                                settings.leaves,
                                settings.fallStyle)
                        .vertices();
        // Put the rock range before alpha particles without retaining a second mesh.
        float[] opaqueFirst = new float[data.length];
        int write = 0;
        for (int v = 0; v < data.length; v += NatureWorld.STRIDE)
            if (data[v + 11] < 6 || data[v + 11] >= 9) {
                System.arraycopy(data, v, opaqueFirst, write, NatureWorld.STRIDE);
                write += NatureWorld.STRIDE;
            }
        transparent = write / NatureWorld.STRIDE;
        for (int v = 0; v < data.length; v += NatureWorld.STRIDE)
            if (data[v + 11] >= 6 && data[v + 11] < 9) {
                System.arraycopy(data, v, opaqueFirst, write, NatureWorld.STRIDE);
                write += NatureWorld.STRIDE;
            }
        vertices = data.length / NatureWorld.STRIDE;
        FloatBuffer mesh =
                ByteBuffer.allocateDirect(data.length * 4)
                        .order(ByteOrder.nativeOrder())
                        .asFloatBuffer();
        mesh.put(opaqueFirst).position(0);
        int[] ids = new int[1];
        GLES20.glGenBuffers(1, ids, 0);
        buffer = ids[0];
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffer);
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, data.length * 4, mesh, GLES20.GL_STATIC_DRAW);
        uMatrix = GLES20.glGetUniformLocation(program, "viewProjection");
        uEye = GLES20.glGetUniformLocation(program, "eye");
        uTime = GLES20.glGetUniformLocation(program, "time");
        uniform("night", settings.night);
        GLES20.glUniform1i(GLES20.glGetUniformLocation(program, "materials"), 0);
        uniform("wind", settings.wind);
        uniform("direction", settings.direction);
        uniform("flow", settings.flow);
        uniform("fog", settings.fog);
        uniform("mist", settings.mist);
        uniform("foam", settings.foam);
        uniform("rays", settings.rays);
        uniform("exposure", settings.exposure);
        uniform("waterWidth", settings.waterWidth);
        uniform("turbulence", settings.turbulence);
        uniform("species", settings.species);
        uniform("season", settings.season);
        GLES20.glUniform1i(GLES20.glGetUniformLocation(program, "leaves"), 1);
        uniform("leafSize", settings.leafSize);
        uniform("sway", settings.sway);
        if (settings.night > .5f) {
            sky[0] = .022f;
            sky[1] = .045f;
            sky[2] = .075f;
            light[0] = .36f;
            light[1] = .53f;
            light[2] = .74f;
        } else if (settings.night > .1f) {
            sky[0] = .31f;
            sky[1] = .27f;
            sky[2] = .22f;
            light[0] = 1.25f;
            light[1] = .74f;
            light[2] = .38f;
        } else {
            sky[0] = .61f;
            sky[1] = .69f;
            sky[2] = .72f;
            light[0] = 1.12f;
            light[1] = 1.04f;
            light[2] = .78f;
        }
        GLES20.glUniform3fv(GLES20.glGetUniformLocation(program, "sky"), 1, sky, 0);
        GLES20.glUniform3fv(GLES20.glGetUniformLocation(program, "lightColor"), 1, light, 0);
        String[] names = {"position", "normal", "color", "texcoord", "material"};
        for (int i = 0; i < names.length; i++)
            attributes[i] = GLES20.glGetAttribLocation(program, names[i]);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDepthFunc(GLES20.GL_LEQUAL);
        began = SystemClock.uptimeMillis();
    }

    private void uniform(String name, float value) {
        GLES20.glUniform1f(GLES20.glGetUniformLocation(program, name), value);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        this.width = width;
        this.height = height;
        GLES20.glViewport(0, 0, width, height);
        Matrix.perspectiveM(
                projection,
                0,
                settings.waterfall ? 52 : 58,
                width / (float) Math.max(1, height),
                .1f,
                85f);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        if (!running) return;
        float t = (SystemClock.uptimeMillis() - began) / 1000f;
        GLES20.glClearColor(sky[0], sky[1], sky[2], 1);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);
        GLES20.glDisable(GLES20.GL_BLEND);
        GLES20.glDepthMask(false);
        GLES20.glUseProgram(skyProgram);
        GLES20.glUniform1f(skyTime, t);
        GLES20.glUniform1f(skyNight, settings.night);
        GLES20.glUniform2f(skyResolution, width, height);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0);
        GLES20.glEnableVertexAttribArray(skyPosition);
        GLES20.glVertexAttribPointer(skyPosition, 2, GLES20.GL_FLOAT, false, 0, skyVertices);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
        GLES20.glDisableVertexAttribArray(skyPosition);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glDepthMask(true);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE1);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, foliage);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, atlas);
        GLES20.glUseProgram(program);
        float movement = settings.camera;
        eye[0] = (float) Math.sin(t * .031f) * movement * (settings.waterfall ? .85f : 1.5f);
        eye[1] = settings.waterfall ? 3.1f : 2.4f;
        eye[2] = settings.waterfall ? 7.7f : 7f;
        Matrix.setLookAtM(
                view,
                0,
                eye[0],
                eye[1],
                eye[2],
                settings.waterfall ? 0 : eye[0] * .2f,
                settings.waterfall ? 3.1f : 4.5f,
                -13,
                0,
                1,
                0);
        Matrix.multiplyMM(combined, 0, projection, 0, view, 0);
        GLES20.glUniformMatrix4fv(uMatrix, 1, false, combined, 0);
        GLES20.glUniform3fv(uEye, 1, eye, 0);
        GLES20.glUniform1f(uTime, t);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, buffer);
        int[] sizes = {3, 3, 3, 2, 1}, offsets = {0, 12, 24, 36, 44};
        for (int i = 0; i < attributes.length; i++) {
            int slot = attributes[i];
            if (slot >= 0) {
                GLES20.glEnableVertexAttribArray(slot);
                GLES20.glVertexAttribPointer(
                        slot, sizes[i], GLES20.GL_FLOAT, false, STRIDE, offsets[i]);
            }
        }
        GLES20.glDisable(GLES20.GL_BLEND);
        GLES20.glDepthMask(true);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, transparent);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glDepthMask(false);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, transparent, vertices - transparent);
        GLES20.glDepthMask(true);
    }
}
