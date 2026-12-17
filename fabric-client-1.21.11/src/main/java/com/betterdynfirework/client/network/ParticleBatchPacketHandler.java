package com.betterdynfirework.client.network;

import com.betterdynfirework.client.BetterDynFireworkClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.particle.ParticleType;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;
import net.minecraft.client.MinecraftClient;

/**
 * 批量粒子数据包处理器
 * 接收批量粒子数据包，根据延迟分发到调度器或立即生成
 */
public class ParticleBatchPacketHandler {

    /**
     * 处理批量粒子数据包
     * 
     * @param client Minecraft客户端实例
     * @param payload 批量粒子数据包
     */
    public static void handle(MinecraftClient client, ParticleBatchPayload payload) {
        int totalCount = payload.particles().size();
        int immediateCount = 0;
        int scheduledCount = 0;

        BetterDynFireworkClient.LOGGER.info(
            ">>> Received particle batch! Total particles: {}", 
            totalCount
        );

        try {
            for (ParticleData data : payload.particles()) {
                if (data.tickDelay() == 0) {
                    // 立即生成粒子
                    createImmediateParticle(client, data);
                    immediateCount++;
                } else {
                    // 调度到未来tick
                    ParticleScheduler.schedule(data, data.tickDelay());
                    scheduledCount++;
                }
            }

            BetterDynFireworkClient.LOGGER.info(
                "[OK] Processed batch - Immediate: {}, Scheduled: {}", 
                immediateCount, 
                scheduledCount
            );

        } catch (Exception e) {
            BetterDynFireworkClient.LOGGER.error("Error handling particle batch", e);
            e.printStackTrace();
        }
    }

    /**
     * 立即创建粒子（delay=0）
     */
    private static void createImmediateParticle(MinecraftClient client, ParticleData data) {
        if (client.world == null) {
            BetterDynFireworkClient.LOGGER.warn("Client world is null, cannot create particle");
            return;
        }

        try {
            // 根据粒子类型选择对应的工厂
            var particle = switch (data.particleType()) {
                case NORMAL -> {
                    var factory = BetterDynFireworkClient.getParticleFactory();
                    if (factory == null) {
                        BetterDynFireworkClient.LOGGER.error("Normal particle factory is null!");
                        yield null;
                    }
                    yield factory.createParticle(
                        client.world,
                        data.x(), data.y(), data.z(),
                        data.vx(), data.vy(), data.vz(),
                        data.startR(), data.startG(), data.startB(),
                        data.endR(), data.endG(), data.endB(),
                        data.lifetime(),
                        data.mass(),
                        data.airResistance(),
                        data.gravity(),
                        data.size(),
                        data.trajectoryTime()  // 【方案A】传递trajectoryTime
                    );
                }
                case CONSTANT_SIZE -> {
                    var factory = BetterDynFireworkClient.getConstantSizeParticleFactory();
                    if (factory == null) {
                        BetterDynFireworkClient.LOGGER.error("Constant size particle factory is null!");
                        yield null;
                    }
                    yield factory.createParticle(
                        client.world,
                        data.x(), data.y(), data.z(),
                        data.vx(), data.vy(), data.vz(),
                        data.startR(), data.startG(), data.startB(),
                        data.endR(), data.endG(), data.endB(),
                        data.lifetime(),
                        data.mass(),
                        data.airResistance(),
                        data.gravity(),
                        data.size(),
                        false  // 默认启用渐出效果
                        // 注意：ConstantSizeParticle暂不支持trajectoryTime
                    );
                }
            };

            if (particle != null) {
                client.particleManager.addParticle(particle);
            }

        } catch (Exception e) {
            BetterDynFireworkClient.LOGGER.error("Error creating immediate particle", e);
        }
    }
}

