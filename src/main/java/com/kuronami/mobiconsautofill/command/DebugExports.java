package com.kuronami.mobiconsautofill.command;

import com.kuronami.mobiconsautofill.generate.RgbaImage;
import com.mojang.blaze3d.platform.NativeImage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Writes debug images as PNG; only used by the /mobiconfill command. */
public final class DebugExports {
    private DebugExports() {
    }

    public static void writePng(RgbaImage image, Path path) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        NativeImage nativeImage = new NativeImage(image.width(), image.height(), false);
        try {
            for (int y = 0; y < image.height(); y++) {
                for (int x = 0; x < image.width(); x++) {
                    nativeImage.setPixelRGBA(x, y, toAbgr(image.get(x, y)));
                }
            }
            nativeImage.writeToFile(path);
        } finally {
            nativeImage.close();
        }
    }

    private static int toAbgr(int argb) {
        return (argb & 0xFF00FF00) | ((argb & 0xFF) << 16) | ((argb >>> 16) & 0xFF);
    }
}
