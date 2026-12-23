package com.kuronami.mobiconsautofill.generate;

import com.kuronami.mobiconsautofill.capture.CapturedQuad;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HeadRegionSelectorTest {

    static CapturedQuad quad(float x0, float y0, float z0, float x1, float y1, float z1) {
        float[][] positions = {
                {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}
        };
        float[][] uvs = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
        int[] colors = {0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF};
        return new CapturedQuad(positions, uvs, colors, "test:texture");
    }

    static void addBox(List<CapturedQuad> quads, float x0, float y0, float z0, float x1, float y1, float z1) {
        quads.add(quad(x0, y0, z0, x1, y1, z1));
        quads.add(quad(x0, y0, z0, x0, y1, z1));
        quads.add(quad(x1, y0, z0, x1, y1, z1));
        quads.add(quad(x0, y0, z0, x1, y0, z1));
        quads.add(quad(x0, y1, z0, x1, y1, z1));
        quads.add(quad(x0, y0, z0, x1, y1, z1));
    }

    @Test
    void humanoidUsesHeadCloseUp() {
        List<CapturedQuad> quads = new ArrayList<>();
        addBox(quads, -0.25F, 1.45F, -0.25F, 0.25F, 1.95F, 0.25F); // head
        addBox(quads, -0.3F, 0.75F, -0.15F, 0.3F, 1.45F, 0.15F);   // torso
        addBox(quads, -0.25F, 0.0F, -0.15F, -0.05F, 0.75F, 0.15F); // leg
        addBox(quads, 0.05F, 0.0F, -0.15F, 0.25F, 0.75F, 0.15F);   // leg
        Bounds bounds = Bounds.of(quads);
        Region region = HeadRegionSelector.select(quads, bounds, 1.62F, 1.95F);
        assertEquals(RegionMode.HEAD, region.mode());
        assertTrue(region.bounds().minY() > bounds.minY() + 0.5F, "head region must not include the legs");
    }

    @Test
    void spiderFallsBackToFullBody() {
        List<CapturedQuad> quads = new ArrayList<>();
        addBox(quads, -0.2F, 0.4F, -0.2F, 0.2F, 0.8F, 0.2F); // small body
        for (int i = 0; i < 8; i++) {
            float offset = (i - 3.5F) * 0.12F;
            addBox(quads, -0.9F + offset, 0.0F, -0.7F, -0.6F + offset, 0.1F, 0.7F); // long legs
        }
        Bounds bounds = Bounds.of(quads);
        Region region = HeadRegionSelector.select(quads, bounds, 0.7F, 0.9F);
        assertEquals(RegionMode.FULL, region.mode());
    }

    @Test
    void longFlatFishFallsBackToFullBody() {
        List<CapturedQuad> quads = new ArrayList<>();
        addBox(quads, -0.1F, 0.2F, -0.5F, 0.1F, 0.4F, 0.5F); // long thin body
        Bounds bounds = Bounds.of(quads);
        Region region = HeadRegionSelector.select(quads, bounds, 0.3F, 0.4F);
        assertEquals(RegionMode.FULL, region.mode());
    }

    @Test
    void emptyCaptureFallsBack() {
        List<CapturedQuad> quads = new ArrayList<>();
        Bounds bounds = new Bounds(0, 0, 0, 1, 1, 1);
        assertEquals(RegionMode.FULL, HeadRegionSelector.select(quads, bounds, 0.5F, 1.0F).mode());
    }
}
