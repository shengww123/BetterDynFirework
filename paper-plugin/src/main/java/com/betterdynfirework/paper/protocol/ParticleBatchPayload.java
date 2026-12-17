package com.betterdynfirework.paper.protocol;

import java.io.DataOutputStream;
import java.io.IOException;
import java.util.List;

/**
 * Wire-compatible port of the Fabric {@code ParticleBatchPayload}.
 * <p>
 * Body layout: {@code int count} (4 bytes, big-endian) followed by {@code count} particles of
 * 124 bytes each. Total body size = {@code 4 + 124 * N}.
 * <p>
 * Particle type ids: {@code 0 = NORMAL}, {@code 1 = CONSTANT_SIZE}.
 */
public record ParticleBatchPayload(List<ParticleData> particles) implements DfPayload {

    public static final String CHANNEL = "better_dynfirework:particle_batch";

    /** Fixed per-particle physics defaults injected by the original server command. */
    public static final double DEFAULT_MASS = 0.02;
    public static final double DEFAULT_AIR_RESISTANCE = 3.0;
    public static final double DEFAULT_GRAVITY = 9.8;
    public static final int TYPE_NORMAL = 0;
    public static final int TYPE_CONSTANT_SIZE = 1;
    public static final double DEFAULT_SIZE = 0.3;

    /** Size in bytes of one encoded particle record. */
    public static final int PARTICLE_BYTES = 124;

    public record ParticleData(
            double x, double y, double z,
            int startR, int startG, int startB,
            int endR, int endG, int endB,
            double vx, double vy, double vz,
            int lifetime,
            int tickDelay,
            double mass,
            double airResistance,
            double gravity,
            int particleType,
            double size,
            double trajectoryTime
    ) {
    }

    /** Convenience constructor using the defaults the original /dfpbatch command applied. */
    public static ParticleData defaultParticle(
            double x, double y, double z,
            int startR, int startG, int startB,
            int endR, int endG, int endB,
            double vx, double vy, double vz,
            int lifetime, int tickDelay) {
        return new ParticleData(
                x, y, z,
                startR, startG, startB,
                endR, endG, endB,
                vx, vy, vz,
                lifetime, tickDelay,
                DEFAULT_MASS, DEFAULT_AIR_RESISTANCE, DEFAULT_GRAVITY,
                TYPE_NORMAL, DEFAULT_SIZE, 0.0);
    }

    @Override
    public String channel() {
        return CHANNEL;
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeInt(particles.size());
        for (ParticleData p : particles) {
            out.writeDouble(p.x());
            out.writeDouble(p.y());
            out.writeDouble(p.z());
            out.writeInt(p.startR());
            out.writeInt(p.startG());
            out.writeInt(p.startB());
            out.writeInt(p.endR());
            out.writeInt(p.endG());
            out.writeInt(p.endB());
            out.writeDouble(p.vx());
            out.writeDouble(p.vy());
            out.writeDouble(p.vz());
            out.writeInt(p.lifetime());
            out.writeInt(p.tickDelay());
            out.writeDouble(p.mass());
            out.writeDouble(p.airResistance());
            out.writeDouble(p.gravity());
            out.writeInt(p.particleType());
            out.writeDouble(p.size());
            out.writeDouble(p.trajectoryTime());
        }
    }

    @Override
    public double distanceSquaredTo(double px, double py, double pz) {
        double best = -1.0;
        for (ParticleData p : particles) {
            double dx = px - p.x();
            double dy = py - p.y();
            double dz = pz - p.z();
            double d = dx * dx + dy * dy + dz * dz;
            if (best < 0 || d < best) {
                best = d;
            }
        }
        return best;
    }
}
