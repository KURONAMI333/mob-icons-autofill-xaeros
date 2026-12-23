package com.kuronami.mobiconsautofill.generate;

/** Plain ARGB image buffer; no Minecraft classes so it runs in plain JUnit. */
public final class RgbaImage {
    private final int width;
    private final int height;
    private final int[] pixels;

    public RgbaImage(int width, int height) {
        this(width, height, new int[width * height]);
    }

    public RgbaImage(int width, int height, int[] pixels) {
        if (pixels.length != width * height) {
            throw new IllegalArgumentException("pixel buffer does not match " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        this.pixels = pixels;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public int[] pixels() {
        return pixels;
    }

    public int get(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return 0;
        }
        return pixels[y * width + x];
    }

    public void set(int x, int y, int argb) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return;
        }
        pixels[y * width + x] = argb;
    }

    /** Fraction of pixels whose alpha is above 10%. */
    public double opaqueRatio() {
        int opaque = 0;
        for (int pixel : pixels) {
            if ((pixel >>> 24) > 25) {
                opaque++;
            }
        }
        return pixels.length == 0 ? 0.0 : opaque / (double) pixels.length;
    }

    public RgbaImage scaledNearest(int newWidth, int newHeight) {
        RgbaImage scaled = new RgbaImage(newWidth, newHeight);
        for (int y = 0; y < newHeight; y++) {
            int sourceY = Math.min(height - 1, y * height / Math.max(newHeight, 1));
            for (int x = 0; x < newWidth; x++) {
                int sourceX = Math.min(width - 1, x * width / Math.max(newWidth, 1));
                scaled.set(x, y, get(sourceX, sourceY));
            }
        }
        return scaled;
    }
}
