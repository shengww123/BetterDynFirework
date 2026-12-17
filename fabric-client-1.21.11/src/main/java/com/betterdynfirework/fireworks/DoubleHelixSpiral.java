package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;

/**
 * Double Helix Spiral Firework Generator
 * Port from Python: gui/lib/special_effects.py::double_helix_spiral
 * 
 * Creates a DNA-like double helix effect with two intertwining spirals
 * Each spiral has its own color and rises upward
 */
public class DoubleHelixSpiral {
    // 爆炸粒子物理参数
    private static final double M0 = 0.02;
    private static final double K = 3.0;
    private static final double G = 9.8;
    
    /**
     * Generate double helix spiral effect
     * Python: double_helix_spiral(start_tick, duration_ticks, center_x, center_z,
     *                             base_y, helix_radius, rise_speed, rotation_speed,
     *                             particle_density, vertical_velocity_range, lifetime,
     *                             color1, color2)
     */
    public static void generate(
        MinecraftClient client,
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
        int startR1, int startG1, int startB1,
        int endR1, int endG1, int endB1,
        int startR2, int startG2, int startB2,
        int endR2, int endG2, int endB2
    ) {
        // Generate particles progressively over ticks (Python: for tick_offset in range(duration_ticks))
        for (int tickOffset = 0; tickOffset < durationTicks; tickOffset++) {
            // Current rotation angle (Python: rotation_angle = rotation_speed * tick_offset)
            double rotationAngle = rotationSpeed * tickOffset;
            
            // Current Y position - spawn plane rises over time (Python: current_y = base_y + rise_speed * tick_offset)
            double currentY = baseY + riseSpeed * tickOffset;
            
            // Generate two helices with 180 degree phase offset (Python: for helix_idx in range(2))
            for (int helixIdx = 0; helixIdx < 2; helixIdx++) {
                // Phase offset: 0 for first helix, π for second helix (Python: phase_offset = helix_idx * math.pi)
                double phaseOffset = helixIdx * Math.PI;
                
                // Select color for this helix
                int startR = (helixIdx == 0) ? startR1 : startR2;
                int startG = (helixIdx == 0) ? startG1 : startG2;
                int startB = (helixIdx == 0) ? startB1 : startB2;
                int endR = (helixIdx == 0) ? endR1 : endR2;
                int endG = (helixIdx == 0) ? endG1 : endG2;
                int endB = (helixIdx == 0) ? endB1 : endB2;
                
                // Generate particles along this helix (Python: for _ in range(particle_density))
                for (int particleIdx = 0; particleIdx < particleDensity; particleIdx++) {
                    // Position on helix (Python lines 194-196)
                    double x = centerX + helixRadius * Math.cos(rotationAngle + phaseOffset);
                    double z = centerZ + helixRadius * Math.sin(rotationAngle + phaseOffset);
                    
                    // Y position with small random variation (Python: y = current_y + random.uniform(-0.5, 0.5))
                    double yVariation = pseudoRandom(tickOffset, particleIdx, helixIdx) - 0.5;  // -0.5 to +0.5
                    double y = currentY + yVariation;
                    
                    // Random upward velocity (Python lines 199-201: vy = random.uniform(min_vy, max_vy))
                    double vx = 0.0;
                    double vy = minVy + pseudoRandom(tickOffset, particleIdx, helixIdx + 10) * (maxVy - minVy);
                    double vz = 0.0;
                    
                    // Schedule particle data
                    ParticleData particleData = new ParticleData(
                        x, y, z,
                        startR, startG, startB,
                        endR, endG, endB,
                        vx, vy, vz,  // Particles have upward velocity
                        (int)(lifetime * 20),  // Convert seconds to ticks
                        tickOffset,
                        M0,  // 粒子质量
                        K,   // 空气阻力
                        G,   // 标准重力
                        com.betterdynfirework.client.particle.ParticleType.NORMAL,  // 粒子类型
                        0.3,  // 粒子大小
                        0.0  // 【方案A】螺旋粒子trajectoryTime=0（从生成时刻开始）
                    );
                    ParticleScheduler.schedule(particleData, tickOffset);
                }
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
