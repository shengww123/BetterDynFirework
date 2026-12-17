package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;

/**
 * Rotating Ring with Dispersion Firework Generator
 * Port from Python: gui/lib/special_effects.py::rotating_ring_with_dispersion
 * 
 * Creates a rotating horizontal ring (torus) effect where particles continuously spawn
 * along a torus and disperse radially outward
 */
public class RotatingRingWithDispersion {
    // 爆炸粒子物理参数
    private static final double M0 = 0.02;
    private static final double K = 3.0;
    private static final double G = 9.8;
    
    /**
     * Generate rotating ring with dispersion effect
     * Python: rotating_ring_with_dispersion(start_tick, duration_ticks, center_x, center_y, center_z,
     *                                        ring_radius, tube_radius, rotation_speed,
     *                                        particle_density, radial_velocity, lifetime,
     *                                        start_color, end_color)
     */
    public static void generate(
        MinecraftClient client,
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
        int startR, int startG, int startB,
        int endR, int endG, int endB
    ) {
        // Generate particles progressively over ticks (Python: for tick_offset in range(duration_ticks))
        for (int tickOffset = 0; tickOffset < durationTicks; tickOffset++) {
            // Current rotation angle (Python: rotation_angle = rotation_speed * tick_offset)
            double rotationAngle = rotationSpeed * tickOffset;
            
            // Generate particles along the ring (Python: for _ in range(particle_density))
            for (int particleIdx = 0; particleIdx < particleDensity; particleIdx++) {
                // Random position on the torus (Python: theta = random.uniform(0, 2*pi), phi = random.uniform(0, 2*pi))
                double theta = pseudoRandom(tickOffset, particleIdx, 1) * 2.0 * Math.PI;  // Angle around major circle
                double phi = pseudoRandom(tickOffset, particleIdx, 2) * 2.0 * Math.PI;    // Angle around tube
                
                // Torus parametric equations (horizontal ring) - Python lines 43-49
                // Major circle rotates around Y axis
                double majorX = ringRadius * Math.cos(theta + rotationAngle);
                double majorZ = ringRadius * Math.sin(theta + rotationAngle);
                
                // Add tube thickness
                double x = centerX + majorX + tubeRadius * Math.cos(phi) * Math.cos(theta + rotationAngle);
                double y = centerY + tubeRadius * Math.sin(phi);
                double z = centerZ + majorZ + tubeRadius * Math.cos(phi) * Math.sin(theta + rotationAngle);
                
                // Radial velocity (outward horizontally only, no vertical component) - Python lines 52-55
                // Direction is perpendicular to the major circle, in the XZ plane
                double vx = radialVelocity * Math.cos(theta + rotationAngle);
                double vy = 0.0;  // No vertical velocity
                double vz = radialVelocity * Math.sin(theta + rotationAngle);
                
                // Schedule particle data
                ParticleData particleData = new ParticleData(
                    x, y, z,
                    startR, startG, startB,
                    endR, endG, endB,
                    vx, vy, vz,  // Particles have horizontal radial velocity
                    (int)(lifetime * 20),  // Convert seconds to ticks
                    tickOffset,
                    M0,  // 粒子质量
                    K,   // 空气阻力
                    G,   // 标准重力
                    com.betterdynfirework.client.particle.ParticleType.NORMAL,  // 粒子类型
                    0.3,  // 粒子大小
                    0.0  // 【方案A】旋转环粒子trajectoryTime=0（从生成时刻开始）
                );
                ParticleScheduler.schedule(particleData, tickOffset);
            }
        }
    }
    
    /**
     * Improved deterministic pseudo-random number generator
     * Uses bit-shift mixing to break linear patterns and prevent periodicity
     * Returns value between 0.0 and 1.0
     */
    private static double pseudoRandom(int i, int j, int seed) {
        long hash = ((long)i * 2654435761L + (long)j * 805459861L + (long)seed * 1597334677L);
        hash = hash ^ (hash >> 16);  // Mix high bits into low bits for better distribution
        return (double)((hash & 0xFFFFFF)) / 16777216.0;  // 24-bit range: 0.0 to 1.0
    }
}












