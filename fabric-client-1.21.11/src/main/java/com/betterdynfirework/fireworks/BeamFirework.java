package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;

/**
 * Beam Firework Generator - 直线束状发射氛围烟花
 * 
 * 特点：
 * - 粒子不受重力影响，悬浮在空中
 * - 从发射点朝指定方向发射
 * - 粒子有不同的初速度，填充整个束状空间
 * - 形成粗壮的束状效果
 */
public class BeamFirework {
    // 物理常量
    private static final double K = 2.5;      // 空气阻力系数（适中，平衡扩散距离和速度）
    private static final double M0 = 2.0;     // 质量
    private static final double G = 0.0;      // 无重力（关键！）
    
    // 粒子物理参数（使用普通粒子）
    private static final double PARTICLE_MASS = 2.0;
    private static final double PARTICLE_AIR_RESISTANCE = 2.5;  // 适中的空气阻力
    private static final double PARTICLE_GRAVITY = 0.0;  // 无重力
    
    // 随机数生成器（用于真随机）
    private static final java.util.Random RANDOM = new java.util.Random();
    
    /**
     * 生成直线束状烟花
     * 
     * @param client MinecraftClient实例
     * @param x, y, z 起始坐标
     * @param startR, startG, startB 起始颜色 (0-255)
     * @param endR, endG, endB 结束颜色 (0-255)
     * @param minSpeed 最小速度 (blocks/s)
     * @param maxSpeed 最大速度 (blocks/s)
     * @param horizontalAngle 水平角度（度，0=北，90=东）
     * @param verticalAngle 垂直角度（度，0=水平，90=垂直向上）
     * @param spreadAngle 扩散角度（度）
     * @param beamCount 束数量（现在表示总粒子数）
     * @param particlesPerBeam 每条束的粒子数量（已废弃，保持兼容性）
     * @param lifetime 粒子生命周期（秒）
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
        double spreadAngle,
        int beamCount,
        int particlesPerBeam,
        double lifetime
    ) {
        // 计算总粒子数
        int totalParticles = beamCount * particlesPerBeam;
        
        // 转换基础角度为弧度
        double baseRadHorizontal = Math.toRadians(horizontalAngle);
        double baseRadVertical = Math.toRadians(verticalAngle);
        double spreadRad = Math.toRadians(spreadAngle);
        
        // 生成totalParticles个随机分布的粒子
        for (int i = 0; i < totalParticles; i++) {
            // 随机速度（在minSpeed到maxSpeed之间均匀分布）
            double actualSpeed = minSpeed + RANDOM.nextDouble() * (maxSpeed - minSpeed);
            
            // 随机角度偏移（使用混合分布让边界更模糊）
            // 80%的粒子使用平方根分布（均匀填充圆锥内部）
            // 20%的粒子使用扩展分布（超出边界，制造模糊效果）
            double randomRadius;
            if (RANDOM.nextDouble() < 0.8) {
                // 主体粒子：平方根分布，均匀填充
                randomRadius = Math.sqrt(RANDOM.nextDouble()) * spreadRad;
            } else {
                // 边缘溢出粒子：使用1.0到1.5倍的spreadRad
                randomRadius = (1.0 + RANDOM.nextDouble() * 0.5) * spreadRad;
            }
            
            double randomTheta = RANDOM.nextDouble() * 2.0 * Math.PI;  // 0到2π
            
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
                (int)(lifetime * 20),           // 生命周期（转换为ticks）
                0,                              // 无延迟，立即生成
                PARTICLE_MASS,                  // 质量
                PARTICLE_AIR_RESISTANCE,        // 空气阻力
                PARTICLE_GRAVITY,               // 重力=0（悬浮）
                com.betterdynfirework.client.particle.ParticleType.CONSTANT_SIZE,  // 恒定大小粒子
                0.2,                            // 粒子大小（较小）
                0.0                             // trajectoryTime=0
            );
            
            // 调度粒子生成
            ParticleScheduler.schedule(particleData, 0);
        }
    }
    
    /**
     * 伪随机数生成器
     * 返回值范围：0.0 到 1.0
     * 
     * @param i 第一个种子参数
     * @param j 第二个种子参数
     * @param seed 随机种子
     * @return 伪随机数 (0.0 - 1.0)
     */
    private static double pseudoRandom(int i, int j, int seed) {
        long hash = ((long)i * 2654435761L + (long)j * 805459861L + (long)seed * 1597334677L);
        hash = hash ^ (hash >> 16);  // 混合高位和低位以获得更好的分布
        return (double)((hash & 0xFFFFFF)) / 16777216.0;  // 24位范围：0.0 到 1.0
    }
}
