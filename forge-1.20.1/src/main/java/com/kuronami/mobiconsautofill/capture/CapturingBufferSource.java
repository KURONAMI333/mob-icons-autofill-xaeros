package com.kuronami.mobiconsautofill.capture;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A MultiBufferSource that never draws: it captures vertices per RenderType.
 * Batch calls stay no-ops, so a renderer that flushes mid-model cannot break
 * the entity render that is being traced.
 *
 * 1.20.1 has no shared ByteBufferBuilder; BufferSource is backed by a single
 * BufferBuilder that is never used because getBuffer is fully overridden.
 */
public final class CapturingBufferSource extends MultiBufferSource.BufferSource {
    private final CaptureBuffer capture = new CaptureBuffer();
    private final Map<RenderType, CapturingVertexConsumer> consumers = new HashMap<>();
    private final TextureResolver textureResolver = new TextureResolver();
    private final VertexConsumer noop = new NoopVertexConsumer();

    // 1.20.1 BufferBuilder allocates native memory in its constructor and has
    // no way to release it. This buffer is never used (getBuffer is fully
    // overridden), so one instance is shared for the whole process instead of
    // leaking about 9 KB per capture.
    private static final BufferBuilder SHARED_FALLBACK = new BufferBuilder(256);

    public CapturingBufferSource() {
        super(SHARED_FALLBACK, new LinkedHashMap<>());
    }

    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        String texture = textureResolver.resolve(renderType);
        if (texture == null) {
            return noop;
        }
        return consumers.computeIfAbsent(renderType, key -> new CapturingVertexConsumer(capture, texture));
    }

    @Override
    public void endBatch() {
    }

    @Override
    public void endBatch(RenderType renderType) {
    }

    @Override
    public void endLastBatch() {
    }

    public List<CapturedQuad> quads() {
        return capture.quads();
    }

    /** Stores the last pending vertex. Call once after rendering. */
    public void finish() {
        for (CapturingVertexConsumer consumer : consumers.values()) {
            consumer.flushPending();
        }
    }

    private static final class NoopVertexConsumer implements VertexConsumer {
        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
        }

        @Override
        public void unsetDefaultColor() {
        }
    }
}
