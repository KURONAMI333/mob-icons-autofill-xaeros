package com.kuronami.mobiconsautofill.xaero;

import com.kuronami.mobiconsautofill.generate.RegionMode;
import xaero.common.icon.XaeroIcon;

/** A generated portrait: the Xaero icon plus the data used by dump/test30. */
public record RenderedIcon(XaeroIcon icon, int[] pixels, int vertexCount, RegionMode mode,
        double millis, double opaqueRatio, String label) {
}
