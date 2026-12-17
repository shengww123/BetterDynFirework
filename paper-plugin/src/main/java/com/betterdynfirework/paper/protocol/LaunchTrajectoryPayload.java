package com.betterdynfirework.paper.protocol;

import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Wire-compatible port of the Fabric payload {@code LaunchTrajectoryPayload}.
 * Body size: 133 bytes (big-endian primitives only).
 * Generated from the original CODEC.encode() field order - do not reorder.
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
) implements DfPayload {

    public static final String CHANNEL = "better_dynfirework:launch_trajectory";

    @Override
    public String channel() {
        return CHANNEL;
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeDouble(x0);
        out.writeDouble(y0);
        out.writeDouble(z0);
        out.writeDouble(x1);
        out.writeDouble(y1);
        out.writeDouble(z1);
        out.writeInt(startR);
        out.writeInt(startG);
        out.writeInt(startB);
        out.writeInt(endR);
        out.writeInt(endG);
        out.writeInt(endB);
        out.writeDouble(duration);
        out.writeDouble(k);
        out.writeDouble(m0);
        out.writeDouble(lifetime);
        out.writeDouble(rho);
        out.writeBoolean(addShell);
        out.writeInt(shellR);
        out.writeInt(shellG);
        out.writeInt(shellB);
        out.writeDouble(shellSize);
    }

    @Override
    public double distanceSquaredTo(double px, double py, double pz) {
        double dx0 = px - x0;
        double dy0 = py - y0;
        double dz0 = pz - z0;
        double dx1 = px - x1;
        double dy1 = py - y1;
        double dz1 = pz - z1;
        return Math.min(dx0 * dx0 + dy0 * dy0 + dz0 * dz0, dx1 * dx1 + dy1 * dy1 + dz1 * dz1);
    }
}
