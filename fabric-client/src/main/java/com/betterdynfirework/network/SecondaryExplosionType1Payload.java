package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Secondary Explosion Type 1 Firework Payload
 * 二次爆炸i烟花网络数据包（singlelayer + expanding）
 *
 * 参数：
 * - 主烟花（singlelayer）：14个参数
 * - 二次爆炸（expanding）：4个参数
 *
 * 网络开销：3*8 + 6*4 + 4*8 + 1*4 + 1 + 1*8 + 1*4 + 2*8 = 109字节
 */
public record SecondaryExplosionType1Payload(
    // 主烟花参数（singlelayer）- 14个
    double mainX,
    double mainY,
    double mainZ,
    int mainStartR,
    int mainStartG,
    int mainStartB,
    int mainEndR,
    int mainEndG,
    int mainEndB,
    double mainSpeed,
    int mainParticleCount,
    double mainDuration,
    double mainLifetime,
    boolean mainEnableTailFlicker,
    // 二次爆炸参数（expanding）- 4个
    double secondaryRadius,
    int secondaryParticleCount,
    double secondaryRadialSpeed,
    double secondaryLifetime
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SecondaryExplosionType1Payload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "secondary_explosion_type1"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SecondaryExplosionType1Payload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, SecondaryExplosionType1Payload>() {
            @Override
            public SecondaryExplosionType1Payload decode(RegistryFriendlyByteBuf buf) {
                return new SecondaryExplosionType1Payload(
                    // 主烟花参数
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble(), buf.readInt(),
                    buf.readDouble(), buf.readDouble(),
                    buf.readBoolean(),
                    // 二次爆炸参数
                    buf.readDouble(),
                    buf.readInt(),
                    buf.readDouble(),
                    buf.readDouble()
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, SecondaryExplosionType1Payload payload) {
                // 主烟花参数
                buf.writeDouble(payload.mainX);
                buf.writeDouble(payload.mainY);
                buf.writeDouble(payload.mainZ);
                buf.writeInt(payload.mainStartR);
                buf.writeInt(payload.mainStartG);
                buf.writeInt(payload.mainStartB);
                buf.writeInt(payload.mainEndR);
                buf.writeInt(payload.mainEndG);
                buf.writeInt(payload.mainEndB);
                buf.writeDouble(payload.mainSpeed);
                buf.writeInt(payload.mainParticleCount);
                buf.writeDouble(payload.mainDuration);
                buf.writeDouble(payload.mainLifetime);
                buf.writeBoolean(payload.mainEnableTailFlicker);
                // 二次爆炸参数
                buf.writeDouble(payload.secondaryRadius);
                buf.writeInt(payload.secondaryParticleCount);
                buf.writeDouble(payload.secondaryRadialSpeed);
                buf.writeDouble(payload.secondaryLifetime);
            }
        };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
