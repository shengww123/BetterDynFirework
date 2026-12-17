package com.betterdynfirework.client.network;

import com.betterdynfirework.client.particle.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

/**
 * 批量粒子数据包
 * 用于一次性发送多个粒子数据，减少网络包数量
 */
public record ParticleBatchPayload(
    List<ParticleData> particles
) implements CustomPacketPayload {

    /**
     * 单个粒子数据
     */
    public static record ParticleData(
        double x, double y, double z,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double vx, double vy, double vz,
        int lifetime,
        int tickDelay,        // 相对当前tick的延迟（0=立即，1=下一tick）
        double mass,          // 粒子质量（kg）
        double airResistance, // 空气阻力系数（kg/s）
        double gravity,       // 重力加速度（m/s²）
        ParticleType particleType,  // 粒子类型（NORMAL 或 CONSTANT_SIZE）
        double size,          // 粒子大小
        double trajectoryTime // 粒子在轨迹上的时间位置（秒），用于物理计算
    ) {}

    public static final CustomPacketPayload.Type<ParticleBatchPayload> ID =
        new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath("better_dynfirework", "particle_batch"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ParticleBatchPayload> CODEC =
        new StreamCodec<RegistryFriendlyByteBuf, ParticleBatchPayload>() {
            @Override
            public ParticleBatchPayload decode(RegistryFriendlyByteBuf buf) {
                // 读取粒子数量
                int count = buf.readInt();
                List<ParticleData> particles = new ArrayList<>(count);

                // 读取每个粒子的数据
                for (int i = 0; i < count; i++) {
                    double x = buf.readDouble();
                    double y = buf.readDouble();
                    double z = buf.readDouble();
                    int startR = buf.readInt();
                    int startG = buf.readInt();
                    int startB = buf.readInt();
                    int endR = buf.readInt();
                    int endG = buf.readInt();
                    int endB = buf.readInt();
                    double vx = buf.readDouble();
                    double vy = buf.readDouble();
                    double vz = buf.readDouble();
                    int lifetime = buf.readInt();
                    int tickDelay = buf.readInt();
                    double mass = buf.readDouble();
                    double airResistance = buf.readDouble();
                    double gravity = buf.readDouble();
                    int particleTypeId = buf.readInt();
                    ParticleType particleType = ParticleType.fromId(particleTypeId);
                    double size = buf.readDouble();
                    double trajectoryTime = buf.readDouble();

                    particles.add(new ParticleData(
                        x, y, z,
                        startR, startG, startB,
                        endR, endG, endB,
                        vx, vy, vz,
                        lifetime,
                        tickDelay,
                        mass,
                        airResistance,
                        gravity,
                        particleType,
                        size,
                        trajectoryTime
                    ));
                }

                return new ParticleBatchPayload(particles);
            }

            @Override
            public void encode(RegistryFriendlyByteBuf buf, ParticleBatchPayload payload) {
                // 写入粒子数量
                buf.writeInt(payload.particles.size());

                // 写入每个粒子的数据
                for (ParticleData particle : payload.particles) {
                    buf.writeDouble(particle.x);
                    buf.writeDouble(particle.y);
                    buf.writeDouble(particle.z);
                    buf.writeInt(particle.startR);
                    buf.writeInt(particle.startG);
                    buf.writeInt(particle.startB);
                    buf.writeInt(particle.endR);
                    buf.writeInt(particle.endG);
                    buf.writeInt(particle.endB);
                    buf.writeDouble(particle.vx);
                    buf.writeDouble(particle.vy);
                    buf.writeDouble(particle.vz);
                    buf.writeInt(particle.lifetime);
                    buf.writeInt(particle.tickDelay);
                    buf.writeDouble(particle.mass);
                    buf.writeDouble(particle.airResistance);
                    buf.writeDouble(particle.gravity);
                    buf.writeInt(particle.particleType.getId());
                    buf.writeDouble(particle.size);
                    buf.writeDouble(particle.trajectoryTime);
                }
            }
        };

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}

