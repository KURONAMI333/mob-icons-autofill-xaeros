package com.kuronami.mobiconsautofill.generate;

/** Nearest-neighbour texture lookup for the software rasterizer. */
@FunctionalInterface
public interface TextureSampler {
    /** Returns the ARGB texel at the wrapped UV, or a neutral colour when the texture is missing. */
    int sample(String texture, float u, float v);
}
