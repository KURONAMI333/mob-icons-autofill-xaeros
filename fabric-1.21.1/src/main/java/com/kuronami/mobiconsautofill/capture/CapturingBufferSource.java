package com.kuronami.mobiconsautofill.capture;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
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
 */
public final class CapturingBufferSource extends MultiBufferSource.BufferSource {
    private final CaptureBuffer capture = new CaptureBuffer();
    private final Map<RenderType, CapturingVertexConsumer> consumers = new HashMap<>();
    private final TextureResolver textureResolver = new TextureResolver();
    private final ByteBufferBuilder sharedBuffer;
    private final VertexConsumer noop = new NoopVertexConsumer();

    public CapturingBufferSource() {
        this(new ByteBufferBuilder(1536));
    }

    private CapturingBufferSource(ByteBufferBuilder sharedBuffer) {
        super(sharedBuffer, new LinkedHashMap<>());
        this.sharedBuffer = sharedBuffer;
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

    /** Stores the last pending vertex and releases the shared buffer. Call once after rendering. */
    public void finish() {
        for (CapturingVertexConsumer consumer : consumers.values()) {
            consumer.flushPending();
        }
        try {
            sharedBuffer.close();
        } catch (Throwable ignored) {
        }
    }

    private static final class NoopVertexConsumer implements VertexConsumer {
        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }
    }
}
