package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Payload for double layer firework effect (v2.0)
 * Packet size: ~117 bytes
 */
public record DoubleLayerFireworkPayload(
    double x,
    double y,
    double z,
    int innerStartR,
    int innerStartG,
    int innerStartB,
    int innerEndR,
    int innerEndG,
    int innerEndB,
    int outerStartR,
    int outerStartG,
    int outerStartB,
    int outerEndR,
    int outerEndG,
    int outerEndB,
    double innerSpeed,
    double outerSpeed,
    int innerParticleCount,
    int outerParticleCount,
    double duration,
    double lifetime,
    boolean enableTailFlicker
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DoubleLayerFireworkPayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "double_layer"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DoubleLayerFireworkPayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, DoubleLayerFireworkPayload>() {
            @Override
            public DoubleLayerFireworkPayload decode(RegistryFriendlyByteBuf buf) {
                return new DoubleLayerFireworkPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readInt(),
                    buf.readDouble(), buf.readDouble(),
                    buf.readBoolean()
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, DoubleLayerFireworkPayload payload) {
                buf.writeDouble(payload.x);
                buf.writeDouble(payload.y);
                buf.writeDouble(payload.z);
                buf.writeInt(payload.innerStartR);
                buf.writeInt(payload.innerStartG);
                buf.writeInt(payload.innerStartB);
                buf.writeInt(payload.innerEndR);
                buf.writeInt(payload.innerEndG);
                buf.writeInt(payload.innerEndB);
                buf.writeInt(payload.outerStartR);
                buf.writeInt(payload.outerStartG);
                buf.writeInt(payload.outerStartB);
                buf.writeInt(payload.outerEndR);
                buf.writeInt(payload.outerEndG);
                buf.writeInt(payload.outerEndB);
                buf.writeDouble(payload.innerSpeed);
                buf.writeDouble(payload.outerSpeed);
                buf.writeInt(payload.innerParticleCount);
                buf.writeInt(payload.outerParticleCount);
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


