package com.betterdynfirework.client.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * 恒定大小粒子网络数据包
 * 用于在服务器和客户端之间传输恒定大小粒子数据
 */
public record ConstantSizeParticlePayload(
    double x, double y, double z,
    int startR, int startG, int startB,
    int endR, int endG, int endB,
    double vx, double vy, double vz,
    int lifetime,
    double mass,
    double airResistance,
    double gravity,
    double size
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ConstantSizeParticlePayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "constant_particle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ConstantSizeParticlePayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, ConstantSizeParticlePayload>() {
            @Override
            public ConstantSizeParticlePayload decode(RegistryFriendlyByteBuf buf) {
                double x = buf.readDouble();
                double y = buf.readDouble();
                double z = buf.readDouble();
                int startR = buf.readInt();
                int startG = buf.readInt();
                int startB = buf.readInt();
                int endR = buf.readInt();
                int endG = buf.readInt();
                int endB = buf.readInt();
                double vx = buf.readDouble();
                double vy = buf.readDouble();
                double vz = buf.readDouble();
                int lifetime = buf.readInt();
                double mass = buf.readDouble();
                double airResistance = buf.readDouble();
                double gravity = buf.readDouble();
                double size = buf.readDouble();
                return new ConstantSizeParticlePayload(
                    x, y, z,
                    startR, startG, startB,
                    endR, endG, endB,
                    vx, vy, vz,
                    lifetime,
                    mass, airResistance, gravity, size
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, ConstantSizeParticlePayload payload) {
                buf.writeDouble(payload.x);
                buf.writeDouble(payload.y);
                buf.writeDouble(payload.z);
                buf.writeInt(payload.startR);
                buf.writeInt(payload.startG);
                buf.writeInt(payload.startB);
                buf.writeInt(payload.endR);
                buf.writeInt(payload.endG);
                buf.writeInt(payload.endB);
                buf.writeDouble(payload.vx);
                buf.writeDouble(payload.vy);
                buf.writeDouble(payload.vz);
                buf.writeInt(payload.lifetime);
                buf.writeDouble(payload.mass);
                buf.writeDouble(payload.airResistance);
                buf.writeDouble(payload.gravity);
                buf.writeDouble(payload.size);
            }
        };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
