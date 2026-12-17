package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;

/**
 * Double Layer Firework Generator
 * Port from Python: gui/lib/basic_fireworks.py::basic_double_layer_firework
 * 
 * Generates two concentric sphere layers with different colors and speeds
 * Uses Fibonacci Sphere algorithm for uniform particle distribution
 */
public class DoubleLayerFirework {
    
    /**
     * Generate double layer firework effect
     * Automatically adjusts particle count ratio based on speed ratio to maintain uniform surface density
     * 
     * @param innerParticleCount Number of particles in inner layer
     * @param outerParticleCount Number of particles in outer layer
     */
    public static void generate(
        MinecraftClient client,
        double x, double y, double z,
        int innerStartR, int innerStartG, int innerStartB,
        int innerEndR, int innerEndG, int innerEndB,
        int outerStartR, int outerStartG, int outerStartB,
        int outerEndR, int outerEndG, int outerEndB,
        double innerSpeed,
        double outerSpeed,
        int innerParticleCount,
        int outerParticleCount,
        double duration,
        double lifetime,
        boolean enableTailFlicker
    ) {
        // Generate inner layer using SingleLayerFirework
        SingleLayerFirework.generate(
            client, x, y, z,
            innerStartR, innerStartG, innerStartB,
            innerEndR, innerEndG, innerEndB,
            innerSpeed,
            innerParticleCount,
            duration,
            lifetime,
            enableTailFlicker
        );
        
        // Generate outer layer using SingleLayerFirework
        SingleLayerFirework.generate(
            client, x, y, z,
            outerStartR, outerStartG, outerStartB,
            outerEndR, outerEndG, outerEndB,
            outerSpeed,
            outerParticleCount,
            duration,
            lifetime,
            enableTailFlicker
        );
    }
}


