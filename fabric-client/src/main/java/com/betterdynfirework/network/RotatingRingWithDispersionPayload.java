package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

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
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RotatingRingWithDispersionPayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "rotating_ring"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RotatingRingWithDispersionPayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, RotatingRingWithDispersionPayload>() {
            @Override
            public RotatingRingWithDispersionPayload decode(RegistryFriendlyByteBuf buf) {
                return new RotatingRingWithDispersionPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readDouble(), buf.readDouble(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt()
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, RotatingRingWithDispersionPayload payload) {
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
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}












