package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Continuous Spray Payload - 持续喷射烟花网络数据包
 *
 * 用于在服务器和客户端之间传输持续喷射烟花的参数
 */
public record ContinuousSprayPayload(
    double x, double y, double z,           // 发射点坐标
    int startR, int startG, int startB,     // 起始颜色
    int endR, int endG, int endB,           // 结束颜色
    double minSpeed,                        // 最小速度
    double maxSpeed,                        // 最大速度
    double horizontalAngle,                 // 水平角度
    double verticalAngle,                   // 垂直角度
    double coneAngle,                       // 圆锥角度
    int sprayDuration,                      // 喷射持续时间（ticks）
    int particlesPerTick,                   // 每tick生成的粒子数
    int particleLifetime                    // 单个粒子生命周期（ticks）
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ContinuousSprayPayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "continuous_spray"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ContinuousSprayPayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, ContinuousSprayPayload>() {
            @Override
            public ContinuousSprayPayload decode(RegistryFriendlyByteBuf buf) {
                return new ContinuousSprayPayload(
                    buf.readDouble(),   // x
                    buf.readDouble(),   // y
                    buf.readDouble(),   // z
                    buf.readInt(),      // startR
                    buf.readInt(),      // startG
                    buf.readInt(),      // startB
                    buf.readInt(),      // endR
                    buf.readInt(),      // endG
                    buf.readInt(),      // endB
                    buf.readDouble(),   // minSpeed
                    buf.readDouble(),   // maxSpeed
                    buf.readDouble(),   // horizontalAngle
                    buf.readDouble(),   // verticalAngle
                    buf.readDouble(),   // coneAngle
                    buf.readInt(),      // sprayDuration
                    buf.readInt(),      // particlesPerTick
                    buf.readInt()       // particleLifetime
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, ContinuousSprayPayload payload) {
                buf.writeDouble(payload.x);
                buf.writeDouble(payload.y);
                buf.writeDouble(payload.z);
                buf.writeInt(payload.startR);
                buf.writeInt(payload.startG);
                buf.writeInt(payload.startB);
                buf.writeInt(payload.endR);
                buf.writeInt(payload.endG);
                buf.writeInt(payload.endB);
                buf.writeDouble(payload.minSpeed);
                buf.writeDouble(payload.maxSpeed);
                buf.writeDouble(payload.horizontalAngle);
                buf.writeDouble(payload.verticalAngle);
                buf.writeDouble(payload.coneAngle);
                buf.writeInt(payload.sprayDuration);
                buf.writeInt(payload.particlesPerTick);
                buf.writeInt(payload.particleLifetime);
            }
        };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
