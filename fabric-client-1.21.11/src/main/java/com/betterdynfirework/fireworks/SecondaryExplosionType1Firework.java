package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.BetterDynFireworkClient;

import java.util.List;

/**
 * Secondary Explosion Type 1 Firework
 * 二次爆炸i烟花（菊花+白色扩散球面）
 * 
 * 组成：
 * - 主烟花：密集的single_layer（菊花型）
 * - 二次爆炸：轨迹末尾小型白色扩散球面
 * 
 * 技术要求：
 * - 时机同步准确
 * - 末尾白色球面清晰可见
 * - 整体效果协调
 */
public class SecondaryExplosionType1Firework {
    
    /**
     * Generate secondary explosion type 1 firework
     * 
     * @param client Minecraft client instance
     * @param mainX Main firework X coordinate
     * @param mainY Main firework Y coordinate
     * @param mainZ Main firework Z coordinate
     * @param mainStartR Main firework start color red (0-255)
     * @param mainStartG Main firework start color green (0-255)
     * @param mainStartB Main firework start color blue (0-255)
     * @param mainEndR Main firework end color red (0-255)
     * @param mainEndG Main firework end color green (0-255)
     * @param mainEndB Main firework end color blue (0-255)
     * @param mainSpeed Main firework speed
     * @param mainParticleCount Main firework particle count
     * @param mainDuration Main firework duration
     * @param mainLifetime Main firework lifetime
     * @param mainEnableTailFlicker Enable tail flicker effect for main firework
     * @param secondaryRadius Secondary explosion radius
     * @param secondaryParticleCount Secondary explosion particle count
     * @param secondaryRadialSpeed Secondary explosion radial speed
     * @param secondaryLifetime Secondary explosion lifetime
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
        double secondaryRadius,
        int secondaryParticleCount,
        double secondaryRadialSpeed,
        double secondaryLifetime
    ) {
        // 1. 生成主烟花（菊花型single_layer），收集所有轨迹终点
        // 注意：mainHorizontalAngleStep和mainVerticalAngleStep已被mainParticleCount替代
        // 这里需要从命令参数传入particleCount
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
        
        // 2. 在每个轨迹终点生成小型扩散球面
        int baseDelayTicks = (int)(mainDuration * 20);  // 主烟花结束时刻
        
        // 为每个二次爆炸添加随机时间延迟（±0.2s = ±4 ticks）
        java.util.Random random = new java.util.Random();
        
        for (double[] endPos : endPositions) {
            // 随机延迟：-4 到 +4 ticks
            int randomDelay = random.nextInt(9) - 4;  // -4, -3, -2, -1, 0, 1, 2, 3, 4
            int actualDelay = baseDelayTicks + randomDelay;
            
            // 使用全局种子计数器确保每次形状不同
            int globalSeed = com.betterdynfirework.util.GlobalRandomSeed.nextInt();
            
            generateSecondaryExplosion(
                client,
                endPos[0], endPos[1], endPos[2],  // 使用实际终止坐标
                actualDelay,
                secondaryRadius,
                secondaryParticleCount,
                secondaryRadialSpeed,
                secondaryLifetime,
                globalSeed
            );
        }
    }
    
    /**
     * Generate secondary explosion at specified position
     * 直接生成扩散球面的粒子，使用ParticleScheduler延迟
     */
    private static void generateSecondaryExplosion(
        MinecraftClient client,
        double x, double y, double z,
        int delayTicks,
        double radius,
        int particleCount,
        double radialSpeed,
        double lifetime,
        int globalSeed
    ) {
        // 使用斐波那契球面算法生成粒子位置
        double goldenAngle = Math.PI * (3.0 - Math.sqrt(5.0));
        
        // 使用全局种子创建Random实例，确保每次形状不同
        java.util.Random random = new java.util.Random(globalSeed);
        
        for (int i = 0; i < particleCount; i++) {
            // 归一化y坐标
            double yNorm = 1.0 - (i / (double)(particleCount - 1)) * 2.0;
            
            // 该高度的圆半径
            double radiusAtY = Math.sqrt(1.0 - yNorm * yNorm);
            
            // 旋转角度（添加随机偏移）
            double theta = i * goldenAngle + random.nextDouble() * 0.2;
            
            // x, z坐标
            double xNorm = Math.cos(theta) * radiusAtY;
            double zNorm = Math.sin(theta) * radiusAtY;
            
            // 实际位置
            double px = x + xNorm * radius;
            double py = y + yNorm * radius;
            double pz = z + zNorm * radius;
            
            // 径向速度
            double vx = radialSpeed * xNorm;
            double vy = radialSpeed * yNorm;
            double vz = radialSpeed * zNorm;
            
            // 创建粒子数据并调度
            var particleData = new com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData(
                px, py, pz,
                255, 255, 255,  // 白色起始
                200, 200, 200,  // 白色结束
                vx, vy, vz,
                (int)(lifetime * 20),
                delayTicks,  // 延迟到主烟花结束
                2.0,  // mass
                3.0,  // air resistance
                9.8,  // gravity（标准重力，与ExpandingSphereFirework一致）
                com.betterdynfirework.client.particle.ParticleType.NORMAL,
                0.3,  // size
                0.0   // 【方案A】二次爆炸粒子trajectoryTime=0（从爆炸时刻开始）
            );
            
            ParticleScheduler.schedule(particleData, delayTicks);
        }
    }
}
