package com.betterdynfirework.client.network;

import com.betterdynfirework.fireworks.NebulaFirework;
import com.betterdynfirework.network.NebulaFireworkPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * Client-side packet handler for Nebula Firework
 */
public class NebulaFireworkPacketHandler {
    
    /**
     * Register the packet handler
     */
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
            NebulaFireworkPayload.ID,
            NebulaFireworkPacketHandler::handle
        );
    }
    
    /**
     * Handle incoming nebula firework packet
     */
    private static void handle(
        NebulaFireworkPayload payload,
        ClientPlayNetworking.Context context
    ) {
        context.client().execute(() -> {
            NebulaFirework.generate(
                context.client(),
                payload.x(), payload.y(), payload.z(),
                payload.startR(), payload.startG(), payload.startB(),
                payload.endR(), payload.endG(), payload.endB(),
                payload.particleCount(),
                payload.expansionSpeed(),
                payload.lifetime(),
                payload.densityFalloff()
            );
        });
    }
}
