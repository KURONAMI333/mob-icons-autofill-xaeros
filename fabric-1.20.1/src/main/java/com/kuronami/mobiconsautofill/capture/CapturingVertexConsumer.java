package com.kuronami.mobiconsautofill.capture;

import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Accumulates vertices the way BufferBuilder does: vertex() starts a vertex,
 * the following color/uv calls belong to it, endVertex() completes it, and
 * every four completed vertices make one quad.
 */
final class CapturingVertexConsumer implements VertexConsumer {
    private static final int WHITE = 0xFFFFFFFF;

    private final CaptureBuffer sink;
    private final String texture;
    private final float[][] positions = new float[4][3];
    private final float[][] uvs = new float[4][2];
    private final int[] colors = new int[4];

    private int completed;
    private boolean hasPending;
    private float pendingX;
    private float pendingY;
    private float pendingZ;
    private float pendingU;
    private float pendingV;
    private int pendingColor = WHITE;

    CapturingVertexConsumer(CaptureBuffer sink, String texture) {
        this.sink = sink;
        this.texture = texture;
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        flushPending();
        pendingX = (float) x;
        pendingY = (float) y;
        pendingZ = (float) z;
        pendingU = 0.0F;
        pendingV = 0.0F;
        pendingColor = WHITE;
        hasPending = true;
        return this;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        pendingColor = ((alpha & 0xFF) << 24) | ((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF);
        return this;
    }

    @Override
    public VertexConsumer uv(float u, float v) {
        pendingU = u;
        pendingV = v;
        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer uv2(int u, int v) {
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        return this;
    }

    @Override
    public void endVertex() {
        // The vertex stays pending until the next vertex() or finish(), so a
        // renderer that omits endVertex() still loses nothing.
    }

    @Override
    public void defaultColor(int red, int green, int blue, int alpha) {
    }

    @Override
    public void unsetDefaultColor() {
    }

    void flushPending() {
        if (!hasPending) {
            return;
        }
        positions[completed][0] = pendingX;
        positions[completed][1] = pendingY;
        positions[completed][2] = pendingZ;
        uvs[completed][0] = pendingU;
        uvs[completed][1] = pendingV;
        colors[completed] = pendingColor;
        completed++;
        hasPending = false;
        if (completed == 4) {
            sink.add(positions, uvs, colors, texture);
            completed = 0;
        }
    }
}
