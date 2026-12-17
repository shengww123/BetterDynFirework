package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.particle.CustomGlowParticle;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.BetterDynFireworkClient;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;
import com.betterdynfirework.util.TrajectorySpaceSampler;
import com.betterdynfirework.util.TrajectorySpaceSampler.SampledPoint;
import com.betterdynfirework.util.TailFlickerGenerator;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Clustered Firework Generator
 * Port from Python: gui/lib/basic_fireworks.py::clustered_firework
 * 
 * Uses Fibonacci Sphere (Golden Spiral) algorithm for uniform direction distribution
 * with small random offsets for natural appearance.
 */
public class ClusteredFirework {
    // Physical constants (Updated based on testing: 2025-11-02)
    private static final double K = 3.0;   // Air resistance coefficient (tested: 3.0)
    private static final double M0 = 2.0;  // Shell mass for trajectory calculation (tested: 2.0)
    private static final double G = 9.8;   // Gravity acceleration
    private static final double VELOCITY_SCALE = 0.05;  // Velocity scaling factor
    
    // Explosion particle physics parameters (different from shell M0/K)
    // 微弱重力：使用较小的重力加速度以掩盖tick离散导致的位移偏差
    // 终端速度 = m*g/k = 0.2 * 0.325 / 3.0 = 0.0217 blocks/s = 0.001 blocks/tick
    private static final double PARTICLE_MASS = 0.2;
    private static final double PARTICLE_AIR_RESISTANCE = 3.0;
    private static final double PARTICLE_GRAVITY = 0.325;  // 微弱重力

    /**
     * Generate clustered firework effect
     * 
     * @param client Minecraft client instance
     * @param x X coordinate of firework center
     * @param y Y coordinate of firework center
     * @param z Z coordinate of firework center
     * @param startR Start color red (0-255)
     * @param startG Start color green (0-255)
     * @param startB Start color blue (0-255)
     * @param endR End color red (0-255)
     * @param endG End color green (0-255)
     * @param endB End color blue (0-255)
     * @param speed Initial speed
     * @param directionCount Number of directions on sphere (controls density)
     * @param trackCount Number of tracks per direction
     * @param spreadAngle Spread angle for each direction
     * @param duration Duration of trajectory in seconds
     * @param lifetime Particle lifetime in seconds (converted to ticks: 1 second = 20 ticks)
     * @param enableTailFlicker Enable tail flicker effect
     */
    public static void generate(
        MinecraftClient client,
        double x, double y, double z,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double speed,
        int directionCount,
        int trackCount,
        double spreadAngle,
        double duration,
        double lifetime,
        boolean enableTailFlicker
    ) {
        // Create Random instance with current time as seed for true randomness
        Random random = new Random(System.nanoTime());
        
        // Golden Angle for Fibonacci Sphere algorithm
        double goldenAngle = Math.PI * (3.0 - Math.sqrt(5.0));
        
        // Generate directions using Fibonacci Sphere algorithm
        for (int i = 0; i < directionCount; i++) {
            // Normalized y coordinate
            double yNorm = 1.0 - (i / (double)(directionCount - 1)) * 2.0;
            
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
            
            // Generate directional track
            generateDirectionalTrack(
                client, x, y, z,
                startR, startG, startB, endR, endG, endB,
                speed, hAngle, vAngle, spreadAngle, trackCount,
                duration, lifetime, enableTailFlicker
            );
        }
    }
    
    /**
     * Generate directional firework track
     * Inlined from Python: gui/lib/basic_fireworks.py::directional_firework
     */
    private static void generateDirectionalTrack(
        MinecraftClient client,
        double x, double y, double z,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double speed,
        double directionH,
        double directionV,
        double spreadAngle,
        int trackCount,
        double duration,
        double lifetime,
        boolean enableTailFlicker
    ) {
        // Create Random instance for track spread
        Random random = new Random(System.nanoTime());
        
        // Generate multiple tracks in the same direction with spread
        for (int t = 0; t < trackCount; t++) {
            // Random spread offset (Python: random.uniform(-spread_angle/2, spread_angle/2))
            double randomH = (random.nextDouble() * 2.0 - 1.0) * spreadAngle / 2.0;
            double randomV = (random.nextDouble() * 2.0 - 1.0) * spreadAngle / 2.0;
            
            double totalH = directionH + randomH;
            double totalV = directionV + randomV;
            
            // Convert to radians
            double hRad = Math.toRadians(totalH);
            double vRad = Math.toRadians(totalV);
            
            // Initial velocity vector (Python: vx0 = speed * cos(v_rad) * cos(h_rad))
            double vx0 = speed * Math.cos(vRad) * Math.cos(hRad);
            double vy0 = speed * Math.sin(vRad);
            double vz0 = speed * Math.cos(vRad) * Math.sin(hRad);
            
            // 使用空间采样替代时间采样，实现粒子密度均匀分布（不受速度影响）
            List<SampledPoint> sampledPoints = TrajectorySpaceSampler.generateSampledTrajectory(
                vx0, vy0, vz0, x, y, z, duration, K, M0, G
            );
            
            // lifetime参数单位：秒，需要转换为ticks（1秒=20ticks）
            int lifetimeTicks = (int)(lifetime * 20);
            
            // 为每个采样点生成粒子
            for (SampledPoint point : sampledPoints) {
                ParticleData particleData = new ParticleData(
                    point.x, point.y, point.z,
                    startR, startG, startB,
                    endR, endG, endB,
                    0.0, 0.0, 0.0,  // Static particles (Python: velocity = 0, 0, 0)
                    lifetimeTicks,  // 使用传入的lifetime参数
                    point.tickOffset,     // delay relative to current tick (matches Python's n_tick)
                    PARTICLE_MASS,  // 使用爆炸粒子质量
                    PARTICLE_AIR_RESISTANCE,   // 使用爆炸粒子空气阻力
                    PARTICLE_GRAVITY,   // 微弱重力
                    com.betterdynfirework.client.particle.ParticleType.NORMAL,  // 粒子类型
                    0.3,  // 粒子大小
                    0.0  // 【方案A】聚集烟花粒子trajectoryTime=0（从爆炸时刻开始）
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
                    t  // 使用track索引作为轨迹索引
                );
            }
        }
    }
    

}

