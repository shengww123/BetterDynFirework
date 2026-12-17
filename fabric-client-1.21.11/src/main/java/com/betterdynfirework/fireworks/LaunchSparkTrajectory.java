package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;
import net.minecraft.util.math.Vec3d;
import com.betterdynfirework.util.TrajectorySpaceSampler;
import com.betterdynfirework.util.TrajectorySpaceSampler.SampledPoint;

import java.util.List;

/**
 * Launch Spark Trajectory Firework Generator
 * Port from Python: gui/lib/firework_trajectories.py::launch_spark_trajectory
 * 
 * Creates a trajectory with spark particles (no trajectory trail, only backward sparks)
 * Uses bisection method to calculate initial velocity to hit target position
 */
public class LaunchSparkTrajectory {
    private static final double G = 9.8;  // Gravity
    private static final double SPARK_CONE_ANGLE_DEG = 15.0;  // 圆锥半角（度）- 更集中的火花分布
    private static final double SPARK_BASE_SPEED = 0.4;       // 火花基础速度 (m/s) - 已弃用，使用随机速度范围
    
    // Spark粒子物理参数（与烟花爆炸碎片相同：m=2.0, k=3.0）
    // 修复任务1副作用：k增加导致spark向后喷射效果不明显
    private static final double TRAJECTORY_PARTICLE_MASS = 2.0;          // 质量 (kg) - 与烟花碎片相同
    private static final double TRAJECTORY_PARTICLE_AIR_RESISTANCE = 3.0;  // 空气阻力系数 (kg/s) - 与烟花碎片相同
    private static final double TRAJECTORY_PARTICLE_GRAVITY = 0.325;     // 重力加速度 (m/s²) - 约为真实重力的1/30
    
    // Fixed spark colors (Python: shared_functions.add_spark_command)
    private static final int SPARK_START_R = 255;
    private static final int SPARK_START_G = 255;
    private static final int SPARK_START_B = 200;
    private static final int SPARK_END_R = 255;
    private static final int SPARK_END_G = 200;
    private static final int SPARK_END_B = 100;
    private static final int SPARK_LIFETIME = 10;  // Fixed 10 ticks
    
    /**
     * Generate launch spark trajectory effect
     * Python: launch_spark_trajectory(end_tick, x0, y0, z0, x1, y1, z1, duration, k, m0, lifetime, particle_count)
     */
    public static void generate(
        MinecraftClient client,
        double x0, double y0, double z0,
        double x1, double y1, double z1,
        double duration,
        double k,
        double m0,
        int particleCount,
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
        List<SampledPoint> sampledPoints = TrajectorySpaceSampler.generateSampledTrajectory(
            vx0, vy0, vz0, x0, y0, z0, duration, k, m0, G
        );
        
        // 为每个空间采样点生成spark粒子
        int spatialIndex = 0;  // 用于随机种子，替代原来的tickOffset
        for (SampledPoint point : sampledPoints) {
            // Calculate backward direction using interpolated velocity (normalized)
            double[] backwardDir = normalize(-point.vx, -point.vy, -point.vz);
            double backwardDirX = backwardDir[0];
            double backwardDirY = backwardDir[1];
            double backwardDirZ = backwardDir[2];
            
            // Generate spark particles with cone distribution
            for (int sparkIdx = 0; sparkIdx < particleCount; sparkIdx++) {
                // Use spatialIndex instead of tickOffset for random seeds
                // Strategy B: Generate independent random seed combination for each particle
                // Use large prime numbers to break linear correlation
                int seed1 = spatialIndex * 73856093 + sparkIdx * 19349663;
                int seed2 = spatialIndex * 83492791 + sparkIdx * 50331653;
                
                // Generate random direction within cone with improved seeds
                double[] sparkDir = randomDirectionInCone(
                    backwardDirX, backwardDirY, backwardDirZ,
                    SPARK_CONE_ANGLE_DEG,
                    seed1, seed2
                );
                
                // Apply random speed magnitude (18.0 ~ 22.0 m/s range) to direction
                double speedVariation = 18.0 + Math.abs(pseudoRandom(seed1, seed2, 3)) * 4.0;
                double sparkVx = sparkDir[0] * speedVariation;
                double sparkVy = sparkDir[1] * speedVariation;
                double sparkVz = sparkDir[2] * speedVariation;
                
                // Ensure vy does not go upward (prevent sparks flying up)
                sparkVy = Math.min(sparkVy, 0);
                
                // Schedule spark particle with velocity
                ParticleData sparkData = new ParticleData(
                    point.x, point.y, point.z,
                    SPARK_START_R, SPARK_START_G, SPARK_START_B,
                    SPARK_END_R, SPARK_END_G, SPARK_END_B,
                    sparkVx, sparkVy, sparkVz,  // Spark has velocity (not static)
                    SPARK_LIFETIME,  // Fixed 10 ticks
                    point.tickOffset,
                    TRAJECTORY_PARTICLE_MASS,           // 轨迹粒子质量
                    TRAJECTORY_PARTICLE_AIR_RESISTANCE, // 轨迹粒子空气阻力
                    TRAJECTORY_PARTICLE_GRAVITY,        // 轨迹粒子重力
                    com.betterdynfirework.client.particle.ParticleType.NORMAL,  // 粒子类型
                    0.3,  // 粒子大小
                    point.time  // 【方案A】spark粒子的trajectoryTime = 轨迹时间
                );
                ParticleScheduler.schedule(sparkData, point.tickOffset);
            }
            
            spatialIndex++;
        }
        
        // 添加炮弹粒子（如果启用）- 只生成1个，跟随轨迹顶端运动
        if (addShell) {
            // 炮弹物理参数必须与初速度计算时使用的参数一致（k, m0, G）
            // 否则炮弹不会到达目标点
            ParticleData shellData = new ParticleData(
                x0, y0, z0,  // 起始位置
                shellR, shellG, shellB,
                shellR, shellG, shellB,  // 炮弹颜色不渐变
                vx0, vy0, vz0,  // 初速度（用k,m0计算得出）
                (int)(duration * 20),  // 生命周期 = 轨迹飞行时间
                0,  // 立即生成
                m0,  // 质量：必须与计算初速度时使用的相同
                k,   // 阻力：必须与计算初速度时使用的相同
                G,   // 重力：标准重力
                com.betterdynfirework.client.particle.ParticleType.CONSTANT_SIZE,  // 恒定大小粒子
                shellSize,  // 炮弹大小
                0.0  // 【方案A】炮弹从t=0开始
            );
            ParticleScheduler.schedule(shellData, 0);
        }
    }
    
