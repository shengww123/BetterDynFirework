package com.betterdynfirework.util;

import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;
import com.betterdynfirework.util.TrajectorySpaceSampler.TrajectoryPoint;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Tail Flicker Generator - 末尾闪烁粒子生成器
 * 
 * 用于在烟花轨迹末尾生成闪烁效果：
 * - 闪烁周期：0.1秒（亮0.05秒，灭0.05秒）
 * - 闪烁持续时间：1秒（共10个粒子）
 * - 每个轨迹生成1个闪烁粒子序列
 * 
 * 支持两种模式：
 * 1. 解析解模式：用于大部分烟花（SingleLayer, Clustered等）
 * 2. 数值解模式：用于expanding_sphere（使用迭代物理）
 */
public class TailFlickerGenerator {
    
    // ========== 闪烁频率控制参数（全局可调）==========
    // 提示：修改FLICKER_PERIOD可调整闪烁速度，其他参数会自动计算
    // 当前设置：0.1秒周期 = 10Hz频率（2倍于原始0.2秒）
    private static final double FLICKER_PERIOD = 0.1;      // 闪烁周期（秒）- 控制闪烁速度的主参数
    private static final double FLICKER_DURATION = 1.0;    // 闪烁持续时间（秒）
    private static final double FLICKER_LIFETIME = FLICKER_PERIOD / 2.0;  // 单个粒子寿命（秒）- 周期的一半
    private static final int FLICKER_COUNT = (int)(FLICKER_DURATION / FLICKER_PERIOD);  // 闪烁粒子数量（自动计算）
    
    /**
     * 为单个轨迹生成末尾闪烁粒子（解析解模式）
     * 
     * 用于：SingleLayer, DoubleLayer, Clustered, Directional等
     * 
     * 实现原理：
     * 1. 使用TrajectorySpaceSampler预模拟完整轨迹
     * 2. 获取duration时刻的位置和速度
     * 3. 从该时刻开始，每0.1秒生成一个粒子
     * 4. 每个粒子继续模拟爆炸轨迹的物理运动
     * 5. 交替闪烁：奇数轨迹在0-0.05s闪，偶数轨迹在0.05-0.1s闪
     * 
     * @param vx0, vy0, vz0 初始速度 (blocks/s)
     * @param x0, y0, z0 起始位置 (blocks)
     * @param duration 轨迹持续时间 (s)
     * @param k 空气阻力系数 (kg/s)
     * @param m 质量 (kg)
     * @param g 重力加速度 (m/s²)
     * @param startR, startG, startB 起始颜色 (0-255)
     * @param endR, endG, endB 结束颜色 (0-255)
     * @param size 粒子大小
     * @param trajectoryIndex 轨迹索引（用于交替闪烁）
     */
    public static void generateFlickerParticles(
        double vx0, double vy0, double vz0,
        double x0, double y0, double z0,
        double duration,
        double k, double m, double g,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double size,
        int trajectoryIndex
    ) {
        // 在轨迹最后1秒内闪烁（从duration-1秒开始）
        double flickerStartTime = Math.max(0, duration - FLICKER_DURATION);  // 确保不小于0
        int flickerLifetimeTicks = (int)(FLICKER_LIFETIME * 20);  // 1 tick (0.05秒)
        
        // 交替闪烁：奇数轨迹在0, 0.1, 0.2...秒闪，偶数轨迹在0.05, 0.15, 0.25...秒闪
        double phaseOffset = (trajectoryIndex % 2) * (FLICKER_PERIOD / 2.0);  // 0或周期的一半
        
        for (int i = 0; i < FLICKER_COUNT; i++) {
            // 计算实际的闪烁时刻（加上相位偏移）
            double flickerTime = flickerStartTime + i * FLICKER_PERIOD + phaseOffset;
            
            // 如果超过duration，停止生成
            if (flickerTime > duration) {
                break;
            }
            
            int tickOffset = (int)(flickerTime * 20);
            
            // 从初始状态计算到 flickerTime 时刻
            double totalTime = flickerTime;
            double expFactor = Math.exp(-k * totalTime / m);
            
            // 速度（从初始速度vx0, vy0, vz0计算）
            double vx = vx0 * expFactor;
            double vz = vz0 * expFactor;
            double vy = (vy0 + m * g / k) * expFactor - m * g / k;
            
            // 位置（从初始位置x0, y0, z0计算）
            double x = x0 + (vx0 * m / k) * (1 - expFactor);
            double z = z0 + (vz0 * m / k) * (1 - expFactor);
            double y = y0 - (m * g * totalTime / k) + (vy0 + m * g / k) * (m / k) * (1 - expFactor);
            
            // 创建闪烁粒子（使用恒定大小粒子类型，带泛光效果）
            ParticleData flickerData = new ParticleData(
                x, y, z,
                startR, startG, startB,  // 使用轨迹颜色
                endR, endG, endB,
                vx, vy, vz,  // 继续运动
                flickerLifetimeTicks,  // 存活0.1秒
                tickOffset,
                m, k, g,
                com.betterdynfirework.client.particle.ParticleType.CONSTANT_SIZE,  // 使用恒定大小粒子（带泛光）
                size,
                totalTime  // 【方案A】闪烁粒子的trajectoryTime = 轨迹总时间
            );
            
            ParticleScheduler.schedule(flickerData, tickOffset);
        }
    }
    
