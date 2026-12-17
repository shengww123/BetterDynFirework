package com.betterdynfirework.paper.protocol;

import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Wire-compatible port of the Fabric payload {@code RotatingRingWithDispersionPayload}.
 * Body size: 96 bytes (big-endian primitives only).
 * Generated from the original CODEC.encode() field order - do not reorder.
 */
public record RotatingRingWithDispersionPayload(
        double centerX,
        double centerY,
        double centerZ,
        double ringRadius,
        double tubeRadius,
        double rotationSpeed,
        int particleDensity,
        double radialVelocity,
        double lifetime,
        int durationTicks,
        int startR,
        int startG,
        int startB,
        int endR,
        int endG,
        int endB
) implements DfPayload {

    public static final String CHANNEL = "better_dynfirework:rotating_ring";

    @Override
    public String channel() {
        return CHANNEL;
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeDouble(centerX);
        out.writeDouble(centerY);
        out.writeDouble(centerZ);
        out.writeDouble(ringRadius);
        out.writeDouble(tubeRadius);
        out.writeDouble(rotationSpeed);
        out.writeInt(particleDensity);
        out.writeDouble(radialVelocity);
        out.writeDouble(lifetime);
        out.writeInt(durationTicks);
        out.writeInt(startR);
        out.writeInt(startG);
        out.writeInt(startB);
        out.writeInt(endR);
        out.writeInt(endG);
        out.writeInt(endB);
    }

    @Override
    public double distanceSquaredTo(double px, double py, double pz) {
        double dx = px - centerX;
        double dy = py - centerY;
        double dz = pz - centerZ;
        return dx * dx + dy * dy + dz * dz;
    }
}
