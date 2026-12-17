package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Nebula Firework Payload
 * Network packet for nebula (volumetric cloud) firework effect
 *
 * All particles spawn from center point with varying speeds
 * Lower speeds are more common (center-dense distribution)
 */
public record NebulaFireworkPayload(
    double x,
    double y,
    double z,
    int startR,
    int startG,
    int startB,
    int endR,
    int endG,
    int endB,
    int particleCount,
    double expansionSpeed,
    double lifetime,
    double densityFalloff
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<NebulaFireworkPayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "nebula_firework"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NebulaFireworkPayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, NebulaFireworkPayload>() {
            @Override
            public NebulaFireworkPayload decode(RegistryFriendlyByteBuf buf) {
                return new NebulaFireworkPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble()
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, NebulaFireworkPayload payload) {
                buf.writeDouble(payload.x);
                buf.writeDouble(payload.y);
                buf.writeDouble(payload.z);
                buf.writeInt(payload.startR);
                buf.writeInt(payload.startG);
                buf.writeInt(payload.startB);
                buf.writeInt(payload.endR);
                buf.writeInt(payload.endG);
                buf.writeInt(payload.endB);
                buf.writeInt(payload.particleCount);
                buf.writeDouble(payload.expansionSpeed);
                buf.writeDouble(payload.lifetime);
                buf.writeDouble(payload.densityFalloff);
            }
        };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
