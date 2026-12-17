package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Payload for double helix spiral firework effect (v2.0)
 * Port from Python: gui/lib/special_effects.py::double_helix_spiral
 *
 * Creates a DNA-like double helix effect with two intertwining spirals
 * Packet size: ~138 bytes
 */
public record DoubleHelixSpiralPayload(
    double centerX,
    double centerZ,
    double baseY,
    double helixRadius,
    double riseSpeed,
    double rotationSpeed,
    int particleDensity,
    double minVy,
    double maxVy,
    double lifetime,
    int durationTicks,
    int startR1, int startG1, int startB1,
    int endR1, int endG1, int endB1,
    int startR2, int startG2, int startB2,
    int endR2, int endG2, int endB2
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DoubleHelixSpiralPayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "double_helix"));

    public static final StreamCodec<RegistryFriendlyByteBuf, DoubleHelixSpiralPayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, DoubleHelixSpiralPayload>() {
            @Override
            public DoubleHelixSpiralPayload decode(RegistryFriendlyByteBuf buf) {
                return new DoubleHelixSpiralPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt()
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, DoubleHelixSpiralPayload payload) {
                buf.writeDouble(payload.centerX);
                buf.writeDouble(payload.centerZ);
                buf.writeDouble(payload.baseY);
                buf.writeDouble(payload.helixRadius);
                buf.writeDouble(payload.riseSpeed);
                buf.writeDouble(payload.rotationSpeed);
                buf.writeInt(payload.particleDensity);
                buf.writeDouble(payload.minVy);
                buf.writeDouble(payload.maxVy);
                buf.writeDouble(payload.lifetime);
                buf.writeInt(payload.durationTicks);
                buf.writeInt(payload.startR1);
                buf.writeInt(payload.startG1);
                buf.writeInt(payload.startB1);
                buf.writeInt(payload.endR1);
                buf.writeInt(payload.endG1);
                buf.writeInt(payload.endB1);
                buf.writeInt(payload.startR2);
                buf.writeInt(payload.startG2);
                buf.writeInt(payload.startB2);
                buf.writeInt(payload.endR2);
                buf.writeInt(payload.endG2);
                buf.writeInt(payload.endB2);
            }
        };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}










