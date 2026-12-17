package com.betterdynfirework.client.network;

import com.betterdynfirework.fireworks.ComboExpandingClusteredFirework;
import com.betterdynfirework.network.ComboExpandingClusteredPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;

/**
 * Combo Expanding Clustered Packet Handler - 组合烟花网络包处理器
 * 
 * 处理从服务器发送的组合烟花（扩散球面+集束）数据包，在客户端生成粒子效果
 */
@Environment(EnvType.CLIENT)
public class ComboExpandingClusteredPacketHandler {
    
    /**
     * 注册网络处理器
     */
    public static void register() {
        ClientPlayNetworking.registerGlobalReceiver(
            ComboExpandingClusteredPayload.ID,
            ComboExpandingClusteredPacketHandler::handle
        );
    }
    
    /**
     * 处理组合烟花数据包
     * 
     * @param payload 组合烟花数据
     * @param context 客户端网络上下文
     */
    public static void handle(ComboExpandingClusteredPayload payload, ClientPlayNetworking.Context context) {
        context.client().execute(() -> {
            MinecraftClient client = context.client();
            
            // 调用ComboExpandingClusteredFirework.generate()生成烟花效果
            ComboExpandingClusteredFirework.generate(
                client,
                payload.x(), payload.y(), payload.z(),
                payload.clusteredStartR(), payload.clusteredStartG(), payload.clusteredStartB(),
                payload.clusteredEndR(), payload.clusteredEndG(), payload.clusteredEndB(),
                payload.clusteredSpeed(),
                payload.directionCount(),
                payload.trackCount(),
                payload.spreadAngle(),
                payload.duration(),
                payload.particleLifetime(),
                payload.sphereStartR(), payload.sphereStartG(), payload.sphereStartB(),
                payload.sphereEndR(), payload.sphereEndG(), payload.sphereEndB(),
                payload.sphereParticleCount(),
                payload.enableTailFlicker()
            );
        });
    }
}
