package com.betterdynfirework.client.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record ParticlePayload(
    double x, double y, double z,
    int startR, int startG, int startB,
    int endR, int endG, int endB,
    double vx, double vy, double vz,
    int lifetime
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ParticlePayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "particle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ParticlePayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, ParticlePayload>() {
            @Override
            public ParticlePayload decode(RegistryFriendlyByteBuf buf) {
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
                return new ParticlePayload(x, y, z, startR, startG, startB, endR, endG, endB, vx, vy, vz, lifetime);
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, ParticlePayload payload) {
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
            }
        };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}