    /**
     * Calculate initial velocity using bisection method
     * Reusing the same logic as LaunchTrajectory
     * Port from Python: calculate_initial_velocity_bisection()
     */
    private static double[] calculateInitialVelocityBisection(
        double x0, double y0, double z0,
        double x1, double y1, double z1,
        double duration, double k, double m0
    ) {
        double vxLow = -200, vxHigh = 200;
        double vyLow = 0, vyHigh = 200;  // Launch velocity should not be negative
        double vzLow = -200, vzHigh = 200;
        
        double precision = 0.01;
        
        // Bisection iteration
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
    
    /**
     * Deterministic pseudo-random number generator
     * Improved version with better mixing and larger output range
     */
    private static double pseudoRandom(int i, int j, int seed) {
        long hash = ((long)i * 2654435761L + (long)j * 805459861L + (long)seed * 1597334677L);
        hash = hash ^ (hash >> 16);  // Mix high bits into low bits for better distribution
        return ((hash & 0xFFFFFF) - 8388608) / 8388608.0;  // 24-bit range: -1.0 to 1.0
    }
    
    /**
     * Normalize a 3D vector
     * Returns zero vector if input magnitude is too small
     */
    private static double[] normalize(double x, double y, double z) {
        double magnitude = Math.sqrt(x * x + y * y + z * z);
        if (magnitude < 1e-6) {
            return new double[]{0, 0, 1};  // Default to forward direction if zero
        }
        return new double[]{x / magnitude, y / magnitude, z / magnitude};
    }
    
    /**
     * Generate a random direction within a cone pointing in given direction
     * Simple vector-based approach using perpendicular basis vectors
     * 
     * @param dirX, dirY, dirZ - cone axis direction (should be normalized)
     * @param coneAngleDeg - cone half-angle in degrees
     * @param seed1, seed2 - random seeds for deterministic generation
     * @return 3-element array [x, y, z] representing direction vector
     */
    private static double[] randomDirectionInCone(
        double dirX, double dirY, double dirZ,
        double coneAngleDeg,
        int seed1, int seed2
    ) {
        // Random angles
        double theta = pseudoRandom(seed1, seed2, 1) * Math.PI;  // -π to π
        double phi = Math.abs(pseudoRandom(seed1, seed2, 2)) * Math.toRadians(coneAngleDeg);
        
        // Find two perpendicular vectors to (dirX, dirY, dirZ)
        // Choose initial vector that's not parallel to dir
        double tmpX = 1.0, tmpY = 0.0, tmpZ = 0.0;
        if (Math.abs(dirX) > 0.9) {
            tmpX = 0.0;
            tmpY = 1.0;
        }
        
        // First perpendicular vector: u = normalize(tmp × dir)
        double crossX = tmpY * dirZ - tmpZ * dirY;
        double crossY = tmpZ * dirX - tmpX * dirZ;
        double crossZ = tmpX * dirY - tmpY * dirX;
        double[] u = normalize(crossX, crossY, crossZ);
        
        // Second perpendicular vector: v = dir × u
        double vX = dirY * u[2] - dirZ * u[1];
        double vY = dirZ * u[0] - dirX * u[2];
        double vZ = dirX * u[1] - dirY * u[0];
        double[] v = normalize(vX, vY, vZ);
        
        // Generate direction in cone using formula:
        // direction = dir * cos(phi) + (u*cos(theta) + v*sin(theta)) * sin(phi)
        double cosPhi = Math.cos(phi);
        double sinPhi = Math.sin(phi);
        double cosTheta = Math.cos(theta);
        double sinTheta = Math.sin(theta);
        
        double resultX = dirX * cosPhi + (u[0] * cosTheta + v[0] * sinTheta) * sinPhi;
        double resultY = dirY * cosPhi + (u[1] * cosTheta + v[1] * sinTheta) * sinPhi;
        double resultZ = dirZ * cosPhi + (u[2] * cosTheta + v[2] * sinTheta) * sinPhi;
        
        return new double[]{resultX, resultY, resultZ};
    }
}














