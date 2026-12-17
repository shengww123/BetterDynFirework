package com.betterdynfirework.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Payload for rotating ring with dispersion firework effect (v2.0)
 * Port from Python: gui/lib/special_effects.py::rotating_ring_with_dispersion
 * 
 * Creates a rotating horizontal ring (torus) effect with radial dispersion
 * Packet size: ~102 bytes
 */
public record RotatingRingWithDispersionPayload(
    double centerX,
    double centerY,
    double centerZ,
    double ringRadius,
    double tubeRadius,
    double rotationSpeed,
    int particleDensity,
    double radialVelocity,
    double lifetime,
    int durationTicks,
    int startR, int startG, int startB,
    int endR, int endG, int endB
) implements CustomPayload {
    
    public static final CustomPayload.Id<RotatingRingWithDispersionPayload> ID = 
        new CustomPayload.Id<>(Identifier.of("better_dynfirework", "rotating_ring"));
    
    public static final PacketCodec<RegistryByteBuf, RotatingRingWithDispersionPayload> CODEC = 
        new PacketCodec<RegistryByteBuf, RotatingRingWithDispersionPayload>() {
            @Override
            public RotatingRingWithDispersionPayload decode(RegistryByteBuf buf) {
                return new RotatingRingWithDispersionPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readDouble(), buf.readDouble(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt()
                );
            }

            @Override
            public void encode(RegistryByteBuf buf, RotatingRingWithDispersionPayload payload) {
                buf.writeDouble(payload.centerX);
                buf.writeDouble(payload.centerY);
                buf.writeDouble(payload.centerZ);
                buf.writeDouble(payload.ringRadius);
                buf.writeDouble(payload.tubeRadius);
                buf.writeDouble(payload.rotationSpeed);
                buf.writeInt(payload.particleDensity);
                buf.writeDouble(payload.radialVelocity);
                buf.writeDouble(payload.lifetime);
                buf.writeInt(payload.durationTicks);
                buf.writeInt(payload.startR);
                buf.writeInt(payload.startG);
                buf.writeInt(payload.startB);
                buf.writeInt(payload.endR);
                buf.writeInt(payload.endG);
                buf.writeInt(payload.endB);
            }
        };
    
    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}