    /**
     * 为expanding_sphere生成末尾闪烁粒子（数值解模式）
     * 
     * 用于：ExpandingSphereFirework
     * 
     * 实现原理：
     * 1. 从粒子的lifetime时刻开始
     * 2. 使用数值解继续模拟1秒的运动
     * 3. 每0.2秒记录位置和速度，生成闪烁粒子
     * 4. 交替闪烁：奇数粒子在0, 0.2, 0.4...秒闪，偶数粒子在0.1, 0.3, 0.5...秒闪
     * 
     * @param px, py, pz 粒子初始位置 (blocks)
     * @param vx, vy, vz 粒子初始速度 (blocks/s)
     * @param particleLifetime 粒子寿命 (s)
     * @param m 质量 (kg)
     * @param k 空气阻力系数 (kg/s)
     * @param g 重力加速度 (m/s²)
     * @param startR, startG, startB 起始颜色 (0-255)
     * @param endR, endG, endB 结束颜色 (0-255)
     * @param size 粒子大小
     * @param particleIndex 粒子索引（用于交替闪烁）
     */
    public static void generateFlickerParticlesNumerical(
        double px, double py, double pz,
        double vx, double vy, double vz,
        double particleLifetime,
        double m, double k, double g,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double size,
        int particleIndex
    ) {
        // 闪烁在轨迹存在的最后1秒内（与其他烟花一致）
        // 闪烁开始时间 = max(0, particleLifetime - 1.0)
        double flickerStartTime = Math.max(0, particleLifetime - FLICKER_DURATION);
        int flickerLifetimeTicks = (int)(FLICKER_LIFETIME * 20);  // 1 tick (0.05秒)
        
        // 记录每个闪烁粒子的状态
        double[] flickerTimes = new double[FLICKER_COUNT];
        double[] flickerX = new double[FLICKER_COUNT];
        double[] flickerY = new double[FLICKER_COUNT];
        double[] flickerZ = new double[FLICKER_COUNT];
        double[] flickerVx = new double[FLICKER_COUNT];
        double[] flickerVy = new double[FLICKER_COUNT];
        double[] flickerVz = new double[FLICKER_COUNT];
        
        // 【关键修复】使用数值积分模拟CustomGlowParticle的位置计算
        // CustomGlowParticle每tick计算velocity，然后累积到位置
        // 我们需要模拟这个过程，而不是使用解析解
        int nextFlickerIndex = 0;
        
        // 交替闪烁：奇数粒子在0, 0.1, 0.2...秒闪，偶数粒子在0.05, 0.15, 0.25...秒闪
        double phaseOffset = (particleIndex % 2) * (FLICKER_PERIOD / 2.0);  // 0或周期的一半
        
        double vTerminal = -m * g / k;
        
        for (int i = 0; i < FLICKER_COUNT; i++) {
            // 计算闪烁时刻（从初始位置开始的绝对时间）
            double flickerTime = flickerStartTime + i * FLICKER_PERIOD + phaseOffset;
            
            // 如果超过particleLifetime，停止生成
            if (flickerTime > particleLifetime) {
                break;
            }
            
            // 【数值积分】模拟CustomGlowParticle的tick过程
            // 从t=0开始，每tick计算velocity并累积到位置
            double currentX = px;
            double currentY = py;
            double currentZ = pz;
            double currentVx = vx;
            double currentVy = vy;
            double currentVz = vz;
            
            int totalTicks = (int)(flickerTime * 20);  // 总tick数
            
            for (int tick = 0; tick < totalTicks; tick++) {
                // 计算当前时刻（秒）
                double t = tick / 20.0;
                
                // 计算指数衰减因子
                double expFactor = Math.exp(-k * t / m);
                
                // 计算当前速度（blocks/s）
                double vx_blocksPerSec = vx * expFactor;
                double vz_blocksPerSec = vz * expFactor;
                double vy_blocksPerSec = (vy + m * g / k) * expFactor - m * g / k;
                
                // 转换为Minecraft单位（blocks/tick）
                double velocityX = vx_blocksPerSec / 20.0;
                double velocityY = vy_blocksPerSec / 20.0;
                double velocityZ = vz_blocksPerSec / 20.0;
                
                // 累积到位置（模拟super.tick()的移动）
                currentX += velocityX;
                currentY += velocityY;
                currentZ += velocityZ;
            }
            
            // 计算最终速度（用于闪烁粒子的初始速度）
            double expFactor = Math.exp(-k * flickerTime / m);
            currentVx = vx * expFactor;
            currentVz = vz * expFactor;
            currentVy = (vy - vTerminal) * expFactor + vTerminal;
            
            // 记录状态
            flickerTimes[nextFlickerIndex] = flickerTime;
            flickerX[nextFlickerIndex] = currentX;
            flickerY[nextFlickerIndex] = currentY;
            flickerZ[nextFlickerIndex] = currentZ;
            flickerVx[nextFlickerIndex] = currentVx;
            flickerVy[nextFlickerIndex] = currentVy;
            flickerVz[nextFlickerIndex] = currentVz;
            nextFlickerIndex++;
        }
        
        // 生成闪烁粒子
        for (int i = 0; i < nextFlickerIndex; i++) {
            int tickOffset = (int)(flickerTimes[i] * 20);
            
            // 【关键修复】闪烁粒子应该从flickerTime时刻的位置和速度开始
            // 原因：
            // 1. 轨迹粒子从t=0开始，经过flickerTime秒到达(flickerX, flickerY, flickerZ)
            // 2. 闪烁粒子在t=flickerTime创建，age从0开始
            // 3. 因此闪烁粒子应该从(flickerX, flickerY, flickerZ)开始，速度为(flickerVx, flickerVy, flickerVz)
            // 4. 这样闪烁粒子的age=0对应轨迹粒子的age=flickerTime*20
            //
            // 【重要】ConstantSizeParticle使用解析解计算位置，从initialX/Y/Z开始
            // 当age=0时，解析解给出的位置就是initialX/Y/Z，所以闪烁粒子会出现在正确的位置
            // 当age>0时，闪烁粒子会继续按照物理规律运动
            ParticleData flickerData = new ParticleData(
                flickerX[i], flickerY[i], flickerZ[i],  // 使用计算出的位置
                startR, startG, startB,
                endR, endG, endB,
                flickerVx[i], flickerVy[i], flickerVz[i],  // 使用计算出的速度
                flickerLifetimeTicks,
                tickOffset,
                m, k, g,
                com.betterdynfirework.client.particle.ParticleType.CONSTANT_SIZE,  // 使用恒定大小粒子（带泛光）
                size,
                flickerTimes[i]  // 【方案A】闪烁粒子的trajectoryTime = 闪烁时刻
            );
            
            ParticleScheduler.schedule(flickerData, tickOffset);
        }
    }
}
