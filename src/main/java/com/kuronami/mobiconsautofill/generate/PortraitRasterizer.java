package com.kuronami.mobiconsautofill.generate;

import com.kuronami.mobiconsautofill.capture.CapturedQuad;

import java.util.Arrays;
import java.util.List;

/**
 * CPU-only portrait rasterizer: orthographic front projection, Z-buffer, nearest
 * texture sampling, per-vertex tint and a 1px outline. It touches no Minecraft
 * render state, so it is fully unit-testable.
 */
public final class PortraitRasterizer {
    public static final int SIZE = 64;
    public static final int CONTENT = 54;
    public static final int OUTLINE_COLOR = 0xE6141414;
    private static final float EPSILON = 1.0E-7F;
    private static final float MIN_ALPHA = 0.1F;
    private static final int ALPHA_CUTOFF = (int) (MIN_ALPHA * 255.0F);

    private PortraitRasterizer() {
    }

    public static RgbaImage rasterize(List<CapturedQuad> quads, Bounds region, TextureSampler sampler) {
        float extent = Math.max(region.width(), region.height());
        if (quads.isEmpty() || extent <= EPSILON) {
            return new RgbaImage(SIZE, SIZE);
        }
        float scale = CONTENT / extent;
        float centerX = (region.minX() + region.maxX()) * 0.5F;
        float centerY = (region.minY() + region.maxY()) * 0.5F;
        float centerZ = (region.minZ() + region.maxZ()) * 0.5F;

        int[] color = new int[SIZE * SIZE];
        float[] depth = new float[SIZE * SIZE];
        Arrays.fill(depth, -Float.MAX_VALUE);

        float[] px = new float[4];
        float[] py = new float[4];
        float[] pz = new float[4];
        float[] pu = new float[4];
        float[] pv = new float[4];
        int[] pc = new int[4];

        for (CapturedQuad quad : quads) {
            if (quad.texture() == null) {
                continue;
            }
            for (int i = 0; i < 4; i++) {
                px[i] = SIZE * 0.5F + (quad.x(i) - centerX) * scale;
                py[i] = SIZE * 0.5F - (quad.y(i) - centerY) * scale;
                pz[i] = quad.z(i) - centerZ;
                pu[i] = quad.u(i);
                pv[i] = quad.v(i);
                pc[i] = quad.color(i);
            }
            triangle(color, depth, sampler, quad.texture(), 0, 1, 2, px, py, pz, pu, pv, pc);
            triangle(color, depth, sampler, quad.texture(), 0, 2, 3, px, py, pz, pu, pv, pc);
        }
        return new RgbaImage(SIZE, SIZE, outline(color));
    }

