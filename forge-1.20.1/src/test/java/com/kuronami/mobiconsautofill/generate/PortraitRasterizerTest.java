package com.kuronami.mobiconsautofill.generate;

import com.kuronami.mobiconsautofill.capture.CapturedQuad;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PortraitRasterizerTest {
    private static final int RED = 0xFFFF0000;
    private static final int GREEN = 0xFF00FF00;
    private static final int BLUE = 0xFF0000FF;
    private static final int WHITE = 0xFFFFFFFF;

    static CapturedQuad quad(float[][] positions, float[][] uvs, int color) {
        int[] colors = {color, color, color, color};
        return new CapturedQuad(positions, uvs, colors, "test:texture");
    }

    static CapturedQuad flatQuad(float x0, float y0, float x1, float y1, float z, int color) {
        float[][] positions = {{x0, y0, z}, {x1, y0, z}, {x1, y1, z}, {x0, y1, z}};
        float[][] uvs = {{0, 1}, {1, 1}, {1, 0}, {0, 0}};
        return quad(positions, uvs, color);
    }

    static void addBox(List<CapturedQuad> quads, float x0, float y0, float z0, float x1, float y1, float z1, int color) {
        float[][] front = {{x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}};
        float[][] back = {{x1, y0, z0}, {x0, y0, z0}, {x0, y1, z0}, {x1, y1, z0}};
        float[][] left = {{x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}, {x0, y1, z0}};
        float[][] right = {{x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}, {x1, y1, z1}};
        float[][] bottom = {{x0, y0, z0}, {x1, y0, z0}, {x1, y0, z1}, {x0, y0, z1}};
        float[][] top = {{x0, y1, z1}, {x1, y1, z1}, {x1, y1, z0}, {x0, y1, z0}};
        float[][] uvs = {{0, 1}, {1, 1}, {1, 0}, {0, 0}};
        for (float[][] face : List.of(front, back, left, right, bottom, top)) {
            quads.add(quad(face, uvs, color));
        }
    }

    @Test
    void drawsQuadAndOutlinesIt() {
        List<CapturedQuad> quads = List.of(flatQuad(-1, -1, 1, 1, 0, WHITE));
        Bounds bounds = Bounds.of(quads);
        RgbaImage image = PortraitRasterizer.rasterize(quads, bounds, (texture, u, v) -> RED);

        int margin = (PortraitRasterizer.SIZE - PortraitRasterizer.CONTENT) / 2;
        assertEquals(RED, image.get(32, 32));
        assertEquals(PortraitRasterizer.OUTLINE_COLOR, image.get(margin - 1, 32));
        assertEquals(0, image.get(margin - 2, 32) >>> 24, "outline is exactly one pixel thick");
        assertTrue(image.opaqueRatio() > 0.45);
    }

    @Test
    void nearerQuadWinsDepthTest() {
        List<CapturedQuad> quads = List.of(
                flatQuad(-1, -1, 1, 1, 0, WHITE),
                flatQuad(-1, -1, 1, 1, 1, WHITE));
        RgbaImage image = PortraitRasterizer.rasterize(quads, Bounds.of(quads),
                (texture, u, v) -> GREEN);
        assertEquals(GREEN, image.get(32, 32));
    }

    @Test
    void samplesTextureByUv() {
        List<CapturedQuad> quads = List.of(flatQuad(-1, -1, 1, 1, 0, WHITE));
        RgbaImage image = PortraitRasterizer.rasterize(quads, Bounds.of(quads),
                (texture, u, v) -> u < 0.5F ? RED : BLUE);
        assertEquals(RED, image.get(15, 32));
        assertEquals(BLUE, image.get(48, 32));
    }

    @Test
    void appliesVertexTint() {
        List<CapturedQuad> quads = List.of(flatQuad(-1, -1, 1, 1, 0, GREEN));
        RgbaImage image = PortraitRasterizer.rasterize(quads, Bounds.of(quads),
                (texture, u, v) -> WHITE);
        assertEquals(GREEN, image.get(32, 32));
    }

    @Test
    void discardsTransparentTexels() {
        List<CapturedQuad> quads = List.of(flatQuad(-1, -1, 1, 1, 0, WHITE));
        RgbaImage image = PortraitRasterizer.rasterize(quads, Bounds.of(quads),
                (texture, u, v) -> 0x00000000);
        assertEquals(0.0, image.opaqueRatio());
    }

    @Test
    void emptyInputGivesEmptyImage() {
        RgbaImage image = PortraitRasterizer.rasterize(List.of(), new Bounds(0, 0, 0, 1, 1, 1),
                (texture, u, v) -> RED);
        assertEquals(PortraitRasterizer.SIZE, image.width());
        assertEquals(0.0, image.opaqueRatio());
    }

    @Test
    void writesGoldenPng() throws IOException {
        List<CapturedQuad> quads = new ArrayList<>();
        addBox(quads, -0.25F, 1.45F, -0.25F, 0.25F, 1.95F, 0.25F, WHITE);
        addBox(quads, -0.3F, 0.75F, -0.15F, 0.3F, 1.45F, 0.15F, GREEN);
        addBox(quads, -0.25F, 0.0F, -0.15F, -0.05F, 0.75F, 0.15F, BLUE);
        addBox(quads, 0.05F, 0.0F, -0.15F, 0.25F, 0.75F, 0.15F, BLUE);
        Bounds bounds = Bounds.of(quads);
        Region region = HeadRegionSelector.select(quads, bounds, 1.62F, 1.95F);
        RgbaImage image = PortraitRasterizer.rasterize(quads, region.bounds(),
                (texture, u, v) -> {
                    int checker = (((int) (u * 8)) + ((int) (v * 8))) & 1;
                    return checker == 0 ? 0xFFE0C0A0 : 0xFFC09060;
                });

        assertTrue(image.opaqueRatio() > 0.05);
        assertEquals(RegionMode.HEAD, region.mode());

        Path output = Path.of("build", "test-reports", "portrait_golden.png");
        Files.createDirectories(output.getParent());
        BufferedImage buffered = new BufferedImage(image.width(), image.height(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < image.height(); y++) {
            for (int x = 0; x < image.width(); x++) {
                buffered.setRGB(x, y, image.get(x, y));
            }
        }
        ImageIO.write(buffered, "png", output.toFile());
        assertTrue(Files.size(output) > 0);
    }
}
