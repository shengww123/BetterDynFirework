package com.betterdynfirework.paper.protocol;

import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Wire-compatible port of the Fabric payload {@code ComboExpandingClusteredPayload}.
 * Body size: 117 bytes (big-endian primitives only).
 * Generated from the original CODEC.encode() field order - do not reorder.
 */
public record ComboExpandingClusteredPayload(
        double x,
        double y,
        double z,
        int clusteredStartR,
        int clusteredStartG,
        int clusteredStartB,
        int clusteredEndR,
        int clusteredEndG,
        int clusteredEndB,
        double clusteredSpeed,
        int directionCount,
        int trackCount,
        double spreadAngle,
        double duration,
        double particleLifetime,
        int sphereStartR,
        int sphereStartG,
        int sphereStartB,
        int sphereEndR,
        int sphereEndG,
        int sphereEndB,
        int sphereParticleCount,
        boolean enableTailFlicker
) implements DfPayload {

    public static final String CHANNEL = "better_dynfirework:combo_expanding_clustered";

    @Override
    public String channel() {
        return CHANNEL;
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeDouble(x);
        out.writeDouble(y);
        out.writeDouble(z);
        out.writeInt(clusteredStartR);
        out.writeInt(clusteredStartG);
        out.writeInt(clusteredStartB);
        out.writeInt(clusteredEndR);
        out.writeInt(clusteredEndG);
        out.writeInt(clusteredEndB);
        out.writeDouble(clusteredSpeed);
        out.writeInt(directionCount);
        out.writeInt(trackCount);
        out.writeDouble(spreadAngle);
        out.writeDouble(duration);
        out.writeDouble(particleLifetime);
        out.writeInt(sphereStartR);
        out.writeInt(sphereStartG);
        out.writeInt(sphereStartB);
        out.writeInt(sphereEndR);
        out.writeInt(sphereEndG);
        out.writeInt(sphereEndB);
        out.writeInt(sphereParticleCount);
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
