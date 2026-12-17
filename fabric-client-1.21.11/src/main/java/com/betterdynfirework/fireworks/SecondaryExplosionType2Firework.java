package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.particle.ParticleScheduler;

import java.util.List;
import java.util.Random;

/**
 * Secondary Explosion Type 2 Firework
 * 二次爆炸ii烟花（singlelayer + singlelayer）
 * 
 * 组成：
 * - 主烟花：singlelayer（可自定义所有参数）
 * - 二次爆炸：轨迹末尾小型singlelayer（可自定义所有参数）
 * 
 * 技术要求：
 * - 主烟花和二次爆炸都清晰可见
 * - 颜色搭配协调
 * - 时机同步准确
 */
public class SecondaryExplosionType2Firework {
    
    /**
     * Generate secondary explosion type 2 firework
     */
    public static void generate(
        MinecraftClient client,
        double mainX, double mainY, double mainZ,
        int mainStartR, int mainStartG, int mainStartB,
        int mainEndR, int mainEndG, int mainEndB,
        double mainSpeed,
        int mainParticleCount,
        double mainDuration,
        double mainLifetime,
        boolean mainEnableTailFlicker,
        int secondaryStartR, int secondaryStartG, int secondaryStartB,
        int secondaryEndR, int secondaryEndG, int secondaryEndB,
        double secondarySpeed,
        int secondaryParticleCount,
        double secondaryDuration,
        double secondaryLifetime
    ) {
        // 1. 生成主烟花（singlelayer），收集所有轨迹终点
        List<double[]> endPositions = SingleLayerFirework.generate(
            client, mainX, mainY, mainZ,
            mainStartR, mainStartG, mainStartB,
            mainEndR, mainEndG, mainEndB,
            mainSpeed,
            mainParticleCount,
            mainDuration,
            mainLifetime,
            mainEnableTailFlicker,
            0.3  // 随机偏移强度
        );
        
        // 2. 在每个轨迹终点生成小型singlelayer
        int baseDelayTicks = (int)(mainDuration * 20);  // 主烟花结束时刻
        
        // 为每个二次爆炸添加随机时间延迟（±0.2s = ±4 ticks）
        Random delayRandom = new Random();
        
        for (double[] endPos : endPositions) {
            // 随机延迟：-4 到 +4 ticks
            int randomDelay = delayRandom.nextInt(9) - 4;  // -4, -3, -2, -1, 0, 1, 2, 3, 4
            int actualDelay = baseDelayTicks + randomDelay;
            
            // 使用全局种子计数器确保每次形状不同
            long globalSeed = com.betterdynfirework.util.GlobalRandomSeed.next();
            
            generateSecondaryExplosion(
                client,
                endPos[0], endPos[1], endPos[2],  // 使用实际终止坐标
                secondaryStartR, secondaryStartG, secondaryStartB,
                secondaryEndR, secondaryEndG, secondaryEndB,
                secondarySpeed,
                secondaryParticleCount,
                secondaryDuration,
                secondaryLifetime,
                actualDelay,
                globalSeed
            );
        }
    }
    
    /**
     * Generate secondary explosion at specified position
     * 生成小型singlelayer的所有轨迹粒子，使用ParticleScheduler延迟
     */
    private static void generateSecondaryExplosion(
        MinecraftClient client,
        double x, double y, double z,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double speed,
        int particleCount,
        double duration,
        double lifetime,
        int delayTicks,
        long globalSeed
    ) {
        // 物理参数
        final double K = 3.0;
        final double M0 = 2.0;
        final double G = 9.8;
        
        // 使用全局种子创建Random实例，确保每次形状不同
        Random random = new Random(globalSeed);
        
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
            
            // Speed randomization
            double speedRandom = (random.nextDouble() * 2.0 - 1.0) * speed / 12.0;
            double actualSpeed = speed + speedRandom;
            
            // Convert to radians
            double hRad = Math.toRadians(hAngle);
            double vRad = Math.toRadians(vAngle);
            
            // Initial velocity vector
            double vx0 = actualSpeed * Math.cos(vRad) * Math.cos(hRad);
            double vy0 = actualSpeed * Math.sin(vRad);
            double vz0 = actualSpeed * Math.cos(vRad) * Math.sin(hRad);
            
            // Generate sampled trajectory
            var sampledPoints = com.betterdynfirework.util.TrajectorySpaceSampler.generateSampledTrajectory(
                vx0, vy0, vz0, x, y, z, duration, K, M0, G
            );
            
            // Create particles for each sampled point
            int lifetimeTicks = (int)(lifetime * 20);
            for (var point : sampledPoints) {
                var particleData = new com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData(
                    point.x, point.y, point.z,
                    startR, startG, startB,
                    endR, endG, endB,
                    0.0, 0.0, 0.0,  // Static particles
                    lifetimeTicks,
                    delayTicks + point.tickOffset,  // Base delay + trajectory offset
                    M0, K, G,
                    com.betterdynfirework.client.particle.ParticleType.NORMAL,
                    0.3,
                    0.0  // trajectoryTime=0
                );
                
                ParticleScheduler.schedule(particleData, delayTicks + point.tickOffset);
            }
        }
    }
}
