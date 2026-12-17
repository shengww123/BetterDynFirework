package com.betterdynfirework.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Payload for single layer firework effect (v2.0)
 */
public record SingleLayerFireworkPayload(
    double x,
    double y,
    double z,
    int startR,
    int startG,
    int startB,
    int endR,
    int endG,
    int endB,
    double speed,
    int particleCount,
    double duration,
    double lifetime,
    boolean enableTailFlicker
) implements CustomPayload {
    
    public static final CustomPayload.Id<SingleLayerFireworkPayload> ID = 
        new CustomPayload.Id<>(Identifier.of("better_dynfirework", "single_layer"));
    
    public static final PacketCodec<RegistryByteBuf, SingleLayerFireworkPayload> CODEC = 
        new PacketCodec<RegistryByteBuf, SingleLayerFireworkPayload>() {
            @Override
            public SingleLayerFireworkPayload decode(RegistryByteBuf buf) {
                return new SingleLayerFireworkPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble(), buf.readInt(),
                    buf.readDouble(), buf.readDouble(),
                    buf.readBoolean()
                );
            }

            @Override
            public void encode(RegistryByteBuf buf, SingleLayerFireworkPayload payload) {
                buf.writeDouble(payload.x);
                buf.writeDouble(payload.y);
                buf.writeDouble(payload.z);
                buf.writeInt(payload.startR);
                buf.writeInt(payload.startG);
                buf.writeInt(payload.startB);
                buf.writeInt(payload.endR);
                buf.writeInt(payload.endG);
                buf.writeInt(payload.endB);
                buf.writeDouble(payload.speed);
                buf.writeInt(payload.particleCount);
                buf.writeDouble(payload.duration);
                buf.writeDouble(payload.lifetime);
                buf.writeBoolean(payload.enableTailFlicker);
            }
        };
    
    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}


