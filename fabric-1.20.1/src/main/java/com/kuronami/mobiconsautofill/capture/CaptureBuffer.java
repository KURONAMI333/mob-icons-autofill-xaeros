package com.kuronami.mobiconsautofill.capture;

import java.util.ArrayList;
import java.util.List;

/** Collects finished quads during one capture pass. */
public final class CaptureBuffer {
    private final List<CapturedQuad> quads = new ArrayList<>();

    public void add(float[][] positions, float[][] uvs, int[] colors, String texture) {
        float[][] positionCopy = new float[4][3];
        float[][] uvCopy = new float[4][2];
        for (int i = 0; i < 4; i++) {
            System.arraycopy(positions[i], 0, positionCopy[i], 0, 3);
            System.arraycopy(uvs[i], 0, uvCopy[i], 0, 2);
        }
        quads.add(new CapturedQuad(positionCopy, uvCopy, colors.clone(), texture));
    }

    public List<CapturedQuad> quads() {
        return quads;
    }
}
