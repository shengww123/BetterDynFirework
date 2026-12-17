package com.betterdynfirework.client.network;

import com.betterdynfirework.fireworks.ContinuousSprayFirework;
import com.betterdynfirework.network.ContinuousSprayPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

/**
 * Continuous Spray Packet Handler - 持续喷射烟花网络包处理器
 * 
 * 处理从服务器发送的持续喷射烟花数据包，在客户端生成粒子效果
 */
@Environment(EnvType.CLIENT)
public class ContinuousSprayPacketHandler {
    
    /**
     * 注册网络处理器
     */
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
            ContinuousSprayPayload.ID,
            ContinuousSprayPacketHandler::handle
        );
    }
    
    /**
     * 处理持续喷射烟花数据包
     * 
     * @param payload 持续喷射烟花数据
     * @param context 客户端网络上下文
     */
    public static void handle(ContinuousSprayPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            MinecraftClient client = context.client();
            
            // 调用ContinuousSprayFirework.generate()生成烟花效果
            ContinuousSprayFirework.generate(
                client,
                payload.x(), payload.y(), payload.z(),
                payload.startR(), payload.startG(), payload.startB(),
                payload.endR(), payload.endG(), payload.endB(),
                payload.minSpeed(),
                payload.maxSpeed(),
                payload.horizontalAngle(),
                payload.verticalAngle(),
                payload.coneAngle(),
                payload.sprayDuration(),
                payload.particlesPerTick(),
                payload.particleLifetime()
            );
        });
    }
}
