package com.betterdynfirework.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Secondary Explosion Type 2 Firework Payload
 * 二次爆炸ii烟花网络数据包（singlelayer + singlelayer）
 *
 * 参数：
 * - 主烟花（singlelayer）：14个参数
 * - 二次爆炸（singlelayer）：10个参数
 *
 * 网络开销：3*8 + 6*4 + 4*8 + 1*4 + 1 + 6*4 + 3*8 + 1*4 = 137字节
 */
public record SecondaryExplosionType2Payload(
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
    // 二次爆炸参数（singlelayer）- 10个
    int secondaryStartR,
    int secondaryStartG,
    int secondaryStartB,
    int secondaryEndR,
    int secondaryEndG,
    int secondaryEndB,
    double secondarySpeed,
    int secondaryParticleCount,
    double secondaryDuration,
    double secondaryLifetime
) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SecondaryExplosionType2Payload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "secondary_explosion_type2"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SecondaryExplosionType2Payload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, SecondaryExplosionType2Payload>() {
            @Override
            public SecondaryExplosionType2Payload decode(RegistryFriendlyByteBuf buf) {
                return new SecondaryExplosionType2Payload(
                    // 主烟花参数
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble(), buf.readInt(),
                    buf.readDouble(), buf.readDouble(),
                    buf.readBoolean(),
                    // 二次爆炸参数
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readInt(), buf.readInt(), buf.readInt(),
                    buf.readDouble(), buf.readInt(),
                    buf.readDouble(), buf.readDouble()
                );
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, SecondaryExplosionType2Payload payload) {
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
                buf.writeInt(payload.secondaryStartR);
                buf.writeInt(payload.secondaryStartG);
                buf.writeInt(payload.secondaryStartB);
                buf.writeInt(payload.secondaryEndR);
                buf.writeInt(payload.secondaryEndG);
                buf.writeInt(payload.secondaryEndB);
                buf.writeDouble(payload.secondarySpeed);
                buf.writeInt(payload.secondaryParticleCount);
                buf.writeDouble(payload.secondaryDuration);
                buf.writeDouble(payload.secondaryLifetime);
            }
        };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
