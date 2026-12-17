package com.betterdynfirework.client.particle;

import com.betterdynfirework.client.BetterDynFireworkClient;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;
import net.minecraft.client.MinecraftClient;

import java.util.*;

/**
 * 粒子延迟调度器
 * 用于管理需要延迟生成的粒子，确保粒子在正确的tick显示
 */
public class ParticleScheduler {

    /** 存储延迟粒子：Map<到期tick, List<粒子数据>> */
    private static final Map<Long, List<ParticleData>> scheduledParticles = new HashMap<>();
    
    /** 当前客户端tick计数 */
    private static long currentTick = 0;

    /**
     * 调度粒子到未来tick
     * 
     * @param data 粒子数据
     * @param delayTicks 延迟tick数（0=立即创建）
     */
    public static void schedule(ParticleData data, int delayTicks) {
        // 特殊处理：tickDelay=0 的粒子立即创建（避免调度bug）
        if (delayTicks == 0) {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client != null) {
                createParticle(client, data);
            }
        } else {
            long targetTick = currentTick + delayTicks;
            scheduledParticles.computeIfAbsent(targetTick, k -> new ArrayList<>()).add(data);
        }
    }

    /**
     * 客户端tick处理
     * 应在ClientTickEvents.END_CLIENT_TICK中调用
     * 
     * @param client Minecraft客户端实例
     */
    public static void tick(MinecraftClient client) {
        currentTick++;
        
        // 获取当前tick到期的粒子
        List<ParticleData> dueParticles = scheduledParticles.remove(currentTick);
        
        if (dueParticles != null && !dueParticles.isEmpty()) {
            // 生成所有到期的粒子
            for (ParticleData data : dueParticles) {
                createParticle(client, data);
            }
            
            BetterDynFireworkClient.LOGGER.debug(
                "Generated {} scheduled particles at tick {}", 
                dueParticles.size(), 
                currentTick
            );
        }
    }

    /**
     * 创建单个粒子
     * 
     * @param client Minecraft客户端实例
     * @param data 粒子数据
     */
    public static void createParticle(MinecraftClient client, ParticleData data) {
        if (client.world == null) {
            BetterDynFireworkClient.LOGGER.warn("Client world is null, cannot create scheduled particle");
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
            BetterDynFireworkClient.LOGGER.error("Error creating scheduled particle", e);
        }
    }

    /**
     * 重置调度器
     * 在世界切换或断开连接时调用
     */
    public static void reset() {
        scheduledParticles.clear();
        currentTick = 0;
        BetterDynFireworkClient.LOGGER.info("Particle scheduler reset");
    }

    /**
     * 获取当前待调度的粒子总数（用于调试）
     */
    public static int getPendingCount() {
        return scheduledParticles.values().stream()
            .mapToInt(List::size)
            .sum();
    }
}

