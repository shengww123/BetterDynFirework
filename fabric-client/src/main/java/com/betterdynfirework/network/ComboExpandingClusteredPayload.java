package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Combo Expanding Clustered Payload - 组合烟花（扩散球面+集束）网络数据包
 *
 * 用于在服务器和客户端之间传输组合烟花的参数
 */
public record ComboExpandingClusteredPayload(
    double x, double y, double z,                           // 爆炸坐标
    int clusteredStartR, int clusteredStartG, int clusteredStartB,  // 集束起始颜色
    int clusteredEndR, int clusteredEndG, int clusteredEndB,        // 集束结束颜色
    double clusteredSpeed,                                  // 集束速度
    int directionCount,                                     // 球面方向数量
    int trackCount,                                         // 每个方向的轨迹数量
    double spreadAngle,                                     // 扩散角度
    double duration,                                        // 轨迹持续时间（秒）
    double particleLifetime,                                // 粒子存活时间（秒）
    int sphereStartR, int sphereStartG, int sphereStartB,   // 球面起始颜色
    int sphereEndR, int sphereEndG, int sphereEndB,         // 球面结束颜色
    int sphereParticleCount,                                // 球面粒子数量
    boolean enableTailFlicker                               // 是否启用末尾闪烁
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ComboExpandingClusteredPayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "combo_expanding_clustered"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ComboExpandingClusteredPayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, ComboExpandingClusteredPayload>() {
            @Override
            public ComboExpandingClusteredPayload decode(RegistryFriendlyByteBuf buf) {
                return new ComboExpandingClusteredPayload(
                    buf.readDouble(),   // x
                    buf.readDouble(),   // y
                    buf.readDouble(),   // z
                    buf.readInt(),      // clusteredStartR
                    buf.readInt(),      // clusteredStartG
                    buf.readInt(),      // clusteredStartB
                    buf.readInt(),      // clusteredEndR
                    buf.readInt(),      // clusteredEndG
                    buf.readInt(),      // clusteredEndB
                    buf.readDouble(),   // clusteredSpeed
                    buf.readInt(),      // directionCount
                    buf.readInt(),      // trackCount
                    buf.readDouble(),   // spreadAngle
                    buf.readDouble(),   // duration
                    buf.readDouble(),   // particleLifetime
                    buf.readInt(),      // sphereStartR
                    buf.readInt(),      // sphereStartG
                    buf.readInt(),      // sphereStartB
                    buf.readInt(),      // sphereEndR
                    buf.readInt(),      // sphereEndG
                    buf.readInt(),      // sphereEndB
                    buf.readInt(),      // sphereParticleCount
                    buf.readBoolean()   // enableTailFlicker
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, ComboExpandingClusteredPayload payload) {
                buf.writeDouble(payload.x);
                buf.writeDouble(payload.y);
                buf.writeDouble(payload.z);
                buf.writeInt(payload.clusteredStartR);
                buf.writeInt(payload.clusteredStartG);
                buf.writeInt(payload.clusteredStartB);
                buf.writeInt(payload.clusteredEndR);
                buf.writeInt(payload.clusteredEndG);
                buf.writeInt(payload.clusteredEndB);
                buf.writeDouble(payload.clusteredSpeed);
                buf.writeInt(payload.directionCount);
                buf.writeInt(payload.trackCount);
                buf.writeDouble(payload.spreadAngle);
                buf.writeDouble(payload.duration);
                buf.writeDouble(payload.particleLifetime);
                buf.writeInt(payload.sphereStartR);
                buf.writeInt(payload.sphereStartG);
                buf.writeInt(payload.sphereStartB);
                buf.writeInt(payload.sphereEndR);
                buf.writeInt(payload.sphereEndG);
                buf.writeInt(payload.sphereEndB);
                buf.writeInt(payload.sphereParticleCount);
                buf.writeBoolean(payload.enableTailFlicker);
            }
        };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
