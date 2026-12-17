package com.betterdynfirework.paper.protocol;

import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Wire-compatible port of the Fabric payload {@code DoubleHelixSpiralPayload}.
 * Body size: 128 bytes (big-endian primitives only).
 * Generated from the original CODEC.encode() field order - do not reorder.
 */
public record DoubleHelixSpiralPayload(
        double centerX,
        double centerZ,
        double baseY,
        double helixRadius,
        double riseSpeed,
        double rotationSpeed,
        int particleDensity,
        double minVy,
        double maxVy,
        double lifetime,
        int durationTicks,
        int startR1,
        int startG1,
        int startB1,
        int endR1,
        int endG1,
        int endB1,
        int startR2,
        int startG2,
        int startB2,
        int endR2,
        int endG2,
        int endB2
) implements DfPayload {

    public static final String CHANNEL = "better_dynfirework:double_helix";

    @Override
    public String channel() {
        return CHANNEL;
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeDouble(centerX);
        out.writeDouble(centerZ);
        out.writeDouble(baseY);
        out.writeDouble(helixRadius);
        out.writeDouble(riseSpeed);
        out.writeDouble(rotationSpeed);
        out.writeInt(particleDensity);
        out.writeDouble(minVy);
        out.writeDouble(maxVy);
        out.writeDouble(lifetime);
        out.writeInt(durationTicks);
        out.writeInt(startR1);
        out.writeInt(startG1);
        out.writeInt(startB1);
        out.writeInt(endR1);
        out.writeInt(endG1);
        out.writeInt(endB1);
        out.writeInt(startR2);
        out.writeInt(startG2);
        out.writeInt(startB2);
        out.writeInt(endR2);
        out.writeInt(endG2);
        out.writeInt(endB2);
    }

    @Override
    public double distanceSquaredTo(double px, double py, double pz) {
        double dx = px - centerX;
        double dy = py - baseY;
        double dz = pz - centerZ;
        return dx * dx + dy * dy + dz * dz;
    }
}
