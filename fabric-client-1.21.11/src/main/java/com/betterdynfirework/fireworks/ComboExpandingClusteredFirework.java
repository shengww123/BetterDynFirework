package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;

/**
 * Combo Firework: Expanding Sphere + Clustered
 * 
 * Generates a combination of expanding sphere and clustered firework effects
 * at the same position with synchronized timing and matched sphere radius.
 * 
 * Key Features:
 * - Automatic speed calculation to match sphere sizes
 * - Automatic particle count calculation based on sphere surface area
 * - Synchronized lifetime for both effects
 */
public class ComboExpandingClusteredFirework {
    
    // Speed multiplier for fine-tuning (adjustable through testing)
    // Updated: 0.45 (0.6 * 0.75 = 0.45, reduced to 75% of original)
    private static final double SPHERE_SPEED_MULTIPLIER = 0.45;
    

    
    /**
     * Generate combo firework effect
     * 
     * @param client Minecraft client instance
     * @param x X coordinate
     * @param y Y coordinate
     * @param z Z coordinate
     * @param clusteredStartR Clustered firework start color red
     * @param clusteredStartG Clustered firework start color green
     * @param clusteredStartB Clustered firework start color blue
     * @param clusteredEndR Clustered firework end color red
     * @param clusteredEndG Clustered firework end color green
     * @param clusteredEndB Clustered firework end color blue
     * @param clusteredSpeed Clustered firework speed
     * @param directionCount Number of directions on sphere (controls density)
     * @param trackCount Number of tracks per direction
     * @param spreadAngle Spread angle for each direction
     * @param duration Trajectory duration in seconds
     * @param particleLifetime Particle lifetime in seconds
     * @param sphereStartR Sphere start color red
     * @param sphereStartG Sphere start color green
     * @param sphereStartB Sphere start color blue
     * @param sphereEndR Sphere end color red
     * @param sphereEndG Sphere end color green
     * @param sphereEndB Sphere end color blue
     * @param sphereParticleCount Sphere particle count
     * @param enableTailFlicker Enable tail flicker effect for both fireworks
     */
    public static void generate(
        MinecraftClient client,
        double x, double y, double z,
        int clusteredStartR, int clusteredStartG, int clusteredStartB,
        int clusteredEndR, int clusteredEndG, int clusteredEndB,
        double clusteredSpeed,
        int directionCount,
        int trackCount,
        double spreadAngle,
        double duration,
        double particleLifetime,
        int sphereStartR, int sphereStartG, int sphereStartB,
        int sphereEndR, int sphereEndG, int sphereEndB,
        int sphereParticleCount,
        boolean enableTailFlicker
    ) {
        // Calculate sphere speed based on duration
        double sphereSpeed = calculateSphereSpeed(clusteredSpeed, duration);
        
        // Generate clustered firework with specified parameters
        ClusteredFirework.generate(
            client,
            x, y, z,
            clusteredStartR, clusteredStartG, clusteredStartB,
            clusteredEndR, clusteredEndG, clusteredEndB,
            clusteredSpeed,
            directionCount,
            trackCount,
            spreadAngle,
            duration,           // trajectory duration
            particleLifetime,   // particle lifetime (separate parameter)
            enableTailFlicker   // use parameter value
        );
        
        // Generate expanding sphere firework with weak gravity
        // Use duration for visual coordination with clustered firework
        ExpandingSphereFirework.generate(
            client,
            x, y, z,
            sphereStartR, sphereStartG, sphereStartB,
            sphereEndR, sphereEndG, sphereEndB,
            0.1,  // initial radius (small)
            sphereParticleCount,  // use parameter value
            sphereSpeed,
            duration,  // use duration for visual coordination
            enableTailFlicker   // use parameter value
        );
    }
    
    /**
     * Calculate sphere speed to match clustered firework radius
     * 
     * Estimation approach:
     * - Clustered firework uses K=3.0, M0=2.0, G=9.8
     * - Expanding sphere uses K=3.0, M0=2.0, G=9.8
     * - Estimated decay factor: ~0.6 for clustered, ~0.75 for sphere
     * - Apply speed multiplier for fine-tuning
     * 
     * @param clusteredSpeed Clustered firework speed
     * @param lifetime Lifetime in seconds
     * @return Calculated sphere speed
     */
    private static double calculateSphereSpeed(double clusteredSpeed, double lifetime) {
        // Estimated physics decay factors (to be adjusted through testing)
        double clusteredDecayFactor = 0.6;
        double sphereDecayFactor = 0.75;
        
        // Expected final radius of clustered firework
        double expectedRadius = clusteredSpeed * lifetime * clusteredDecayFactor;
        
        // Calculate required sphere speed
        double sphereSpeed = expectedRadius / (lifetime * sphereDecayFactor);
        
        // Apply multiplier for fine-tuning
        sphereSpeed *= SPHERE_SPEED_MULTIPLIER;
        
        return sphereSpeed;
    }
    

}
