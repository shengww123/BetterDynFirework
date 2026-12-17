package com.betterdynfirework.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Payload for launch spark trajectory firework effect (v2.0)
 * Port from Python: gui/lib/firework_trajectories.py::launch_spark_trajectory
 * 
 * Creates sparks along a calculated trajectory (no trail, only sparks)
 * Packet size: ~66 bytes
 */
public record LaunchSparkTrajectoryPayload(
    double x0,
    double y0,
    double z0,
    double x1,
    double y1,
    double z1,
    double duration,
    double k,
    double m0,
    int particleCount,
    boolean addShell,
    int shellR,
    int shellG,
    int shellB,
    double shellSize
) implements CustomPayload {
    
    public static final CustomPayload.Id<LaunchSparkTrajectoryPayload> ID = 
        new CustomPayload.Id<>(Identifier.of("better_dynfirework", "launch_spark"));
    
    public static final PacketCodec<RegistryByteBuf, LaunchSparkTrajectoryPayload> CODEC = 
        new PacketCodec<RegistryByteBuf, LaunchSparkTrajectoryPayload>() {
            @Override
            public LaunchSparkTrajectoryPayload decode(RegistryByteBuf buf) {
                return new LaunchSparkTrajectoryPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(),
                    buf.readBoolean(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble()
                );
            }

            @Override
            public void encode(RegistryByteBuf buf, LaunchSparkTrajectoryPayload payload) {
                buf.writeDouble(payload.x0);
                buf.writeDouble(payload.y0);
                buf.writeDouble(payload.z0);
                buf.writeDouble(payload.x1);
                buf.writeDouble(payload.y1);
                buf.writeDouble(payload.z1);
                buf.writeDouble(payload.duration);
                buf.writeDouble(payload.k);
                buf.writeDouble(payload.m0);
                buf.writeInt(payload.particleCount);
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
















