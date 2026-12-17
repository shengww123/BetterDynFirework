package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.BetterDynFireworkClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;
import com.betterdynfirework.util.TrajectorySpaceSampler;
import com.betterdynfirework.util.TrajectorySpaceSampler.SampledPoint;
import com.betterdynfirework.util.TailFlickerGenerator;

import java.util.List;
import java.util.Random;

/**
 * Single Layer Firework Generator
 * Port from Python: gui/lib/basic_fireworks.py::basic_single_layer_firework
 * 
 * Uses Fibonacci Sphere (Golden Spiral) algorithm for uniform particle distribution
 * Key differences from ClusteredFirework:
 * - M0 = 0.5 (different mass, stronger air resistance effect)
 * - Speed randomization: speed ± speed/12
 * - No trackCount parameter (single trajectory per direction)
 */
public class SingleLayerFirework {
    // Physical constants (Updated based on testing: 2025-11-02)
    private static final double K = 3.0;    // Air resistance coefficient (tested: 3.0)
    private static final double M0 = 2.0;   // Shell mass for trajectory calculation (tested: 2.0)
    private static final double G = 9.8;    // Gravity acceleration
    private static final double VELOCITY_SCALE = 0.05;  // Velocity scaling factor
    
    // Explosion particle physics parameters (different from shell M0/K)
    // 微弱重力：使用较小的重力加速度以掩盖tick离散导致的位移偏差
    // 终端速度 = m*g/k = 0.2 * 0.325 / 3.0 = 0.0217 blocks/s = 0.001 blocks/tick
    private static final double PARTICLE_MASS = 0.2;
    private static final double PARTICLE_AIR_RESISTANCE = 3.0;
    private static final double PARTICLE_GRAVITY = 0.325;  // 微弱重力
    
    /**
     * Generate single layer firework effect using Fibonacci Sphere algorithm
     * 
     * @param particleCount Number of particles on sphere
     * @param randomOffsetStrength 随机偏移强度（0表示无偏移，推荐0.3）
     * @return 所有轨迹的实际终止坐标列表
     */
    public static java.util.List<double[]> generate(
        MinecraftClient client,
        double x, double y, double z,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double speed,
        int particleCount,
        double duration,
        double lifetime,
        boolean enableTailFlicker,
        double randomOffsetStrength
    ) {
        java.util.List<double[]> endPositions = new java.util.ArrayList<>();
        
        // 【性能调试】输出轨迹数量
        com.betterdynfirework.client.BetterDynFireworkClient.LOGGER.info(
            "SingleLayerFirework: Generating {} trajectories using Fibonacci Sphere", 
            particleCount
        );
        
        // Create Random instance with current time as seed for true randomness
        Random random = new Random(System.nanoTime());
        
        // Golden Angle for Fibonacci Sphere algorithm
        double goldenAngle = Math.PI * (3.0 - Math.sqrt(5.0));
        
        // Generate directions using Fibonacci Sphere algorithm
        for (int i = 0; i < particleCount; i++) {
            // Normalized y coordinate
            double yNorm = 1.0 - (i / (double)(particleCount - 1)) * 2.0;
            
            // Circle radius at this height
            double radiusAtY = Math.sqrt(1.0 - yNorm * yNorm);
            
            // Rotation angle
            double theta = i * goldenAngle;
            
            // x, z coordinates
            double xNorm = Math.cos(theta) * radiusAtY;
            double zNorm = Math.sin(theta) * radiusAtY;
            
            // Add small random offset for natural appearance (10% offset)
            double offsetScale = 0.1;
            xNorm += (random.nextDouble() * 2.0 - 1.0) * offsetScale;
            yNorm += (random.nextDouble() * 2.0 - 1.0) * offsetScale;
            zNorm += (random.nextDouble() * 2.0 - 1.0) * offsetScale;
            
            // Re-normalize to maintain unit sphere
            double length = Math.sqrt(xNorm * xNorm + yNorm * yNorm + zNorm * zNorm);
            xNorm /= length;
            yNorm /= length;
            zNorm /= length;
            
            // Convert to angles (degrees)
            double hAngle = Math.toDegrees(Math.atan2(zNorm, xNorm));
            double vAngle = Math.toDegrees(Math.asin(yNorm));
            
            // Speed randomization (Python: speed + random.uniform(-speed/12, speed/12))
            double speedRandom = (random.nextDouble() * 2.0 - 1.0) * speed / 12.0;
            double actualSpeed = speed + speedRandom;
            
            // Duration randomization for natural trajectory disappearance
            double randomDurationOffset = (random.nextDouble() * 2.0 - 1.0) * 0.5;  // ±0.5秒
            double actualDuration = duration + randomDurationOffset;
            
            // Generate trajectory with randomized speed and duration
            double[] endPos = generateTrajectory(
                client, x, y, z,
                startR, startG, startB, endR, endG, endB,
                actualSpeed, hAngle, vAngle,
                actualDuration, lifetime, enableTailFlicker,
                i,  // 传入轨迹索引
                randomOffsetStrength  // 传入随机偏移强度
            );
            endPositions.add(endPos);  // 收集终点坐标
        }
        
        return endPositions;
    }
    
