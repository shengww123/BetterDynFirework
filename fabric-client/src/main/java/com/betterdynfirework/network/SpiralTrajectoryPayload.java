package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Spiral Trajectory Payload
 * Network packet for spiral ascending trajectory effect
 *
 * Creates a spiral trajectory with:
 * - Gradually decreasing radius towards the end
 * - Thick effect with multiple particles
 * - Micro random offset for natural appearance
 */
public record SpiralTrajectoryPayload(
    double x0, double y0, double z0,
    double x1, double y1, double z1,
    double k,
    double m0,
    double duration,
    double lifetime,
    double spiralRadius,
    double spiralSpeed,
    double shrinkExponent,
    int particleCount,
    double microOffsetStrength,
    double rangeX,
    double rangeY,
    double rangeZ,
    boolean addShell,
    int shellR,
    int shellG,
    int shellB,
    double shellSize
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SpiralTrajectoryPayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "spiral_trajectory"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SpiralTrajectoryPayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, SpiralTrajectoryPayload>() {
            @Override
            public SpiralTrajectoryPayload decode(RegistryFriendlyByteBuf buf) {
                return new SpiralTrajectoryPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),  // x0, y0, z0
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),  // x1, y1, z1
                    buf.readDouble(),  // k
                    buf.readDouble(),  // m0
                    buf.readDouble(),  // duration
                    buf.readDouble(),  // lifetime
                    buf.readDouble(),  // spiralRadius
                    buf.readDouble(),  // spiralSpeed
                    buf.readDouble(),  // shrinkExponent
                    buf.readInt(),     // particleCount
                    buf.readDouble(),  // microOffsetStrength
                    buf.readDouble(),  // rangeX
                    buf.readDouble(),  // rangeY
                    buf.readDouble(),  // rangeZ
                    buf.readBoolean(), // addShell
                    buf.readInt(),     // shellR
                    buf.readInt(),     // shellG
                    buf.readInt(),     // shellB
                    buf.readDouble()   // shellSize
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, SpiralTrajectoryPayload payload) {
                buf.writeDouble(payload.x0);
                buf.writeDouble(payload.y0);
                buf.writeDouble(payload.z0);
                buf.writeDouble(payload.x1);
                buf.writeDouble(payload.y1);
                buf.writeDouble(payload.z1);
                buf.writeDouble(payload.k);
                buf.writeDouble(payload.m0);
                buf.writeDouble(payload.duration);
                buf.writeDouble(payload.lifetime);
                buf.writeDouble(payload.spiralRadius);
                buf.writeDouble(payload.spiralSpeed);
                buf.writeDouble(payload.shrinkExponent);
                buf.writeInt(payload.particleCount);
                buf.writeDouble(payload.microOffsetStrength);
                buf.writeDouble(payload.rangeX);
                buf.writeDouble(payload.rangeY);
                buf.writeDouble(payload.rangeZ);
                buf.writeBoolean(payload.addShell);
                buf.writeInt(payload.shellR);
                buf.writeInt(payload.shellG);
                buf.writeInt(payload.shellB);
                buf.writeDouble(payload.shellSize);
            }
        };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