    private static void triangle(int[] color, float[] depth, TextureSampler sampler, String texture,
            int ia, int ib, int ic,
            float[] px, float[] py, float[] pz, float[] pu, float[] pv, int[] pc) {
        float ax = px[ia];
        float ay = py[ia];
        float bx = px[ib];
        float by = py[ib];
        float cx = px[ic];
        float cy = py[ic];
        float area = edge(ax, ay, bx, by, cx, cy);
        if (Math.abs(area) < EPSILON) {
            return;
        }
        int minX = Math.max(0, (int) Math.floor(Math.min(ax, Math.min(bx, cx))));
        int maxX = Math.min(SIZE - 1, (int) Math.ceil(Math.max(ax, Math.max(bx, cx))));
        int minY = Math.max(0, (int) Math.floor(Math.min(ay, Math.min(by, cy))));
        int maxY = Math.min(SIZE - 1, (int) Math.ceil(Math.max(ay, Math.max(by, cy))));

        float az = pz[ia];
        float bz = pz[ib];
        float cz = pz[ic];
        int ca = pc[ia];
        int cb = pc[ib];
        int cc = pc[ic];

        for (int y = minY; y <= maxY; y++) {
            float sy = y + 0.5F;
            for (int x = minX; x <= maxX; x++) {
                float sx = x + 0.5F;
                float wa = edge(bx, by, cx, cy, sx, sy) / area;
                float wb = edge(cx, cy, ax, ay, sx, sy) / area;
                float wc = 1.0F - wa - wb;
                if (wa < -1.0E-4F || wb < -1.0E-4F || wc < -1.0E-4F) {
                    continue;
                }
                int index = y * SIZE + x;
                float z = wa * az + wb * bz + wc * cz;
                if (z <= depth[index]) {
                    continue;
                }
                float u = wa * pu[ia] + wb * pu[ib] + wc * pu[ic];
                float v = wa * pv[ia] + wb * pv[ib] + wc * pv[ic];
                int texel = sampler.sample(texture, wrap(u), wrap(v));
                int texelAlpha = texel >>> 24;
                if (texelAlpha < ALPHA_CUTOFF) {
                    continue;
                }
                float vertexAlpha = channel(ca, 24) * wa + channel(cb, 24) * wb + channel(cc, 24) * wc;
                float alpha = (texelAlpha / 255.0F) * vertexAlpha;
                if (alpha < MIN_ALPHA) {
                    continue;
                }
                float red = channel(texel, 16) * (channel(ca, 16) * wa + channel(cb, 16) * wb + channel(cc, 16) * wc);
                float green = channel(texel, 8) * (channel(ca, 8) * wa + channel(cb, 8) * wb + channel(cc, 8) * wc);
                float blue = channel(texel, 0) * (channel(ca, 0) * wa + channel(cb, 0) * wb + channel(cc, 0) * wc);
                int argb = (Math.round(alpha * 255.0F) << 24)
                        | (Math.round(red * 255.0F) << 16)
                        | (Math.round(green * 255.0F) << 8)
                        | Math.round(blue * 255.0F);
                if (alpha >= 0.5F) {
                    color[index] = argb;
                    depth[index] = z;
                } else {
                    color[index] = blend(argb, color[index]);
                }
            }
        }
    }

    private static float edge(float ax, float ay, float bx, float by, float cx, float cy) {
        return (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);
    }

    private static float channel(int argb, int shift) {
        return ((argb >>> shift) & 0xFF) / 255.0F;
    }

    private static float wrap(float value) {
        float wrapped = value - (float) Math.floor(value);
        return wrapped >= 1.0F ? 0.9999F : wrapped;
    }

    private static int blend(int src, int dst) {
        int srcAlpha = src >>> 24;
        if (srcAlpha == 255) {
            return src;
        }
        if (srcAlpha == 0) {
            return dst;
        }
        int dstAlpha = dst >>> 24;
        float as = srcAlpha / 255.0F;
        float ad = dstAlpha / 255.0F;
        float ao = as + ad * (1.0F - as);
        if (ao <= 0.0F) {
            return 0;
        }
        int r = Math.round(((src >> 16 & 0xFF) * as + (dst >> 16 & 0xFF) * ad * (1.0F - as)) / ao);
        int g = Math.round(((src >> 8 & 0xFF) * as + (dst >> 8 & 0xFF) * ad * (1.0F - as)) / ao);
        int b = Math.round(((src & 0xFF) * as + (dst & 0xFF) * ad * (1.0F - as)) / ao);
        return (Math.round(ao * 255.0F) << 24) | (r << 16) | (g << 8) | b;
    }

    private static int[] outline(int[] color) {
        int[] out = color.clone();
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int index = y * SIZE + x;
                if ((color[index] >>> 24) > 25) {
                    continue;
                }
                if (hasOpaqueNeighbour(color, x, y)) {
                    out[index] = OUTLINE_COLOR;
                }
            }
        }
        return out;
    }

    private static boolean hasOpaqueNeighbour(int[] color, int x, int y) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }
                int nx = x + dx;
                int ny = y + dy;
                if (nx < 0 || ny < 0 || nx >= SIZE || ny >= SIZE) {
                    continue;
                }
                if ((color[ny * SIZE + nx] >>> 24) > 25) {
                    return true;
                }
            }
        }
        return false;
    }
}
