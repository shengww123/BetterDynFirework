package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;
import com.betterdynfirework.util.TrajectorySpaceSampler;
import com.betterdynfirework.util.TrajectorySpaceSampler.SampledPoint;
import com.betterdynfirework.util.TailFlickerGenerator;

import java.util.List;
import java.util.Random;

/**
 * Directional Firework Generator
 * Port from Python: gui/lib/basic_fireworks.py::directional_firework
 * 
 * Creates directional firework trails with specified angle and spread
 * Particles are STATIC (velocity = 0), Python calculates physics trajectory
 */
public class DirectionalFirework {
    // Physical constants (Updated based on testing: 2025-11-02)
    private static final double K = 3.0;   // Air resistance coefficient (tested: 3.0)
    private static final double M0 = 2.0;  // Shell mass for trajectory calculation (tested: 2.0)
    private static final double G = 9.8;   // Gravity
    
    // Explosion particle physics parameters (different from shell M0/K)
    // 微弱重力：使用较小的重力加速度以掩盖tick离散导致的位移偏差
    // 终端速度 = m*g/k = 0.2 * 0.325 / 3.0 = 0.0217 blocks/s = 0.001 blocks/tick
    private static final double PARTICLE_MASS = 0.2;
    private static final double PARTICLE_AIR_RESISTANCE = 3.0;
    private static final double PARTICLE_GRAVITY = 0.325;  // 微弱重力
    
    /**
     * Generate directional firework effect
     * Python: directional_firework(tick, x, y, z, start_color, end_color, speed,
     *                               direction_horizontal_angle, direction_vertical_angle,
     *                               spread_angle, track_count, duration, lifetime)
     */
    public static void generate(
        MinecraftClient client,
        double x, double y, double z,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double speed,
        double directionHorizontalAngle,
        double directionVerticalAngle,
        double spreadAngle,
        int trackCount,
        double duration,
        double lifetime,
        boolean enableTailFlicker
    ) {
        // Create Random instance with current time as seed for true randomness
        Random random = new Random(System.nanoTime());
        
        // Outer loop: generate track_count trajectories (Python: for i in range(track_count))
        for (int trackIdx = 0; trackIdx < trackCount; trackIdx++) {
            // Random angle offset (Python: random.uniform(-spread_angle/2, spread_angle/2))
            double randomHorizontal = (random.nextDouble() * 2.0 - 1.0) * spreadAngle / 2.0;
            double randomVertical = (random.nextDouble() * 2.0 - 1.0) * spreadAngle / 2.0;
            
            // Total angles
            double totalHorizontal = directionHorizontalAngle + randomHorizontal;
            double totalVertical = directionVerticalAngle + randomVertical;
            
            // Convert to radians
            double radHorizontal = Math.toRadians(totalHorizontal);
            double radVertical = Math.toRadians(totalVertical);
            
            // Initial velocity vector (Python lines 154-156)
            double vx0 = speed * Math.cos(radVertical) * Math.cos(radHorizontal);
            double vy0 = speed * Math.sin(radVertical);
            double vz0 = speed * Math.cos(radVertical) * Math.sin(radHorizontal);
            
            // Duration randomization for natural trajectory disappearance
            double randomDurationOffset = (random.nextDouble() * 2.0 - 1.0) * 0.5;  // ±0.5秒
            double actualDuration = duration + randomDurationOffset;
            
            // 使用空间采样替代时间采样，实现粒子密度均匀分布（不受速度影响）
            List<SampledPoint> sampledPoints = TrajectorySpaceSampler.generateSampledTrajectory(
                vx0, vy0, vz0, x, y, z, actualDuration, K, M0, G
            );
            
            // 为每个采样点生成粒子
            for (SampledPoint point : sampledPoints) {
                ParticleData particleData = new ParticleData(
                    point.x, point.y, point.z,
                    startR, startG, startB,
                    endR, endG, endB,
                    0.0, 0.0, 0.0,  // STATIC particle (velocity = 0)
                    (int)(lifetime * 20),  // Convert seconds to ticks
                    point.tickOffset,
                    PARTICLE_MASS,  // 使用爆炸粒子质量
                    PARTICLE_AIR_RESISTANCE,   // 使用爆炸粒子空气阻力
                    PARTICLE_GRAVITY,   // 微弱重力
                    com.betterdynfirework.client.particle.ParticleType.NORMAL,  // 粒子类型
                    0.3,  // 粒子大小
                    0.0  // 【方案A】定向烟花粒子trajectoryTime=0（从爆炸时刻开始）
                );
                ParticleScheduler.schedule(particleData, point.tickOffset);
            }
            
            // 生成末尾闪烁粒子
            if (enableTailFlicker) {
                TailFlickerGenerator.generateFlickerParticles(
                    vx0, vy0, vz0, x, y, z, duration,
                    K, M0, G,  // 使用轨迹计算的物理参数（与SingleLayer一致）
                    startR, startG, startB, endR, endG, endB,
                    0.2,  // 粒子大小
                    trackIdx  // 使用track索引作为轨迹索引
                );
            }
        }
    }
    

}




