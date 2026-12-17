package com.betterdynfirework.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Payload for expanding sphere firework effect (v2.0)
 * Packet size: 77 bytes (3*8 + 6*4 + 8 + 4 + 8 + 4 = 24+24+20 = 68 bytes)
 */
public record ExpandingSphereFireworkPayload(
    double x,
    double y,
    double z,
    int startR,
    int startG,
    int startB,
    int endR,
    int endG,
    int endB,
    double radius,
    int particleCount,
    double radialSpeed,
    double lifetime,
    boolean enableTailFlicker
) implements CustomPayload {
    
    public static final CustomPayload.Id<ExpandingSphereFireworkPayload> ID = 
        new CustomPayload.Id<>(Identifier.of("better_dynfirework", "expanding_sphere"));
    
    public static final PacketCodec<RegistryByteBuf, ExpandingSphereFireworkPayload> CODEC = 
        new PacketCodec<RegistryByteBuf, ExpandingSphereFireworkPayload>() {
            @Override
            public ExpandingSphereFireworkPayload decode(RegistryByteBuf buf) {
                double x = buf.readDouble();
                double y = buf.readDouble();
                double z = buf.readDouble();
                int startR = buf.readInt();
                int startG = buf.readInt();
                int startB = buf.readInt();
                int endR = buf.readInt();
                int endG = buf.readInt();
                int endB = buf.readInt();
                double radius = buf.readDouble();
                int particleCount = buf.readInt();
                double radialSpeed = buf.readDouble();
                double lifetime = buf.readDouble();
                boolean enableTailFlicker = buf.readBoolean();
                
                return new ExpandingSphereFireworkPayload(
                    x, y, z,
                    startR, startG, startB,
                    endR, endG, endB,
                    radius, particleCount, radialSpeed, lifetime, enableTailFlicker
                );
            }

            @Override
            public void encode(RegistryByteBuf buf, ExpandingSphereFireworkPayload payload) {
                buf.writeDouble(payload.x);
                buf.writeDouble(payload.y);
                buf.writeDouble(payload.z);
                buf.writeInt(payload.startR);
                buf.writeInt(payload.startG);
                buf.writeInt(payload.startB);
                buf.writeInt(payload.endR);
                buf.writeInt(payload.endG);
                buf.writeInt(payload.endB);
                buf.writeDouble(payload.radius);
                buf.writeInt(payload.particleCount);
                buf.writeDouble(payload.radialSpeed);
                buf.writeDouble(payload.lifetime);
                buf.writeBoolean(payload.enableTailFlicker);
            }
        };
    
    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}


