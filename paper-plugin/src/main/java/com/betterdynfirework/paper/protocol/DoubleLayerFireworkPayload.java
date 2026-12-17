package com.betterdynfirework.paper.protocol;

import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Wire-compatible port of the Fabric payload {@code DoubleLayerFireworkPayload}.
 * Body size: 113 bytes (big-endian primitives only).
 * Generated from the original CODEC.encode() field order - do not reorder.
 */
public record DoubleLayerFireworkPayload(
        double x,
        double y,
        double z,
        int innerStartR,
        int innerStartG,
        int innerStartB,
        int innerEndR,
        int innerEndG,
        int innerEndB,
        int outerStartR,
        int outerStartG,
        int outerStartB,
        int outerEndR,
        int outerEndG,
        int outerEndB,
        double innerSpeed,
        double outerSpeed,
        int innerParticleCount,
        int outerParticleCount,
        double duration,
        double lifetime,
        boolean enableTailFlicker
) implements DfPayload {

    public static final String CHANNEL = "better_dynfirework:double_layer";

    @Override
    public String channel() {
        return CHANNEL;
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeDouble(x);
        out.writeDouble(y);
        out.writeDouble(z);
        out.writeInt(innerStartR);
        out.writeInt(innerStartG);
        out.writeInt(innerStartB);
        out.writeInt(innerEndR);
        out.writeInt(innerEndG);
        out.writeInt(innerEndB);
        out.writeInt(outerStartR);
        out.writeInt(outerStartG);
        out.writeInt(outerStartB);
        out.writeInt(outerEndR);
        out.writeInt(outerEndG);
        out.writeInt(outerEndB);
        out.writeDouble(innerSpeed);
        out.writeDouble(outerSpeed);
        out.writeInt(innerParticleCount);
        out.writeInt(outerParticleCount);
        out.writeDouble(duration);
        out.writeDouble(lifetime);
        out.writeBoolean(enableTailFlicker);
    }

    @Override
    public double distanceSquaredTo(double px, double py, double pz) {
        double dx = px - x;
        double dy = py - y;
        double dz = pz - z;
        return dx * dx + dy * dy + dz * dz;
    }
}
