package com.betterdynfirework.network;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * Beam Firework Payload - 直线束状烟花网络数据包
 * 
 * 用于在服务器和客户端之间传输束状烟花的参数
 */
public record BeamFireworkPayload(
    double x, double y, double z,           // 起始坐标
    int startR, int startG, int startB,     // 起始颜色
    int endR, int endG, int endB,           // 结束颜色
    double minSpeed,                        // 最小速度
    double maxSpeed,                        // 最大速度
    double horizontalAngle,                 // 水平角度
    double verticalAngle,                   // 垂直角度
    double spreadAngle,                     // 扩散角度
    int beamCount,                          // 束数量
    int particlesPerBeam,                   // 每条束的粒子数
    double lifetime                         // 粒子生命周期
) implements CustomPayload {
    
    public static final Id<BeamFireworkPayload> ID = 
        new Id<>(Identifier.of("better_dynfirework", "beam_firework"));
    
    public static final PacketCodec<RegistryByteBuf, BeamFireworkPayload> CODEC = 
        new PacketCodec<RegistryByteBuf, BeamFireworkPayload>() {
            @Override
            public BeamFireworkPayload decode(RegistryByteBuf buf) {
                return new BeamFireworkPayload(
                    buf.readDouble(),   // x
                    buf.readDouble(),   // y
                    buf.readDouble(),   // z
                    buf.readInt(),      // startR
                    buf.readInt(),      // startG
                    buf.readInt(),      // startB
                    buf.readInt(),      // endR
                    buf.readInt(),      // endG
                    buf.readInt(),      // endB
                    buf.readDouble(),   // minSpeed
                    buf.readDouble(),   // maxSpeed
                    buf.readDouble(),   // horizontalAngle
                    buf.readDouble(),   // verticalAngle
                    buf.readDouble(),   // spreadAngle
                    buf.readInt(),      // beamCount
                    buf.readInt(),      // particlesPerBeam
                    buf.readDouble()    // lifetime
                );
            }

            @Override
            public void encode(RegistryByteBuf buf, BeamFireworkPayload payload) {
                buf.writeDouble(payload.x);
                buf.writeDouble(payload.y);
                buf.writeDouble(payload.z);
                buf.writeInt(payload.startR);
                buf.writeInt(payload.startG);
                buf.writeInt(payload.startB);
                buf.writeInt(payload.endR);
                buf.writeInt(payload.endG);
                buf.writeInt(payload.endB);
                buf.writeDouble(payload.minSpeed);
                buf.writeDouble(payload.maxSpeed);
                buf.writeDouble(payload.horizontalAngle);
                buf.writeDouble(payload.verticalAngle);
                buf.writeDouble(payload.spreadAngle);
                buf.writeInt(payload.beamCount);
                buf.writeInt(payload.particlesPerBeam);
                buf.writeDouble(payload.lifetime);
            }
        };
    
    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
