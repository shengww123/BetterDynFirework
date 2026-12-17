package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.BetterDynFireworkClient;

import java.util.Random;

/**
 * Nebula Firework Generator
 * Creates volumetric cloud-like firework effect
 * 
 * Algorithm:
 * - All particles spawn from center point (x, y, z)
 * - Each particle gets random direction
 * - Speed is randomly distributed with density falloff (lower speeds more common)
 * - Physics engine naturally creates volumetric expansion
 * - Result: center-dense, edge-sparse cloud effect
 */
public class NebulaFirework {
    // Physical parameters (tuned for nebula effect)
    private static final double PARTICLE_MASS = 1.0;          // kg (increased for slower decay)
    private static final double PARTICLE_AIR_RESISTANCE = 3.0; // kg/s
    private static final double PARTICLE_GRAVITY = 9.8;       // m/s²
    
    /**
     * Generate nebula firework effect
     * 
     * @param client Minecraft client instance
     * @param x X coordinate of center point
     * @param y Y coordinate of center point
     * @param z Z coordinate of center point
     * @param startR Start color red (0-255)
     * @param startG Start color green (0-255)
     * @param startB Start color blue (0-255)
     * @param endR End color red (0-255)
     * @param endG End color green (0-255)
     * @param endB End color blue (0-255)
     * @param particleCount Number of particles
     * @param expansionSpeed Maximum expansion speed
     * @param lifetime Particle lifetime in seconds
     * @param densityFalloff Density falloff exponent (higher = more center-dense)
     */
    public static void generate(
        MinecraftClient client,
        double x, double y, double z,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        int particleCount,
        double expansionSpeed,
        double lifetime,
        double densityFalloff
    ) {
        Random random = new Random();
        var factory = BetterDynFireworkClient.getParticleFactory();
        
        if (factory == null) {
            return;
        }
        
        for (int i = 0; i < particleCount; i++) {
            // 1. Generate random direction (spherical coordinates)
            double theta = random.nextDouble() * 2.0 * Math.PI;  // Horizontal angle [0, 2π]
            double phi = Math.acos(random.nextDouble() * 2.0 - 1.0);  // Vertical angle, uniform distribution
            
            // 2. Convert to Cartesian coordinates (normalized direction vector)
            double xNorm = Math.sin(phi) * Math.cos(theta);
            double yNorm = Math.cos(phi);
            double zNorm = Math.sin(phi) * Math.sin(theta);
            
            // 3. Add 15% random noise (creates irregular surface)
            double noiseScale = 0.15;
            xNorm += (random.nextDouble() * 2.0 - 1.0) * noiseScale;
            yNorm += (random.nextDouble() * 2.0 - 1.0) * noiseScale;
            zNorm += (random.nextDouble() * 2.0 - 1.0) * noiseScale;
            
            // 4. Re-normalize direction vector
            double norm = Math.sqrt(xNorm * xNorm + yNorm * yNorm + zNorm * zNorm);
            xNorm /= norm;
            yNorm /= norm;
            zNorm /= norm;
            
            // 5. Generate speed magnitude (density falloff: lower speeds more common)
            // densityFalloff = 2.0 means particles with half speed are 4x more common
            double u = random.nextDouble();
            double speed = expansionSpeed * Math.pow(u, 1.0 / densityFalloff);
            
            // 6. Calculate velocity vector
            double vx = speed * xNorm;
            double vy = speed * yNorm;
            double vz = speed * zNorm;
            
            // 7. Create particle at center point with calculated velocity
            // Add random lifetime offset for natural disappearance
            double randomLifetimeOffset = (random.nextDouble() * 2.0 - 1.0) * 0.5;  // ±0.5秒
            double actualLifetime = lifetime + randomLifetimeOffset;
            int actualLifetimeTicks = (int)(actualLifetime * 20);  // Convert seconds to ticks
            
            var particle = factory.createParticle(
                client.world,
                x, y, z,  // All particles start from center!
                vx, vy, vz,  // Different velocities create volumetric effect
                startR, startG, startB,
                endR, endG, endB,
                actualLifetimeTicks,  // Use randomized lifetime
                PARTICLE_MASS,
                PARTICLE_AIR_RESISTANCE,
                PARTICLE_GRAVITY,
                0.3,  // Particle size (same as SingleLayer)
                0.0   // Trajectory time (explosion moment)
            );
            
            client.particleManager.addParticle(particle);
        }
    }
}
