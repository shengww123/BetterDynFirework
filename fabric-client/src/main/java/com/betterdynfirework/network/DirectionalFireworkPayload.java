package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Network payload for Directional Firework effect
 * Parameters: position, colors, speed, angles, track_count, duration, lifetime
 * Total: 17 parameters, ~88 bytes
 */
public record DirectionalFireworkPayload(
    double x, double y, double z,
    int startR, int startG, int startB,
    int endR, int endG, int endB,
    double speed,
    double directionHorizontalAngle,
    double directionVerticalAngle,
    double spreadAngle,
    int trackCount,
    double duration,
    double lifetime,
    boolean enableTailFlicker
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DirectionalFireworkPayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "directional_firework"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DirectionalFireworkPayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, DirectionalFireworkPayload>() {
            @Override
            public DirectionalFireworkPayload decode(RegistryFriendlyByteBuf buf) {
                return new DirectionalFireworkPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble(),
                    buf.readDouble(), buf.readDouble(),
                    buf.readDouble(),
                    buf.readInt(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readBoolean()
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, DirectionalFireworkPayload payload) {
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
                buf.writeDouble(payload.directionHorizontalAngle);
                buf.writeDouble(payload.directionVerticalAngle);
                buf.writeDouble(payload.spreadAngle);
                buf.writeInt(payload.trackCount);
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


