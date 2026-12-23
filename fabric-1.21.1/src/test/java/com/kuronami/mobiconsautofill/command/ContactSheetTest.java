package com.kuronami.mobiconsautofill.command;

import com.kuronami.mobiconsautofill.generate.RgbaImage;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactSheetTest {
    @Test
    void laysOutFullSizeAndPreviewSideBySide() {
        RgbaImage icon = new RgbaImage(4, 4);
        icon.set(1, 1, 0xFFFF0000);
        RgbaImage sheet = ContactSheet.build(List.of(icon), 8, 4, 1, 2);
        assertEquals(2 + 8 + 2 + 4 + 2, sheet.width());
        assertEquals(2 + 8 + 2, sheet.height());
        assertTrue(sheet.opaqueRatio() > 0.0);
    }

    @Test
    void emptyListGivesPlaceholder() {
        RgbaImage sheet = ContactSheet.build(List.of(), 8, 4, 1, 2);
        assertEquals(1, sheet.width());
        assertEquals(1, sheet.height());
    }
}
