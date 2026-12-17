package com.betterdynfirework.paper.protocol;

import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Wire-compatible port of the Fabric payload {@code SecondaryExplosionType1Payload}.
 * Body size: 105 bytes (big-endian primitives only).
 * Generated from the original CODEC.encode() field order - do not reorder.
 */
public record SecondaryExplosionType1Payload(
        double mainX,
        double mainY,
        double mainZ,
        int mainStartR,
        int mainStartG,
        int mainStartB,
        int mainEndR,
        int mainEndG,
        int mainEndB,
        double mainSpeed,
        int mainParticleCount,
        double mainDuration,
        double mainLifetime,
        boolean mainEnableTailFlicker,
        double secondaryRadius,
        int secondaryParticleCount,
        double secondaryRadialSpeed,
        double secondaryLifetime
) implements DfPayload {

    public static final String CHANNEL = "better_dynfirework:secondary_explosion_type1";

    @Override
    public String channel() {
        return CHANNEL;
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeDouble(mainX);
        out.writeDouble(mainY);
        out.writeDouble(mainZ);
        out.writeInt(mainStartR);
        out.writeInt(mainStartG);
        out.writeInt(mainStartB);
        out.writeInt(mainEndR);
        out.writeInt(mainEndG);
        out.writeInt(mainEndB);
        out.writeDouble(mainSpeed);
        out.writeInt(mainParticleCount);
        out.writeDouble(mainDuration);
        out.writeDouble(mainLifetime);
        out.writeBoolean(mainEnableTailFlicker);
        out.writeDouble(secondaryRadius);
        out.writeInt(secondaryParticleCount);
        out.writeDouble(secondaryRadialSpeed);
        out.writeDouble(secondaryLifetime);
    }

    @Override
    public double distanceSquaredTo(double px, double py, double pz) {
        double dx = px - mainX;
        double dy = py - mainY;
        double dz = pz - mainZ;
        return dx * dx + dy * dy + dz * dz;
    }
}
