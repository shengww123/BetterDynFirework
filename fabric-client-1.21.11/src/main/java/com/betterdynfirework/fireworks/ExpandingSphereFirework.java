package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.BetterDynFireworkClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;
import com.betterdynfirework.util.TailFlickerGenerator;

/**
 * Expanding Sphere Firework Generator
 * Port from Python: gui/lib/basic_fireworks.py::expanding_sphere_firework
 * 
 * Uses Fibonacci Sphere (Golden Spiral) algorithm for uniform particle distribution
 * All particles are generated at the SAME tick with radial velocity (NOT static)
 */
public class ExpandingSphereFirework {
    // 扩散球面粒子物理参数
    // 使用爆炸碎片参数（M0, K）+ 标准重力：扩散球面粒子有径向速度，需要标准重力产生自然的抛物线轨迹
    // 终端速度 = m*g/k = 2.0 * 9.8 / 3.0 = 6.53 blocks/s = 0.327 blocks/tick
    private static final double DEFAULT_MASS = 2.0;          // 质量 (kg) - 爆炸碎片质量M0
    private static final double DEFAULT_AIR_RESISTANCE = 3.0; // 空气阻力系数 (kg/s) - 爆炸碎片K
    private static final double DEFAULT_GRAVITY = 9.8;       // 重力加速度 (m/s²) - 标准重力
    
