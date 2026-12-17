package com.betterdynfirework.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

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
) implements CustomPayload {
    
    public static final CustomPayload.Id<DoubleHelixSpiralPayload> ID = 
        new CustomPayload.Id<>(Identifier.of("better_dynfirework", "double_helix"));
    
    public static final PacketCodec<RegistryByteBuf, DoubleHelixSpiralPayload> CODEC = 
        new PacketCodec<RegistryByteBuf, DoubleHelixSpiralPayload>() {
            @Override
            public DoubleHelixSpiralPayload decode(RegistryByteBuf buf) {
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
            public void encode(RegistryByteBuf buf, DoubleHelixSpiralPayload payload) {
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
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}












