package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Payload for launch trajectory firework effect (v2.0)
 * Port from Python: gui/lib/firework_trajectories.py::launch_trajectory
 *
 * Uses bisection method to calculate initial velocity to reach target position
 * Packet size: ~150 bytes
 */
public record LaunchTrajectoryPayload(
    double x0,
    double y0,
    double z0,
    double x1,
    double y1,
    double z1,
    int startR,
    int startG,
    int startB,
    int endR,
    int endG,
    int endB,
    double duration,
    double k,
    double m0,
    double lifetime,
    double rho,
    boolean addShell,
    int shellR,
    int shellG,
    int shellB,
    double shellSize
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<LaunchTrajectoryPayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "launch_trajectory"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LaunchTrajectoryPayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, LaunchTrajectoryPayload>() {
            @Override
            public LaunchTrajectoryPayload decode(RegistryFriendlyByteBuf buf) {
                return new LaunchTrajectoryPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readDouble(), buf.readDouble(),
                    buf.readBoolean(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble()
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, LaunchTrajectoryPayload payload) {
                buf.writeDouble(payload.x0);
                buf.writeDouble(payload.y0);
                buf.writeDouble(payload.z0);
                buf.writeDouble(payload.x1);
                buf.writeDouble(payload.y1);
                buf.writeDouble(payload.z1);
                buf.writeInt(payload.startR);
                buf.writeInt(payload.startG);
                buf.writeInt(payload.startB);
                buf.writeInt(payload.endR);
                buf.writeInt(payload.endG);
                buf.writeInt(payload.endB);
                buf.writeDouble(payload.duration);
                buf.writeDouble(payload.k);
                buf.writeDouble(payload.m0);
                buf.writeDouble(payload.lifetime);
                buf.writeDouble(payload.rho);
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













