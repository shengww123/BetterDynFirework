package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;
import com.betterdynfirework.util.TrajectorySpaceSampler;
import com.betterdynfirework.util.TrajectorySpaceSampler.TrajectoryPoint;
import com.betterdynfirework.util.TrajectorySpaceSampler.SampledPoint;

import java.util.ArrayList;
import java.util.List;

/**
 * Expanding Trajectory with Random Offset Firework Generator
 * Port from Python: gui/lib/firework_trajectories.py::expanding_trajectory_with_random_offset
 * 
 * Creates a trajectory with smooth continuous perturbation using cosine-interpolated noise.
 * Particles are released from the firework shell with smooth random perturbation velocities,
 * simulating natural air turbulence effects seen in real fireworks.
 * 
 * Key features:
 * - Base trajectory: Firework shell follows parabolic physics
 * - Smooth noise: Cosine-interpolated random values for continuous perturbation
 * - Accumulated velocity: Prevents sudden direction changes by integrating noise derivatives
 * - Window function: Ensures trajectory starts and ends precisely at specified coordinates
 */
public class ExpandingTrajectoryWithRandomOffset {
    private static final double G = 9.8;  // Gravity
    
    // Fixed spark colors (same as Python: add_thick_spark_command)
    private static final int SPARK_START_R = 255;
    private static final int SPARK_START_G = 255;
    private static final int SPARK_START_B = 200;
    private static final int SPARK_END_R = 255;
    private static final int SPARK_END_G = 200;
    private static final int SPARK_END_B = 100;
    
    // 轨迹粒子物理参数（慢扩散，慢下落）
    private static final double TRAJECTORY_PARTICLE_MASS = 0.1;          // 质量 (kg)
    private static final double TRAJECTORY_PARTICLE_AIR_RESISTANCE = 0.5;  // 空气阻力系数 (kg/s)
    private static final double TRAJECTORY_PARTICLE_GRAVITY = 0.325;     // 重力加速度 (m/s²) - 约为真实重力的1/30
    
