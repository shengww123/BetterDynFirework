package com.betterdynfirework.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Payload for double layer firework effect (v2.0)
 * Packet size: ~117 bytes
 */
public record DoubleLayerFireworkPayload(
    double x,
    double y,
    double z,
    int innerStartR,
    int innerStartG,
    int innerStartB,
    int innerEndR,
    int innerEndG,
    int innerEndB,
    int outerStartR,
    int outerStartG,
    int outerStartB,
    int outerEndR,
    int outerEndG,
    int outerEndB,
    double innerSpeed,
    double outerSpeed,
    int innerParticleCount,
    int outerParticleCount,
    double duration,
    double lifetime,
    boolean enableTailFlicker
) implements CustomPayload {
    
    public static final CustomPayload.Id<DoubleLayerFireworkPayload> ID = 
        new CustomPayload.Id<>(Identifier.of("better_dynfirework", "double_layer"));
    
    public static final PacketCodec<RegistryByteBuf, DoubleLayerFireworkPayload> CODEC = 
        new PacketCodec<RegistryByteBuf, DoubleLayerFireworkPayload>() {
            @Override
            public DoubleLayerFireworkPayload decode(RegistryByteBuf buf) {
                return new DoubleLayerFireworkPayload(
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readInt(),
                    buf.readDouble(), buf.readDouble(),
                    buf.readBoolean()
                );
            }

            @Override
            public void encode(RegistryByteBuf buf, DoubleLayerFireworkPayload payload) {
                buf.writeDouble(payload.x);
                buf.writeDouble(payload.y);
                buf.writeDouble(payload.z);
                buf.writeInt(payload.innerStartR);
                buf.writeInt(payload.innerStartG);
                buf.writeInt(payload.innerStartB);
                buf.writeInt(payload.innerEndR);
                buf.writeInt(payload.innerEndG);
                buf.writeInt(payload.innerEndB);
                buf.writeInt(payload.outerStartR);
                buf.writeInt(payload.outerStartG);
                buf.writeInt(payload.outerStartB);
                buf.writeInt(payload.outerEndR);
                buf.writeInt(payload.outerEndG);
                buf.writeInt(payload.outerEndB);
                buf.writeDouble(payload.innerSpeed);
                buf.writeDouble(payload.outerSpeed);
                buf.writeInt(payload.innerParticleCount);
                buf.writeInt(payload.outerParticleCount);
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


