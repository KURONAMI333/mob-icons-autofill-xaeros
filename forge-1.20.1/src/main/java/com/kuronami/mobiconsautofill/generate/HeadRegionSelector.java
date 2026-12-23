package com.kuronami.mobiconsautofill.generate;

import com.kuronami.mobiconsautofill.capture.CapturedQuad;

import java.util.List;

/**
 * Decides between a head close-up and the whole body from the captured mesh alone.
 * Head candidates are the vertices above (eye height - 30% of the body height) and
 * near the front of the bounding box; tails, wings and far legs fall outside. When
 * the candidates are too few, or collapse into a sliver (fish, snakes, spiders,
 * slimes, multi-headed bosses), the full front view wins.
 */
public final class HeadRegionSelector {
    static final float HEAD_BAND_BELOW_EYE = 0.30F;
    static final float FRONT_DEPTH_FRACTION = 0.55F;
    static final float MIN_HEAD_VERTEX_FRACTION = 0.12F;
    static final float MIN_HEAD_ASPECT = 0.15F;
    static final float MAX_HEAD_ASPECT = 6.5F;

    private HeadRegionSelector() {
    }

    public static Region select(List<CapturedQuad> quads, Bounds full, float eyeY, float entityHeight) {
        float height = Math.max(entityHeight, 0.1F);
        float bandFloor = Math.max(full.minY(), eyeY - HEAD_BAND_BELOW_EYE * height);
        float depth = Math.max(full.depth(), 1.0E-4F);
        float frontCut = full.maxZ() - FRONT_DEPTH_FRACTION * depth;

        int total = 0;
        int head = 0;
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float minZ = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;
        float maxZ = -Float.MAX_VALUE;
        for (CapturedQuad quad : quads) {
            for (int i = 0; i < 4; i++) {
                total++;
                float x = quad.x(i);
                float y = quad.y(i);
                float z = quad.z(i);
                if (y >= bandFloor && z >= frontCut) {
                    head++;
                    minX = Math.min(minX, x);
                    minY = Math.min(minY, y);
                    minZ = Math.min(minZ, z);
                    maxX = Math.max(maxX, x);
                    maxY = Math.max(maxY, y);
                    maxZ = Math.max(maxZ, z);
                }
            }
        }
        if (total == 0 || head == 0) {
            return new Region(RegionMode.FULL, full);
        }
        float fraction = head / (float) total;
        float width = maxX - minX;
        float heightOfHead = maxY - minY;
        float aspect = width / Math.max(heightOfHead, 1.0E-4F);
        boolean zoomsIn = width < full.width() * 0.98F || heightOfHead < full.height() * 0.98F;
        boolean usable = zoomsIn
                && fraction >= MIN_HEAD_VERTEX_FRACTION
                && aspect >= MIN_HEAD_ASPECT
                && aspect <= MAX_HEAD_ASPECT;
        if (!usable) {
            return new Region(RegionMode.FULL, full);
        }
        return new Region(RegionMode.HEAD, new Bounds(minX, minY, minZ, maxX, maxY, maxZ));
    }
}
