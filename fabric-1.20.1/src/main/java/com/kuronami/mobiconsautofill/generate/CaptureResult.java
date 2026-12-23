package com.kuronami.mobiconsautofill.generate;

import com.kuronami.mobiconsautofill.capture.CapturedQuad;

import java.util.List;

/** One entity's captured mesh plus the measurements the head selector needs. */
public record CaptureResult(List<CapturedQuad> quads, Bounds bounds, float eyeY, float height) {
    public int vertexCount() {
        return quads.size() * 4;
    }
}
