package com.betterdynfirework.paper.protocol;

import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Wire-compatible port of the Fabric payload {@code DirectionalFireworkPayload}.
 * Body size: 101 bytes (big-endian primitives only).
 * Generated from the original CODEC.encode() field order - do not reorder.
 */
public record DirectionalFireworkPayload(
        double x,
        double y,
        double z,
        int startR,
        int startG,
        int startB,
        int endR,
        int endG,
        int endB,
        double speed,
        double directionHorizontalAngle,
        double directionVerticalAngle,
        double spreadAngle,
        int trackCount,
        double duration,
        double lifetime,
        boolean enableTailFlicker
) implements DfPayload {

    public static final String CHANNEL = "better_dynfirework:directional_firework";

    @Override
    public String channel() {
        return CHANNEL;
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeDouble(x);
        out.writeDouble(y);
        out.writeDouble(z);
        out.writeInt(startR);
        out.writeInt(startG);
        out.writeInt(startB);
        out.writeInt(endR);
        out.writeInt(endG);
        out.writeInt(endB);
        out.writeDouble(speed);
        out.writeDouble(directionHorizontalAngle);
        out.writeDouble(directionVerticalAngle);
        out.writeDouble(spreadAngle);
        out.writeInt(trackCount);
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
