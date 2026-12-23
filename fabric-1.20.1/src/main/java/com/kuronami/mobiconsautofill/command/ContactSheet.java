package com.kuronami.mobiconsautofill.command;

import com.kuronami.mobiconsautofill.generate.RgbaImage;

import java.util.List;

/** Lays icons out as (full size | minimap size) pairs; no Minecraft classes. */
public final class ContactSheet {
    private ContactSheet() {
    }

    public static RgbaImage build(List<RgbaImage> icons, int iconSize, int previewSize, int columns, int padding) {
        if (icons.isEmpty()) {
            return new RgbaImage(1, 1);
        }
        int cellWidth = iconSize + padding + previewSize;
        int cellHeight = Math.max(iconSize, previewSize);
        int rows = (icons.size() + columns - 1) / columns;
        int width = columns * (cellWidth + padding) + padding;
        int height = rows * (cellHeight + padding) + padding;
        RgbaImage sheet = new RgbaImage(width, height);
        for (int i = 0; i < icons.size(); i++) {
            int column = i % columns;
            int row = i / columns;
            int x = padding + column * (cellWidth + padding);
            int y = padding + row * (cellHeight + padding);
            blit(sheet, icons.get(i).scaledNearest(iconSize, iconSize), x, y);
            blit(sheet, icons.get(i).scaledNearest(previewSize, previewSize),
                    x + iconSize + padding, y + (cellHeight - previewSize) / 2);
        }
        return sheet;
    }

    public static void blit(RgbaImage destination, RgbaImage source, int dx, int dy) {
        for (int y = 0; y < source.height(); y++) {
            for (int x = 0; x < source.width(); x++) {
                int pixel = source.get(x, y);
                if ((pixel >>> 24) == 0) {
                    continue;
                }
                destination.set(dx + x, dy + y, pixel);
            }
        }
    }
}
