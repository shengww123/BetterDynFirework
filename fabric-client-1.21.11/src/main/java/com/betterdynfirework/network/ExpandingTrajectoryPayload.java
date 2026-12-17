package com.betterdynfirework.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Network payload for Expanding Trajectory with Random Offset effect
 * Parameters: start/end positions, physics params, particle params
 * Total: 15 parameters (intervalTicks and pointsPerTick removed, using fixed 0.1 block spacing)
 */
public record ExpandingTrajectoryPayload(
    double x0, double y0, double z0,
    double x1, double y1, double z1,
    double k, double m0,
    double duration,
    double lifetime,
    double rangeX, double rangeY, double rangeZ,
    int particleCount,
    double speedFactor,
    boolean addShell,
    int shellR,
    int shellG,
    int shellB,
    double shellSize
) implements CustomPayload {

    public static final CustomPayload.Id<ExpandingTrajectoryPayload> ID = 
        new CustomPayload.Id<>(Identifier.of("better_dynfirework", "expanding_trajectory"));

    public static final PacketCodec<RegistryByteBuf, ExpandingTrajectoryPayload> CODEC = 
        new PacketCodec<RegistryByteBuf, ExpandingTrajectoryPayload>() {
            @Override
            public ExpandingTrajectoryPayload decode(RegistryByteBuf buf) {
                return new ExpandingTrajectoryPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(),
                    buf.readDouble(),
                    buf.readBoolean(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble()
                );
            }

            @Override
            public void encode(RegistryByteBuf buf, ExpandingTrajectoryPayload payload) {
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
                buf.writeDouble(payload.rangeX);
                buf.writeDouble(payload.rangeY);
                buf.writeDouble(payload.rangeZ);
                buf.writeInt(payload.particleCount);
                buf.writeDouble(payload.speedFactor);
                buf.writeBoolean(payload.addShell);
                buf.writeInt(payload.shellR);
                buf.writeInt(payload.shellG);
                buf.writeInt(payload.shellB);
                buf.writeDouble(payload.shellSize);
            }
        };

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}




