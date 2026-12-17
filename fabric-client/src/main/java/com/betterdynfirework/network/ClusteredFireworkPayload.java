package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Payload for clustered firework effect (v2.0)
 * Packet size: 93 bytes (3*8 + 7*4 + 5*8 + 1 = 24+28+40+1 = 93 bytes + ID)
 */
public record ClusteredFireworkPayload(
    double x,
    double y,
    double z,
    int startR,
    int startG,
    int startB,
    int endR,
    int endG,
    int endB,
    double speed,
    int directionCount,
    int trackCount,
    double spreadAngle,
    double duration,
    double lifetime,
    boolean enableTailFlicker
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ClusteredFireworkPayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "clustered"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClusteredFireworkPayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, ClusteredFireworkPayload>() {
            @Override
            public ClusteredFireworkPayload decode(RegistryFriendlyByteBuf buf) {
                double x = buf.readDouble();
                double y = buf.readDouble();
                double z = buf.readDouble();
                int startR = buf.readInt();
                int startG = buf.readInt();
                int startB = buf.readInt();
                int endR = buf.readInt();
                int endG = buf.readInt();
                int endB = buf.readInt();
                double speed = buf.readDouble();
                int directionCount = buf.readInt();
                int trackCount = buf.readInt();
                double spreadAngle = buf.readDouble();
                double duration = buf.readDouble();
                double lifetime = buf.readDouble();
                boolean enableTailFlicker = buf.readBoolean();

                return new ClusteredFireworkPayload(
                    x, y, z,
                    startR, startG, startB,
                    endR, endG, endB,
                    speed, directionCount,
                    trackCount, spreadAngle, duration, lifetime, enableTailFlicker
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, ClusteredFireworkPayload payload) {
                buf.writeDouble(payload.x);
                buf.writeDouble(payload.y);
                buf.writeDouble(payload.z);
                buf.writeInt(payload.startR);
                buf.writeInt(payload.startG);
                buf.writeInt(payload.startB);
                buf.writeInt(payload.endR);
                buf.writeInt(payload.endG);
                buf.writeInt(payload.endB);
                buf.writeDouble(payload.speed);
                buf.writeInt(payload.directionCount);
                buf.writeInt(payload.trackCount);
                buf.writeDouble(payload.spreadAngle);
                buf.writeDouble(payload.duration);
                buf.writeDouble(payload.lifetime);
                buf.writeBoolean(payload.enableTailFlicker);
            }
        };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}

