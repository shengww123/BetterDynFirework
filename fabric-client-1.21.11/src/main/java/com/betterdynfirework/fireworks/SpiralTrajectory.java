package com.betterdynfirework.fireworks;

import net.minecraft.client.MinecraftClient;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.client.network.ParticleBatchPayload.ParticleData;
import com.betterdynfirework.util.TrajectorySpaceSampler;
import com.betterdynfirework.util.TrajectorySpaceSampler.TrajectoryPoint;
import com.betterdynfirework.util.TrajectorySpaceSampler.SampledPoint;

import java.util.List;

/**
 * Spiral Trajectory Firework Generator
 * 
 * Creates a spiral ascending trajectory with the following features:
 * - Spiral radius gradually decreases towards the end
 * - Thick effect with multiple particles per sampling point
 * - Micro random offset for natural appearance
 * - Space-based sampling for uniform particle density
 */
public class SpiralTrajectory {
    private static final double G = 9.8;  // Gravity
    
    // Fixed spark colors (same as other trajectories)
    private static final int SPARK_START_R = 255;
    private static final int SPARK_START_G = 255;
    private static final int SPARK_START_B = 200;
    private static final int SPARK_END_R = 255;
    private static final int SPARK_END_G = 200;
    private static final int SPARK_END_B = 100;
    
    // 轨迹粒子物理参数（与ExpandingTrajectory相同：慢扩散，慢下落）
    private static final double TRAJECTORY_PARTICLE_MASS = 0.1;          // 质量 (kg)
    private static final double TRAJECTORY_PARTICLE_AIR_RESISTANCE = 0.5;  // 空气阻力系数 (kg/s)
    private static final double TRAJECTORY_PARTICLE_GRAVITY = 0.325;     // 重力加速度 (m/s²) - 约为真实重力的1/30
    
    /**
     * Generate spiral trajectory effect
     * 
     * @param client Minecraft client instance
     * @param x0, y0, z0 Starting position
     * @param x1, y1, z1 Ending position
     * @param k Air resistance coefficient
     * @param m0 Particle mass
     * @param duration Flight duration in seconds
     * @param lifetime Particle lifetime in seconds
     * @param spiralRadius Initial spiral radius (blocks)
     * @param spiralSpeed Rotation speed (rotations per second)
     * @param shrinkExponent Shrink exponent (controls end shrinking speed)
     * @param particleCount Number of particles per sampling point (thick effect)
     * @param microOffsetStrength Micro random offset strength
     * @param rangeX, rangeY, rangeZ Position randomization range per particle
     * @param addShell Whether to add shell particle
     * @param shellR, shellG, shellB Shell particle color
     * @param shellSize Shell particle size
     */
    public static void generate(
        MinecraftClient client,
        double x0, double y0, double z0,
        double x1, double y1, double z1,
        double k, double m0,
        double duration,
        double lifetime,
        double spiralRadius,
        double spiralSpeed,
        double shrinkExponent,
        int particleCount,
        double microOffsetStrength,
        double rangeX, double rangeY, double rangeZ,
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
        
        // 2. Pre-simulate trajectory and space sampling
        List<TrajectoryPoint> fullTrajectory = TrajectorySpaceSampler.preSimulateTrajectory(
            vx0, vy0, vz0, x0, y0, z0, duration, k, m0, G
        );
        
        // Get total arc length for normalization
        double totalArcLength = fullTrajectory.get(fullTrajectory.size() - 1).arcLength;
        
        // Space sampling (using configured particle spacing)
        double particleSpacing = com.betterdynfirework.client.config.BetterDynFireworkConfig.getInstance().getParticleSpacing();
        List<SampledPoint> sampledPoints = TrajectorySpaceSampler.sampleByArcLength(fullTrajectory, particleSpacing);
        
        int numPoints = sampledPoints.size();
        
        // 3. Configure smooth noise parameters for micro random offset
        int numKeyPoints = 15;  // Number of noise key points
        
        // Generate random seeds based on starting position
        int randomX = (int)(Math.random() * 65536);
        int randomZ = (int)(Math.random() * 65536);
        int seedOffsetX = ((int)((x0 * 41 + y0 * 23 + z0 * 19) * 2654435761L) & 0xFFFF) ^ randomX;
        int seedOffsetY = ((int)((x0 * 37 + y0 * 29 + z0 * 53) * 2654435761L) & 0xFFFF) ^ (int)(Math.random() * 65536);
        int seedOffsetZ = ((int)((x0 * 43 + y0 * 47 + z0 * 61) * 2654435761L) & 0xFFFF) ^ randomZ;
        
        // Generate random offset for per-particle randomization
        int particleRandomOffset = (int)(Math.random() * 65536);
        
        // 4. Generate particles with spiral offset
        for (int i = 0; i < numPoints; i++) {
            SampledPoint point = sampledPoints.get(i);
            
            // Calculate normalized time (0.0 to 1.0)
            double normalizedTime = point.time / duration;
            
            // Calculate normalized arc length for noise
            double currentArcLength = i * particleSpacing;
            double normalizedArcLength = totalArcLength > 0 ? currentArcLength / totalArcLength : 0;
            
            // === Spiral Offset Calculation ===
            // Spiral radius (decreases over time)
            double radius = spiralRadius * Math.pow(1 - normalizedTime, shrinkExponent);
            
            // Spiral angle (increases over time)
            double angle = spiralSpeed * point.time * 2 * Math.PI;
            
            // Calculate spiral offset (in XZ plane)
            double spiralOffsetX = radius * Math.cos(angle);
            double spiralOffsetZ = radius * Math.sin(angle);
            
            // === Micro Random Offset (Smooth Noise) ===
            double offsetNoiseX = generateSmoothNoise(normalizedArcLength, seedOffsetX, numKeyPoints);
            double offsetNoiseY = generateSmoothNoise(normalizedArcLength, seedOffsetY, numKeyPoints);
            double offsetNoiseZ = generateSmoothNoise(normalizedArcLength, seedOffsetZ, numKeyPoints);
            
            // Apply window function to micro offset
            double window = windowFunction(normalizedArcLength);
            double microOffsetX = offsetNoiseX * microOffsetStrength * window;
            double microOffsetY = offsetNoiseY * microOffsetStrength * window;
            double microOffsetZ = offsetNoiseZ * microOffsetStrength * window;
            
            // === Generate multiple particles (thick effect) ===
            for (int j = 0; j < particleCount; j++) {
                // Per-particle random offset (small range for thickness)
                double particleRandomX = (pseudoRandom(i, j, 1 + particleRandomOffset) - 0.5) * rangeX;
                double particleRandomY = (pseudoRandom(i, j, 2 + particleRandomOffset) - 0.5) * rangeY;
                double particleRandomZ = (pseudoRandom(i, j, 3 + particleRandomOffset) - 0.5) * rangeZ;
                
                // Final position: base + spiral + micro offset + per-particle random
                double px = point.x + spiralOffsetX + microOffsetX + particleRandomX;
                double py = point.y + microOffsetY + particleRandomY;
                double pz = point.z + spiralOffsetZ + microOffsetZ + particleRandomZ;
                
                // Schedule particle with downward gravity (similar to firework trajectory particles)
                // 粒子初速度为0，但受重力影响会向下加速
                ParticleData particleData = new ParticleData(
                    px, py, pz,
                    SPARK_START_R, SPARK_START_G, SPARK_START_B,
                    SPARK_END_R, SPARK_END_G, SPARK_END_B,
                    0.0, 0.0, 0.0,  // Initial velocity = 0 (will be affected by gravity)
                    (int)(lifetime * 40),  // Lifetime extended 2x: seconds * 40 = ticks
                    point.tickOffset,
                    TRAJECTORY_PARTICLE_MASS,           // 轨迹粒子质量
                    TRAJECTORY_PARTICLE_AIR_RESISTANCE, // 轨迹粒子空气阻力
                    G,                                  // 使用标准重力加速度（与轨迹计算一致）
                    com.betterdynfirework.client.particle.ParticleType.NORMAL,  // 粒子类型
                    0.3,  // 粒子大小
                    point.time  // trajectoryTime = 轨迹时间
                );
                ParticleScheduler.schedule(particleData, point.tickOffset);
            }
        }
        
        // 5. Add shell particle (if enabled)
        if (addShell) {
            // Shell physics parameters must match those used for initial velocity calculation
            ParticleData shellData = new ParticleData(
                x0, y0, z0,  // Starting position
                shellR, shellG, shellB,
                shellR, shellG, shellB,  // Shell color does not fade
                vx0, vy0, vz0,  // Initial velocity (calculated with k, m0)
                (int)(duration * 20),  // Lifetime = trajectory flight time
                0,  // Generate immediately
                m0,  // Mass: must match initial velocity calculation
                k,   // Air resistance: must match initial velocity calculation
                G,   // Gravity: standard gravity
                com.betterdynfirework.client.particle.ParticleType.CONSTANT_SIZE,  // Constant size particle
                shellSize,  // Shell size
                0.0  // trajectoryTime = 0 (starts from t=0)
            );
            ParticleScheduler.schedule(shellData, 0);
        }
    }
    
