package com.kuronami.mobiconsautofill.capture;

/** One captured model quad: four vertices with position, UV, vertex tint and texture. */
public final class CapturedQuad {
    private final float[][] positions;
    private final float[][] uvs;
    private final int[] colors;
    private final String texture;

    public CapturedQuad(float[][] positions, float[][] uvs, int[] colors, String texture) {
        this.positions = positions;
        this.uvs = uvs;
        this.colors = colors;
        this.texture = texture;
    }

    public float x(int vertex) {
        return positions[vertex][0];
    }

    public float y(int vertex) {
        return positions[vertex][1];
    }

    public float z(int vertex) {
        return positions[vertex][2];
    }

    public float u(int vertex) {
        return uvs[vertex][0];
    }

    public float v(int vertex) {
        return uvs[vertex][1];
    }

    /** Vertex tint as ARGB. */
    public int color(int vertex) {
        return colors[vertex];
    }

    /** Texture resource id (namespace:path), or null when the quad has no usable texture. */
    public String texture() {
        return texture;
    }

    public static int vertexCount() {
        return 4;
    }
}
