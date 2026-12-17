package com.betterdynfirework.client.network;

import com.betterdynfirework.fireworks.SpiralTrajectory;
import com.betterdynfirework.network.SpiralTrajectoryPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

/**
 * Spiral Trajectory Packet Handler
 * Handles client-side reception of spiral trajectory packets
 */
public class SpiralTrajectoryPacketHandler {
    
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
            SpiralTrajectoryPayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    MinecraftClient client = context.client();
                    
                    SpiralTrajectory.generate(
                        client,
                        payload.x0(), payload.y0(), payload.z0(),
                        payload.x1(), payload.y1(), payload.z1(),
                        payload.k(),
                        payload.m0(),
                        payload.duration(),
                        payload.lifetime(),
                        payload.spiralRadius(),
                        payload.spiralSpeed(),
                        payload.shrinkExponent(),
                        payload.particleCount(),
                        payload.microOffsetStrength(),
                        payload.rangeX(),
                        payload.rangeY(),
                        payload.rangeZ(),
                        payload.addShell(),
                        payload.shellR(),
                        payload.shellG(),
                        payload.shellB(),
                        payload.shellSize()
                    );
                });
            }
        );
    }
}
