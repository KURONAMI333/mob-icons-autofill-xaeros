package com.kuronami.mobiconsautofill.generate;

import com.kuronami.mobiconsautofill.capture.CapturedQuad;

import java.util.List;

/** Axis-aligned capture bounds in blocks. Y grows up, the portrait looks down -Z. */
public record Bounds(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
    public static Bounds of(List<CapturedQuad> quads) {
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float minZ = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;
        float maxZ = -Float.MAX_VALUE;
        for (CapturedQuad quad : quads) {
            for (int i = 0; i < 4; i++) {
                minX = Math.min(minX, quad.x(i));
                minY = Math.min(minY, quad.y(i));
                minZ = Math.min(minZ, quad.z(i));
                maxX = Math.max(maxX, quad.x(i));
                maxY = Math.max(maxY, quad.y(i));
                maxZ = Math.max(maxZ, quad.z(i));
            }
        }
        return new Bounds(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public float width() {
        return maxX - minX;
    }

    public float height() {
        return maxY - minY;
    }

    public float depth() {
        return maxZ - minZ;
    }
}
