package com.allinonepvpoptimizer;

import net.minecraft.client.render.VertexConsumer;

/** Scales only the glint-pass vertex color; the item's regular pass is left untouched. */
public final class GlintScalingVertexConsumer implements VertexConsumer {
    private final VertexConsumer delegate;
    private final float multiplier;

    public GlintScalingVertexConsumer(VertexConsumer delegate, float multiplier) {
        this.delegate = delegate;
        this.multiplier = multiplier;
    }

    private int scale(int channel) {
        return Math.max(0, Math.min(255, Math.round(channel * multiplier)));
    }

    @Override
    public VertexConsumer vertex(float x, float y, float z) {
        delegate.vertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer color(int red, int green, int blue, int alpha) {
        delegate.color(scale(red), scale(green), scale(blue), scale(alpha));
        return this;
    }

    @Override
    public VertexConsumer color(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        int red = (argb >>> 16) & 0xFF;
        int green = (argb >>> 8) & 0xFF;
        int blue = argb & 0xFF;
        delegate.color((scale(alpha) << 24) | (scale(red) << 16) | (scale(green) << 8) | scale(blue));
        return this;
    }

    @Override
    public VertexConsumer texture(float u, float v) {
        delegate.texture(u, v);
        return this;
    }

    @Override
    public VertexConsumer overlay(int u, int v) {
        delegate.overlay(u, v);
        return this;
    }

    @Override
    public VertexConsumer light(int u, int v) {
        delegate.light(u, v);
        return this;
    }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        delegate.normal(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer lineWidth(float width) {
        delegate.lineWidth(width);
        return this;
    }
}
