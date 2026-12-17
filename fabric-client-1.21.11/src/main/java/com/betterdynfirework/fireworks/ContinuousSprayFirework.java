package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;

/**
 * Continuous Spray Firework Generator - 持续喷射氛围烟花
 * 
 * 特点：
 * - 在指定时间内持续从发射点喷射粒子
 * - 每个tick生成一批新粒子
 * - 粒子朝指定方向范围内随机喷射
 * - 类似舞台火花喷射效果
 * - 与BeamFirework的区别：粒子分散在不同时间发射，而非同时发射
 */
public class ContinuousSprayFirework {
    // 物理常量
    private static final double K = 2.5;      // 空气阻力系数
    private static final double M0 = 2.0;     // 质量
    private static final double G = 0.0;      // 无重力（参考BeamFirework）
    
    // 粒子物理参数
    private static final double PARTICLE_MASS = 2.0;
    private static final double PARTICLE_AIR_RESISTANCE = 2.5;
    private static final double PARTICLE_GRAVITY = 0.0;  // 无重力
    
    // 随机数生成器
    private static final java.util.Random RANDOM = new java.util.Random();
    
    /**
     * 生成持续喷射烟花
     * 
     * @param client MinecraftClient实例
     * @param x, y, z 发射点坐标
     * @param startR, startG, startB 起始颜色 (0-255)
     * @param endR, endG, endB 结束颜色 (0-255)
     * @param minSpeed 最小速度 (blocks/s)
     * @param maxSpeed 最大速度 (blocks/s)
     * @param horizontalAngle 水平角度（度，0=北，90=东）
     * @param verticalAngle 垂直角度（度，0=水平，90=垂直向上）
     * @param coneAngle 圆锥角度（度，喷射范围）
     * @param sprayDuration 喷射持续时间（ticks）
     * @param particlesPerTick 每tick生成的粒子数
     * @param particleLifetime 单个粒子生命周期（ticks）
     */
    public static void generate(
        MinecraftClient client,
        double x, double y, double z,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double minSpeed,
        double maxSpeed,
        double horizontalAngle,
        double verticalAngle,
        double coneAngle,
        int sprayDuration,
        int particlesPerTick,
        int particleLifetime
    ) {
        // 转换基础角度为弧度
        double baseRadHorizontal = Math.toRadians(horizontalAngle);
        double baseRadVertical = Math.toRadians(verticalAngle);
        double coneRad = Math.toRadians(coneAngle);
        
        // 外层循环：遍历每个tick
        for (int tick = 0; tick < sprayDuration; tick++) {
            // 内层循环：每个tick生成particlesPerTick个粒子
            for (int p = 0; p < particlesPerTick; p++) {
                // 随机速度（在minSpeed到maxSpeed之间均匀分布）
                double actualSpeed = minSpeed + RANDOM.nextDouble() * (maxSpeed - minSpeed);
                
                // 随机角度偏移（在圆锥范围内）
                // 使用平方根分布实现均匀填充
                double randomRadius = Math.sqrt(RANDOM.nextDouble()) * coneRad;
                double randomTheta = RANDOM.nextDouble() * 2.0 * Math.PI;
                
                // 将随机偏移转换为水平和垂直角度偏移
                double horizontalOffset = randomRadius * Math.cos(randomTheta);
                double verticalOffset = randomRadius * Math.sin(randomTheta);
                
                // 计算最终角度
                double finalRadHorizontal = baseRadHorizontal + horizontalOffset;
                double finalRadVertical = baseRadVertical + verticalOffset;
                
                // 计算初速度向量
                double vx0 = actualSpeed * Math.cos(finalRadVertical) * Math.cos(finalRadHorizontal);
                double vy0 = actualSpeed * Math.sin(finalRadVertical);
                double vz0 = actualSpeed * Math.cos(finalRadVertical) * Math.sin(finalRadHorizontal);
                
                // 生成单个粒子（使用恒定大小粒子）
                ParticleData particleData = new ParticleData(
                    x, y, z,                        // 起始位置
                    startR, startG, startB,         // 起始颜色
                    endR, endG, endB,               // 结束颜色
                    vx0, vy0, vz0,                  // 初速度（随机）
                    particleLifetime,               // 生命周期（ticks）
                    tick,                           // 延迟时间（当前tick）
                    PARTICLE_MASS,                  // 质量
                    PARTICLE_AIR_RESISTANCE,        // 空气阻力
                    PARTICLE_GRAVITY,               // 重力（启用）
                    com.betterdynfirework.client.particle.ParticleType.CONSTANT_SIZE,  // 恒定大小粒子
                    0.2,                            // 粒子大小
                    0.0                             // trajectoryTime=0
                );
                
                // 调度粒子生成（延迟tick个tick）
                ParticleScheduler.schedule(particleData, tick);
            }
        }
    }
}
