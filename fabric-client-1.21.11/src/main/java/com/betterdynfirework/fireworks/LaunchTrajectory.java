package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;
import com.betterdynfirework.util.TrajectorySpaceSampler;
import com.betterdynfirework.util.TrajectorySpaceSampler.SampledPoint;

import java.util.List;

/**
 * Launch Trajectory Firework Generator
 * Port from Python: gui/lib/firework_trajectories.py::launch_trajectory
 * 
 * Uses bisection method to calculate initial velocity to hit target position
 */
public class LaunchTrajectory {
    private static final double G = 9.8;  // Gravity
    
    // 轨迹粒子物理参数（使用微弱物理参数，避免线段化）
    private static final double TRAJECTORY_PARTICLE_MASS = 0.1;          // 质量 (kg) - 微弱质量
    private static final double TRAJECTORY_PARTICLE_AIR_RESISTANCE = 0.5;  // 空气阻力系数 (kg/s) - 微弱阻力
    private static final double TRAJECTORY_PARTICLE_GRAVITY = 1.0;       // 重力加速度 (m/s²) - 轻微重力
    
    /**
     * Generate launch trajectory effect
     * Python: launch_trajectory(end_tick, x0, y0, z0, x1, y1, z1, ...)
     */
    public static void generate(
        MinecraftClient client,
        double x0, double y0, double z0,
        double x1, double y1, double z1,
        int startR, int startG, int startB,
        int endR, int endG, int endB,
        double duration,
        double k,
        double m0,
        double lifetime,
        double rho,
        boolean addShell,
        int shellR,
        int shellG,
        int shellB,
        double shellSize
    ) {
        // Calculate initial velocity using bisection method
        double[] velocity = calculateInitialVelocityBisection(x0, y0, z0, x1, y1, z1, duration, k, m0);
        double vx0 = velocity[0];
        double vy0 = velocity[1];
        double vz0 = velocity[2];
        
        // 使用空间采样替代时间采样，实现粒子密度均匀分布（不受速度影响）
        // rho参数已被空间采样替代，目标密度固定为0.1格/粒子
        List<SampledPoint> sampledPoints = TrajectorySpaceSampler.generateSampledTrajectory(
            vx0, vy0, vz0, x0, y0, z0, duration, k, m0, G
        );
        
        // 为每个采样点生成粒子
        for (SampledPoint point : sampledPoints) {
            ParticleData particleData = new ParticleData(
                point.x, point.y, point.z,
                startR, startG, startB,
                endR, endG, endB,
                0.0, 0.0, 0.0,  // Static particles
                (int)(lifetime * 40),   // Extended lifetime: seconds * 40 = ticks (2x normal)
                point.tickOffset,
                TRAJECTORY_PARTICLE_MASS,           // 轨迹粒子质量
                TRAJECTORY_PARTICLE_AIR_RESISTANCE, // 轨迹粒子空气阻力
                TRAJECTORY_PARTICLE_GRAVITY,        // 轨迹粒子重力
                com.betterdynfirework.client.particle.ParticleType.NORMAL,  // 粒子类型
                0.3,  // 粒子大小
                0.0  // trajectoryTime=0（简单实现，避免复杂的时间偏移）
            );
            ParticleScheduler.schedule(particleData, point.tickOffset);
        }
        
        // 添加炮弹粒子（如果启用）- 只生成1个，跟随轨迹顶端运动
        if (addShell) {
            // 炮弹物理参数必须与初速度计算时使用的参数一致（k, m0, G）
            // 否则炮弹不会到达目标点
            
            // 【修复】使用向上取整并确保至少1 tick，防止粒子立即消失
            int shellLifetime = Math.max(1, (int)Math.ceil(duration * 20));
            
            ParticleData shellData = new ParticleData(
                x0, y0, z0,  // 起始位置
                shellR, shellG, shellB,
                shellR, shellG, shellB,  // 炮弹颜色不渐变
                vx0, vy0, vz0,  // 初速度（用k,m0计算得出）
                shellLifetime,  // 生命周期 = 轨迹飞行时间（向上取整）
                0,  // 立即生成
                m0,  // 质量：必须与计算初速度时使用的相同
                k,   // 阻力：必须与计算初速度时使用的相同
                G,   // 重力：标准重力
                com.betterdynfirework.client.particle.ParticleType.CONSTANT_SIZE,  // 恒定大小粒子
                shellSize,  // 炮弹大小
                0.0  // trajectoryTime=0（简单实现）
            );
            ParticleScheduler.schedule(shellData, 0);
        }
    }
    
    /**
     * Calculate initial velocity using bisection method
     * Port from Python: calculate_initial_velocity_bisection()
     */
    private static double[] calculateInitialVelocityBisection(
        double x0, double y0, double z0,
        double x1, double y1, double z1,
        double duration, double k, double m0
    ) {
        double vxLow = -200, vxHigh = 200;
        double vyLow = 0, vyHigh = 200;
        double vzLow = -200, vzHigh = 200;
        
        double precision = 0.01;
        
        // Bisection iteration (Python: while vx_high - vx_low > precision or ...)
        while (vxHigh - vxLow > precision || vyHigh - vyLow > precision || vzHigh - vzLow > precision) {
            double vx0 = (vxLow + vxHigh) / 2;
            double vy0 = (vyLow + vyHigh) / 2;
            double vz0 = (vzLow + vzHigh) / 2;
            
            // Simulate trajectory
            double[] finalPos = simulateTrajectory(vx0, vy0, vz0, x0, y0, z0, duration, k, m0);
            double x = finalPos[0];
            double y = finalPos[1];
            double z = finalPos[2];
            
            // Adjust range
            if (x < x1) vxLow = vx0;
            else vxHigh = vx0;
            
            if (y < y1) vyLow = vy0;
            else vyHigh = vy0;
            
            if (z < z1) vzLow = vz0;
            else vzHigh = vz0;
        }
        
        return new double[]{(vxLow + vxHigh) / 2, (vyLow + vyHigh) / 2, (vzLow + vzHigh) / 2};
    }
    
    /**
     * Simulate trajectory to final position
     * Port from Python: simulate_trajectory()
     */
    private static double[] simulateTrajectory(
        double vx0, double vy0, double vz0,
        double x0, double y0, double z0,
        double duration, double k, double m0
    ) {
        double tStep = 1.0 / 20.0;
        double t = 0;
        double x = x0, y = y0, z = z0, vy = vy0;
        
        while (t <= duration) {
            double vx = vx0 * Math.exp(-k * t / m0);
            double vz = vz0 * Math.exp(-k * t / m0);
            vy = (vy0 + m0 * G / k) * Math.exp(-k * t / m0) - m0 * G / k;
            
            x = x0 + (vx0 * m0 / k) * (1 - Math.exp(-k * t / m0));
            z = z0 + (vz0 * m0 / k) * (1 - Math.exp(-k * t / m0));
            y = y0 - (m0 * G * t / k) + (vy0 + m0 * G / k) * (m0 / k) * (1 - Math.exp(-k * t / m0));
            
            t += tStep;
        }
        
        return new double[]{x, y, z, vy};
    }
}


