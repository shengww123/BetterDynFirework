package com.betterdynfirework.paper.protocol;

import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Wire-compatible port of the Fabric payload {@code BeamFireworkPayload}.
 * Body size: 104 bytes (big-endian primitives only).
 * Generated from the original CODEC.encode() field order - do not reorder.
 */
public record BeamFireworkPayload(
        double x,
        double y,
        double z,
        int startR,
        int startG,
        int startB,
        int endR,
        int endG,
        int endB,
        double minSpeed,
        double maxSpeed,
        double horizontalAngle,
        double verticalAngle,
        double spreadAngle,
        int beamCount,
        int particlesPerBeam,
        double lifetime
) implements DfPayload {

    public static final String CHANNEL = "better_dynfirework:beam_firework";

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
        out.writeDouble(minSpeed);
        out.writeDouble(maxSpeed);
        out.writeDouble(horizontalAngle);
        out.writeDouble(verticalAngle);
        out.writeDouble(spreadAngle);
        out.writeInt(beamCount);
        out.writeInt(particlesPerBeam);
        out.writeDouble(lifetime);
    }

    @Override
    public double distanceSquaredTo(double px, double py, double pz) {
        double dx = px - x;
        double dy = py - y;
        double dz = pz - z;
        return dx * dx + dy * dy + dz * dz;
    }
}