    /**
     * Generate expanding trajectory with smooth random perturbation
     * 
     * Physical model:
     * - Firework shell follows parabolic trajectory (base trajectory)
     * - Particles released from shell with smooth random perturbation velocities
     * - Perturbation simulates air turbulence using cosine-interpolated noise
     * - Uses accumulated velocity method to prevent sudden direction changes
     * 
     * @param client Minecraft client instance
     * @param x0, y0, z0 Starting position
     * @param x1, y1, z1 Ending position
     * @param k Air resistance coefficient
     * @param m0 Particle mass
     * @param duration Flight duration in seconds
     * @param lifetime Particle lifetime in seconds
     * @param rangeX, rangeY, rangeZ Position randomization range (thickness effect)
     * @param particleCount Number of particles per point
     * @param speedFactor Perturbation strength multiplier
     */
    public static void generate(
        MinecraftClient client,
        double x0, double y0, double z0,
        double x1, double y1, double z1,
        double k, double m0,
        double duration,
        double lifetime,
        double rangeX, double rangeY, double rangeZ,
        int particleCount,
        double speedFactor,
        boolean addShell,
        int shellR,
        int shellG,
        int shellB,
        double shellSize
    ) {
        // 1. Calculate initial velocity using bisection method
        double[] velocity = calculateInitialVelocityBisection(x0, y0, z0, x1, y1, z1, duration, k, m0);
        double vx0 = velocity[0];
        double vy0 = velocity[1];
        double vz0 = velocity[2];
        
        // 2. 使用空间采样替代时间采样，实现粒子密度均匀分布（不受速度影响）
        // 目标密度固定为0.1格/粒子
        List<TrajectoryPoint> fullTrajectory = TrajectorySpaceSampler.preSimulateTrajectory(
            vx0, vy0, vz0, x0, y0, z0, duration, k, m0, G
        );
        
        // 获取总弧长用于归一化
        double totalArcLength = fullTrajectory.get(fullTrajectory.size() - 1).arcLength;
        
        // 空间采样（使用配置的粒子间距）
        double particleSpacing = com.betterdynfirework.client.config.BetterDynFireworkConfig.getInstance().getParticleSpacing();
        List<SampledPoint> sampledPoints = TrajectorySpaceSampler.sampleByArcLength(fullTrajectory, particleSpacing);
        
        int numPoints = sampledPoints.size();
        
        // 3. Configure smooth noise parameters for natural perturbation
        // Generate random numKeyPoints based on starting position (12-20 range)
        int numKeyPointsSeed = (int)((x0 * 73 + y0 * 59 + z0 * 47) * 3141592653L) & 0xFFFF;
        int numKeyPoints = 12 + (numKeyPointsSeed % 9);  // Random 12-20 key points
        double perturbStrength = 3.5;   // Perturbation strength (blocks/second)
        
        // Generate dynamic seeds based on starting position and random values (different trajectory each time)
        int randomX = (int)(Math.random() * 65536);
        int randomZ = (int)(Math.random() * 65536);
        int seedX = ((int)((x0 * 31 + y0 * 17 + z0 * 13) * 2654435761L) & 0xFFFF) ^ randomX;
        int seedZ = (((int)((x0 * 31 + y0 * 17 + z0 * 13) * 2654435761L) & 0xFFFF) + 12345) ^ randomZ;
        
        // Generate random offset for particle position randomization (fixes particle_count non-randomness)
        int particleRandomOffset = (int)(Math.random() * 65536);
        
        // Generate seeds for smooth position offset noise (parallel to velocity perturbation)
        int randomOffsetSeedX = (int)(Math.random() * 65536);
        int randomOffsetSeedY = (int)(Math.random() * 65536);
        int randomOffsetSeedZ = (int)(Math.random() * 65536);
        int seedOffsetX = ((int)((x0 * 41 + y0 * 23 + z0 * 19) * 2654435761L) & 0xFFFF) ^ randomOffsetSeedX;
        int seedOffsetY = ((int)((x0 * 37 + y0 * 29 + z0 * 53) * 2654435761L) & 0xFFFF) ^ randomOffsetSeedY;
        int seedOffsetZ = ((int)((x0 * 43 + y0 * 47 + z0 * 61) * 2654435761L) & 0xFFFF) ^ randomOffsetSeedZ;
        
        // 4. Generate particles using accumulated velocity method (prevents sudden direction changes)
        // 现在基于空间索引而非时间索引
        
        // Initialize accumulated velocity variables
        double prevNoiseX = 0.0;
        double prevNoiseZ = 0.0;
        double accumulatedVx = 0.0;
        double accumulatedVz = 0.0;
        
        for (int i = 0; i < numPoints; i++) {
            SampledPoint point = sampledPoints.get(i);
            
            // 使用归一化弧长替代归一化时间（关键修改：保持噪声连续性）
            // 采样点的弧长是 i * particleSpacing，归一化即可
            double currentArcLength = i * particleSpacing;
            double normalizedArcLength = totalArcLength > 0 ? currentArcLength / totalArcLength : 0;
            
            // Generate continuous noise perturbation (using normalized arc length instead of time)
            double noiseX = generateSmoothNoise(normalizedArcLength, seedX, numKeyPoints);
            double noiseZ = generateSmoothNoise(normalizedArcLength, seedZ, numKeyPoints);
            
            // Calculate noise change (derivative/acceleration)
            double deltaNoiseX = noiseX - prevNoiseX;
            double deltaNoiseZ = noiseZ - prevNoiseZ;
            
            // Accumulate velocity (integrate acceleration)
            accumulatedVx += deltaNoiseX * perturbStrength * speedFactor;
            accumulatedVz += deltaNoiseZ * perturbStrength * speedFactor;
            
            // Apply window function (ensures zero velocity at start and end points)
            double windowFactor = windowFunction(normalizedArcLength);
            double perturbVx = accumulatedVx * windowFactor;
            double perturbVz = accumulatedVz * windowFactor;
            
            // Update previous noise values for next iteration
            prevNoiseX = noiseX;
            prevNoiseZ = noiseZ;
            
            // Generate smooth position offset using noise (prevents periodic patterns)
            double offsetNoiseX = generateSmoothNoise(normalizedArcLength, seedOffsetX, numKeyPoints);
            double offsetNoiseY = generateSmoothNoise(normalizedArcLength, seedOffsetY, numKeyPoints);
            double offsetNoiseZ = generateSmoothNoise(normalizedArcLength, seedOffsetZ, numKeyPoints);
            
            // Generate particle_count particles with position and velocity randomization
            for (int j = 0; j < particleCount; j++) {
                // Position: Shell position + smooth offset + small per-particle randomization
                // Smooth offset ensures continuous trajectory, per-particle random adds thickness
                double baseOffsetX = offsetNoiseX * rangeX;
                double baseOffsetY = offsetNoiseY * rangeY;
                double baseOffsetZ = offsetNoiseZ * rangeZ;
                
                double particleRandomX = (pseudoRandom(i, j, 1 + particleRandomOffset) - 0.5) * rangeX * 0.2;
                double particleRandomY = (pseudoRandom(i, j, 2 + particleRandomOffset) - 0.5) * rangeY * 0.2;
                double particleRandomZ = (pseudoRandom(i, j, 3 + particleRandomOffset) - 0.5) * rangeZ * 0.2;
                
                double px = point.x + baseOffsetX + particleRandomX;
                double py = point.y + baseOffsetY + particleRandomY;
                double pz = point.z + baseOffsetZ + particleRandomZ;
                
                // Velocity: Perturbation velocity + individual randomization (±10%)
                double pvx = perturbVx * (1.0 + (pseudoRandom(i, j, 4 + particleRandomOffset) * 2.0 - 1.0) * 0.1);
                double pvy = 0.0;  // No vertical perturbation
                double pvz = perturbVz * (1.0 + (pseudoRandom(i, j, 5 + particleRandomOffset) * 2.0 - 1.0) * 0.1);
                
                // Schedule particle with perturbation velocity
                ParticleData particleData = new ParticleData(
                    px, py, pz,
                    SPARK_START_R, SPARK_START_G, SPARK_START_B,
                    SPARK_END_R, SPARK_END_G, SPARK_END_B,
                    pvx, pvy, pvz,  // Particles drift with smooth accumulated perturbation
                    (int)(lifetime * 40),  // Lifetime extended 2x: seconds * 40 = ticks
                    point.tickOffset,
                    TRAJECTORY_PARTICLE_MASS,           // 轨迹粒子质量
                    TRAJECTORY_PARTICLE_AIR_RESISTANCE, // 轨迹粒子空气阻力
                    TRAJECTORY_PARTICLE_GRAVITY,        // 轨迹粒子重力
                    com.betterdynfirework.client.particle.ParticleType.NORMAL,  // 粒子类型
                    0.3,  // 粒子大小
                    point.time  // 【方案A】扩散轨迹粒子的trajectoryTime = 轨迹时间
                );
                ParticleScheduler.schedule(particleData, point.tickOffset);
            }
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
        
        while (vxHigh - vxLow > precision || vyHigh - vyLow > precision || vzHigh - vzLow > precision) {
            double vx0 = (vxLow + vxHigh) / 2;
            double vy0 = (vyLow + vyHigh) / 2;
            double vz0 = (vzLow + vzHigh) / 2;
            
            double[] finalPos = simulateTrajectory(vx0, vy0, vz0, x0, y0, z0, duration, k, m0);
            
            if (finalPos[0] < x1) vxLow = vx0;
            else vxHigh = vx0;
            
            if (finalPos[1] < y1) vyLow = vy0;
            else vyHigh = vy0;
            
            if (finalPos[2] < z1) vzLow = vz0;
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
     * Simulate base trajectory points
     * Port from Python: simulate_base_trajectory() (line 180-197)
     */
    private static List<double[]> simulateBaseTrajectory(
        double vx0, double vy0, double vz0,
        double x0, double y0, double z0,
        double duration, double k, double m0,
        double pointsPerTick
    ) {
        List<double[]> trajectory = new ArrayList<>();
        double tStep = 1.0 / 20.0 / pointsPerTick;  // Python line 181
        double t = 0;
        
        while (t <= duration) {
            double vx = vx0 * Math.exp(-k * t / m0);
            double vz = vz0 * Math.exp(-k * t / m0);
            double vy = (vy0 + m0 * G / k) * Math.exp(-k * t / m0) - m0 * G / k;
            
            double x = x0 + (vx0 * m0 / k) * (1 - Math.exp(-k * t / m0));
            double z = z0 + (vz0 * m0 / k) * (1 - Math.exp(-k * t / m0));
            double y = y0 - (m0 * G * t / k) + (vy0 + m0 * G / k) * (m0 / k) * (1 - Math.exp(-k * t / m0));
            
            trajectory.add(new double[]{x, y, z});
            t += tStep;
        }
        
        return trajectory;
    }
    
    /**
     * Smooth step function for smooth transitions
     * Returns value smoothly interpolated between 0 and 1
     * 
     * @param edge0 Lower edge
     * @param edge1 Upper edge
     * @param x Input value
     * @return Smoothly interpolated value (0 to 1)
     */
    private static double smoothstep(double edge0, double edge1, double x) {
        double t = Math.max(0, Math.min(1, (x - edge0) / (edge1 - edge0)));
        return t * t * (3 - 2 * t);
    }
    
    /**
     * Window function: ensures no offset at trajectory start and end points
     * 
     * Profile:
     * - First 15%: smooth rise from 0 to 1 (launch phase - stable)
     * - Middle 70%: stays at 1 (maximum perturbation)
     * - Last 15%: smooth fall from 1 to 0 (ensures endpoint hits target precisely)
     * 
     * This ensures the trajectory starts and ends exactly at the specified coordinates
     * with zero perturbation velocity, preventing any positional drift.
     * 
     * @param t Normalized time (0.0 to 1.0)
     * @return Window factor (0.0 to 1.0)
     */
    private static double windowFunction(double t) {
        if (t < 0.15) {
            // First 15%: smooth rise from 0 to 1
            return smoothstep(0.0, 0.15, t);
        } else if (t > 0.85) {
            // Last 15%: smooth fall from 1 to 0
            return smoothstep(1.0, 0.85, t);
        } else {
            // Middle 70%: maximum perturbation
            return 1.0;
        }
    }
    
    /**
     * Generate smooth continuous noise using cosine interpolation
     * 
     * Creates natural random variation by:
     * 1. Generating sparse random key points
     * 2. Using cosine interpolation for smooth transitions
     * 3. Covering the entire trajectory timeline (0.0 to 1.0)
     * 
     * @param t Normalized time (0.0 to 1.0)
     * @param seed Random seed for reproducibility
     * @param numKeyPoints Number of random key points (12-20 recommended)
     * @return Smooth noise value between -1.0 and 1.0
     */
    private static double generateSmoothNoise(double t, int seed, int numKeyPoints) {
        // Generate key values at sparse points
        double[] keyValues = new double[numKeyPoints + 1];
        for (int i = 0; i <= numKeyPoints; i++) {
            // Generate random value between -1 and 1
            keyValues[i] = pseudoRandom(i, seed, 0) * 2.0 - 1.0;
        }
        
        // Map time to key point index (ensures full coverage of timeline)
        double scaledTime = t * numKeyPoints;
        int idx = (int)scaledTime;
        
        // Clamp to valid range (safety check, should not trigger with correct scaledTime)
        if (idx >= numKeyPoints) {
            idx = numKeyPoints - 1;  // Use last key point for interpolation
        }
        
        // Calculate fractional part for interpolation
        double frac = scaledTime - idx;
        
        // Cosine interpolation for smooth transition
        double smoothFrac = (1.0 - Math.cos(frac * Math.PI)) / 2.0;
        
        // Interpolate between adjacent key values
        return keyValues[idx] * (1.0 - smoothFrac) + keyValues[idx + 1] * smoothFrac;
    }
    
    /**
     * Improved deterministic pseudo-random number generator
     * Uses bit-shift mixing to break linear patterns and prevent periodicity
     * Returns value between 0.0 and 1.0
     */
    private static double pseudoRandom(int i, int j, int seed) {
        long hash = ((long)i * 2654435761L + (long)j * 805459861L + (long)seed * 1597334677L);
        hash = hash ^ (hash >> 16);  // Mix high bits into low bits for better distribution
        return (double)((hash & 0xFFFFFF)) / 16777216.0;  // 24-bit range: 0.0 to 1.0
    }
}