    /**
     * Generate expanding sphere firework effect
     * Python: add_velocity_firework_command() - particles have radial velocity
     * 
     * @param client Minecraft client instance
     * @param x X coordinate of sphere center
     * @param y Y coordinate of sphere center
     * @param z Z coordinate of sphere center
     * @param startR Start color red (0-255)
     * @param startG Start color green (0-255)
     * @param startB Start color blue (0-255)
     * @param endR End color red (0-255)
     * @param endG End color green (0-255)
     * @param endB End color blue (0-255)
     * @param radius Initial sphere radius
     * @param particleCount Number of particles on sphere
     * @param radialSpeed Radial expansion speed
     * @param lifetime Particle lifetime in seconds
     */
    public static void generate(
        MinecraftClient client,
        double x, double y, double z,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double radius,
        int particleCount,
        double radialSpeed,
        double lifetime,
        boolean enableTailFlicker
    ) {
        // Create Random instance for lifetime randomization
        java.util.Random random = new java.util.Random(System.nanoTime());
        
        // Golden Angle (Python: math.pi * (3.0 - math.sqrt(5.0)))
        double goldenAngle = Math.PI * (3.0 - Math.sqrt(5.0));
        
        // Generate particles using Fibonacci Sphere algorithm
        for (int i = 0; i < particleCount; i++) {
            // Normalized y coordinate (Python: 1.0 - (i / float(particle_count - 1)) * 2.0)
            double yNorm = 1.0 - (i / (double)(particleCount - 1)) * 2.0;
            
            // Circle radius at this height (Python: sqrt(1.0 - y_normalized * y_normalized))
            double radiusAtY = Math.sqrt(1.0 - yNorm * yNorm);
            
            // Rotation angle (Python: theta = i * golden_angle)
            double theta = i * goldenAngle;
            
            // x, z coordinates (Python: cos(theta) * radius_at_y, sin(theta) * radius_at_y)
            double xNorm = Math.cos(theta) * radiusAtY;
            double zNorm = Math.sin(theta) * radiusAtY;
            
            // Actual position (Python: x + x_normalized * radius)
            double px = x + xNorm * radius;
            double py = y + yNorm * radius;
            double pz = z + zNorm * radius;
            
            // Radial velocity (Python: radial_speed * normalized_direction)
            // IMPORTANT: Particles have velocity (not static like clustered firework)
            double vx = radialSpeed * xNorm;
            double vy = radialSpeed * yNorm;
            double vz = radialSpeed * zNorm;
            
            // Create particle immediately (all particles at same tick)
            // Python: add_velocity_firework_command() generates particles with velocity
            // 使用ConstantSizeParticle（恒定大小粒子）
            
            // Lifetime randomization for natural particle disappearance
            double randomLifetimeOffset = (random.nextDouble() * 2.0 - 1.0) * 0.5;  // ±0.5秒
            double actualLifetime = lifetime + randomLifetimeOffset;
            
            // 如果启用闪烁，粒子生命周期缩短为闪烁开始时间
            // 否则使用完整的lifetime
            int particleLifetimeTicks;
            if (enableTailFlicker) {
                // 闪烁开始时间：最后1秒，或者lifetime<2秒时从后半段开始
                double flickerStartTime = actualLifetime >= 2.0 ? (actualLifetime - 1.0) : (actualLifetime / 2.0);
                particleLifetimeTicks = (int)(flickerStartTime * 20);
            } else {
                particleLifetimeTicks = (int)(actualLifetime * 20);
            }
            
            var factory = BetterDynFireworkClient.getConstantSizeParticleFactory();
            if (factory != null) {
                var particle = factory.createParticle(
                    client.world, px, py, pz,
                    vx, vy, vz,  // Radial velocity (NOT zero!)
                    startR, startG, startB, endR, endG, endB,
                    particleLifetimeTicks,  // 使用计算后的生命周期
                    DEFAULT_MASS,
                    DEFAULT_AIR_RESISTANCE,
                    DEFAULT_GRAVITY,
                    0.2,  // size (与beam、spray保持一致)
                    enableTailFlicker  // 闪烁模式下禁用渐出
                );
                client.particleManager.addParticle(particle);
            }
            
            // 生成末尾闪烁粒子
            // 扩散球面的闪烁粒子从球面位置(px,py,pz)开始，带有径向速度(vx,vy,vz)
            if (enableTailFlicker) {
                // 计算闪烁开始时间：最后1秒，或者lifetime<2秒时从后半段开始
                double flickerStartTime = actualLifetime >= 2.0 ? (actualLifetime - 1.0) : (actualLifetime / 2.0);
                int flickerLifetimeTicks = 2;  // 0.1秒 = 2 ticks，实现真正的"闪烁"效果
                
                // 交替闪烁：奇数粒子在0, 0.2, 0.4...秒闪，偶数粒子在0.1, 0.3, 0.5...秒闪
                double phaseOffset = (i % 2) * 0.1;  // 0或0.1秒
                
                // 生成5个闪烁粒子（1秒内，每0.2秒一个）
                for (int flickerIdx = 0; flickerIdx < 5; flickerIdx++) {
                    double flickerTime = flickerStartTime + flickerIdx * 0.2 + phaseOffset;
                    
                    // 如果超过actualLifetime，停止生成
                    if (flickerTime >= actualLifetime) {
                        break;
                    }
                    
                    int tickOffset = (int)(flickerTime * 20);
                    
                    // 从球面位置和径向速度计算flickerTime时刻的位置
                    double totalTime = flickerTime;
                    double expFactor = Math.exp(-DEFAULT_AIR_RESISTANCE * totalTime / DEFAULT_MASS);
                    
                    // 速度（从径向速度vx, vy, vz计算）
                    double flickerVx = vx * expFactor;
                    double flickerVz = vz * expFactor;
                    double flickerVy = (vy + DEFAULT_MASS * DEFAULT_GRAVITY / DEFAULT_AIR_RESISTANCE) * expFactor 
                                      - DEFAULT_MASS * DEFAULT_GRAVITY / DEFAULT_AIR_RESISTANCE;
                    
                    // 位置（从球面位置px, py, pz计算）
                    double flickerX = px + (vx * DEFAULT_MASS / DEFAULT_AIR_RESISTANCE) * (1 - expFactor);
                    double flickerZ = pz + (vz * DEFAULT_MASS / DEFAULT_AIR_RESISTANCE) * (1 - expFactor);
                    double flickerY = py - (DEFAULT_MASS * DEFAULT_GRAVITY * totalTime / DEFAULT_AIR_RESISTANCE) 
                                     + (vy + DEFAULT_MASS * DEFAULT_GRAVITY / DEFAULT_AIR_RESISTANCE) 
                                     * (DEFAULT_MASS / DEFAULT_AIR_RESISTANCE) * (1 - expFactor);
                    
                    // 创建闪烁粒子（使用ConstantSizeParticle，末尾颜色）
                    ParticleData flickerData = new ParticleData(
                        flickerX, flickerY, flickerZ,
                        endR, endG, endB,  // 使用末尾颜色
                        endR, endG, endB,  // 使用末尾颜色
                        flickerVx, flickerVy, flickerVz,  // 继续运动
                        flickerLifetimeTicks,  // 0.1秒寿命
                        tickOffset,
                        DEFAULT_MASS,
                        DEFAULT_AIR_RESISTANCE,
                        DEFAULT_GRAVITY,
                        com.betterdynfirework.client.particle.ParticleType.CONSTANT_SIZE,
                        0.2,  // 粒子大小
                        0.0   // trajectoryTime
                    );
                    ParticleScheduler.schedule(flickerData, tickOffset);
                }
            }
        }
    }
}