    /**
     * Calculate initial velocity using bisection method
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
     * Smooth step function for smooth transitions
     */
    private static double smoothstep(double edge0, double edge1, double x) {
        double t = Math.max(0, Math.min(1, (x - edge0) / (edge1 - edge0)));
        return t * t * (3 - 2 * t);
    }
    
    /**
     * Window function: ensures no offset at trajectory start and end points
     */
    private static double windowFunction(double normalizedArcLength) {
        if (normalizedArcLength < 0.15) {
            return smoothstep(0.0, 0.15, normalizedArcLength);
        } else if (normalizedArcLength > 0.85) {
            return smoothstep(1.0, 0.85, normalizedArcLength);
        } else {
            return 1.0;
        }
    }
    
    /**
     * Generate smooth continuous noise using cosine interpolation
     */
    private static double generateSmoothNoise(double normalizedArcLength, int seed, int numKeyPoints) {
        double[] keyValues = new double[numKeyPoints + 1];
        for (int i = 0; i <= numKeyPoints; i++) {
            keyValues[i] = pseudoRandom(i, seed, 0) * 2.0 - 1.0;
        }
        
        double scaledArcLength = normalizedArcLength * numKeyPoints;
        int idx = (int)scaledArcLength;
        
        if (idx >= numKeyPoints) {
            idx = numKeyPoints - 1;
        }
        
        double frac = scaledArcLength - idx;
        double smoothFrac = (1.0 - Math.cos(frac * Math.PI)) / 2.0;
        
        return keyValues[idx] * (1.0 - smoothFrac) + keyValues[idx + 1] * smoothFrac;
    }
    
    /**
     * Improved deterministic pseudo-random number generator
     */
    private static double pseudoRandom(int i, int j, int seed) {
        long hash = ((long)i * 2654435761L + (long)j * 805459861L + (long)seed * 1597334677L);
        hash = hash ^ (hash >> 16);
        return (double)((hash & 0xFFFFFF)) / 16777216.0;  // 24-bit range: 0.0 to 1.0
    }
}
