package com.betterdynfirework.client.network;

import com.betterdynfirework.client.BetterDynFireworkClient;
import com.betterdynfirework.client.particle.CustomGlowParticle;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;

public class ParticlePacketHandler {
    // 默认爆炸粒子物理参数
    private static final double DEFAULT_MASS = 0.02;
    private static final double DEFAULT_AIR_RESISTANCE = 3.0;
    private static final double DEFAULT_GRAVITY = 9.8;

    public static void handle(MinecraftClient client, ParticlePayload payload) {
        BetterDynFireworkClient.LOGGER.info(">>> Received particle packet! Position: ({}, {}, {})", 
            payload.x(), payload.y(), payload.z());
        
        try {
            createParticle(client, payload);
        } catch (Exception e) {
            BetterDynFireworkClient.LOGGER.error("Error handling particle packet", e);
            e.printStackTrace();
        }
    }

    private static void createParticle(MinecraftClient client, ParticlePayload payload) {
        ClientWorld world = client.world;
        if (world == null) {
            BetterDynFireworkClient.LOGGER.warn("Client world is null, cannot create particle");
            return;
        }

        try {
            var factory = BetterDynFireworkClient.getParticleFactory();
            if (factory == null) {
                BetterDynFireworkClient.LOGGER.error("Particle factory is null! Particle system not initialized properly");
                return;
            }

            var particle = factory.createParticle(
                world,
                payload.x(), payload.y(), payload.z(),
                payload.vx(), payload.vy(), payload.vz(),
                payload.startR(), payload.startG(), payload.startB(),
                payload.endR(), payload.endG(), payload.endB(),
                payload.lifetime(),
                DEFAULT_MASS,
                DEFAULT_AIR_RESISTANCE,
                DEFAULT_GRAVITY,
                0.3,  // size
                0.0  // 【方案A】单个粒子包trajectoryTime=0
            );

            client.particleManager.addParticle(particle);

            BetterDynFireworkClient.LOGGER.info(
                "[OK] Created custom particle - Pos: ({}, {}, {}), Color: ({},{},{}) -> ({},{},{}), Lifetime: {} ticks",
                String.format("%.2f", payload.x()), 
                String.format("%.2f", payload.y()), 
                String.format("%.2f", payload.z()),
                payload.startR(), payload.startG(), payload.startB(),
                payload.endR(), payload.endG(), payload.endB(),
                payload.lifetime()
            );

        } catch (Exception e) {
            BetterDynFireworkClient.LOGGER.error("Error creating particle", e);
            e.printStackTrace();
        }
    }
}