    /**
     * 向后兼容的重载方法（默认无随机偏移）
     */
    public static void generate(
        MinecraftClient client,
        double x, double y, double z,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double speed,
        int particleCount,
        double duration,
        double lifetime,
        boolean enableTailFlicker
    ) {
        generate(client, x, y, z, startR, startG, startB, endR, endG, endB,
                speed, particleCount, duration, lifetime,
                enableTailFlicker, 0.0);  // 默认无随机偏移
    }
    
    /**
     * Generate single trajectory (no spread, direct implementation)
     * 
     * @return 实际终止坐标 [x, y, z]
     */
    private static double[] generateTrajectory(
        MinecraftClient client,
        double x, double y, double z,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double speed,
        double directionH,
        double directionV,
        double duration,
        double lifetime,
        boolean enableTailFlicker,
        int trajectoryIndex,
        double randomOffsetStrength
    ) {
        // Convert to radians
        double hRad = Math.toRadians(directionH);
        double vRad = Math.toRadians(directionV);
        
        // Initial velocity vector
        double vx0 = speed * Math.cos(vRad) * Math.cos(hRad);
        double vy0 = speed * Math.sin(vRad);
        double vz0 = speed * Math.cos(vRad) * Math.sin(hRad);
        
        // 使用空间采样替代时间采样，实现粒子密度均匀分布（不受速度影响）
        // 【测试】临时禁用随机偏移，完全恢复原始轨迹
        List<SampledPoint> sampledPoints = TrajectorySpaceSampler.generateSampledTrajectory(
            vx0, vy0, vz0, x, y, z, duration, K, M0, G
        );
        
        // 计算轨迹终点的位置和速度（使用物理公式）
        double expFactor = Math.exp(-K * duration / M0);
        double actualEndVx = vx0 * expFactor;
        double actualEndVz = vz0 * expFactor;
        double actualEndVy = (vy0 + M0 * G / K) * expFactor - M0 * G / K;
        
        double actualEndX = x + (vx0 * M0 / K) * (1 - expFactor);
        double actualEndZ = z + (vz0 * M0 / K) * (1 - expFactor);
        double actualEndY = y - (M0 * G * duration / K) + (vy0 + M0 * G / K) * (M0 / K) * (1 - expFactor);
        
        TrajectorySpaceSampler.TrajectoryResult result = new TrajectorySpaceSampler.TrajectoryResult(
            sampledPoints, actualEndX, actualEndY, actualEndZ, actualEndVx, actualEndVy, actualEndVz
        );
        
        // 【性能调试】输出粒子数量（仅第一条轨迹）
        if (trajectoryIndex == 0) {
            com.betterdynfirework.client.BetterDynFireworkClient.LOGGER.info(
                "SingleLayerFirework: First trajectory has {} particles", 
                sampledPoints.size()
            );
        }
        
        // lifetime参数单位：秒，需要转换为ticks（1秒=20ticks）
        int lifetimeTicks = (int)(lifetime * 20);
        
        // 为每个采样点生成粒子
        for (SampledPoint point : sampledPoints) {
            ParticleData particleData = new ParticleData(
                point.x, point.y, point.z,
                startR, startG, startB,
                endR, endG, endB,
                0.0, 0.0, 0.0,  // Static particles
                lifetimeTicks,  // 使用传入的lifetime参数
                point.tickOffset,
                PARTICLE_MASS,  // 使用爆炸粒子质量
                PARTICLE_AIR_RESISTANCE,   // 使用爆炸粒子空气阻力
                PARTICLE_GRAVITY,  // 使用微弱重力（避免线段化）
                com.betterdynfirework.client.particle.ParticleType.NORMAL,  // 粒子类型
                0.3,  // 粒子大小
                0.0  // trajectoryTime=0（简单实现）
            );
            ParticleScheduler.schedule(particleData, point.tickOffset);
        }
        
        // 生成末尾闪烁粒子
        if (enableTailFlicker) {
            TailFlickerGenerator.generateFlickerParticles(
                vx0, vy0, vz0, x, y, z, duration,
                K, M0, G,  // 使用轨迹计算的物理参数（k, m, g顺序）
                startR, startG, startB, endR, endG, endB,
                0.2,  // 粒子大小
                trajectoryIndex  // 传入轨迹索引，用于交替闪烁
            );
        }
        
        // 返回实际终止坐标
        return new double[] {result.actualEndX, result.actualEndY, result.actualEndZ};
    }
    

}


