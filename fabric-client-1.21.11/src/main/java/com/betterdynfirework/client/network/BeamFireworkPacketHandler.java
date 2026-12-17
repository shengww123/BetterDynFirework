package com.betterdynfirework.client.network;

import com.betterdynfirework.fireworks.BeamFirework;
import com.betterdynfirework.network.BeamFireworkPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

/**
 * Beam Firework Packet Handler - 束状烟花网络包处理器
 * 
 * 处理从服务器发送的束状烟花数据包，在客户端生成粒子效果
 */
@Environment(EnvType.CLIENT)
public class BeamFireworkPacketHandler {
    
    /**
     * 注册网络处理器
     */
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
            BeamFireworkPayload.ID,
            BeamFireworkPacketHandler::handle
        );
    }
    
    /**
     * 处理束状烟花数据包
     * 
     * @param payload 束状烟花数据
     * @param context 客户端网络上下文
     */
    public static void handle(BeamFireworkPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            MinecraftClient client = context.client();
            
            // 调用BeamFirework.generate()生成烟花效果
            BeamFirework.generate(
                client,
                payload.x(), payload.y(), payload.z(),
                payload.startR(), payload.startG(), payload.startB(),
                payload.endR(), payload.endG(), payload.endB(),
                payload.minSpeed(),
                payload.maxSpeed(),
                payload.horizontalAngle(),
                payload.verticalAngle(),
                payload.spreadAngle(),
                payload.beamCount(),
                payload.particlesPerBeam(),
                payload.lifetime()
            );
        });
    }
}
