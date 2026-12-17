package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Payload for single layer firework effect (v2.0)
 */
public record SingleLayerFireworkPayload(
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
    int particleCount,
    double duration,
    double lifetime,
    boolean enableTailFlicker
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SingleLayerFireworkPayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "single_layer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SingleLayerFireworkPayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, SingleLayerFireworkPayload>() {
            @Override
            public SingleLayerFireworkPayload decode(RegistryFriendlyByteBuf buf) {
                return new SingleLayerFireworkPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble(), buf.readInt(),
                    buf.readDouble(), buf.readDouble(),
                    buf.readBoolean()
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, SingleLayerFireworkPayload payload) {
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
                buf.writeInt(payload.particleCount);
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


