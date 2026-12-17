package com.betterdynfirework.util;

import com.betterdynfirework.client.config.BetterDynFireworkConfig;
import java.util.ArrayList;
import java.util.List;

/**
 * Trajectory Space Sampler - 轨迹空间采样器
 * 
 * 用于将基于时间的轨迹采样转换为基于空间弧长的均匀采样，
 * 解决粒子密度随速度变化的问题（速度快处稀疏，速度慢处密集）。
 * 
 * 核心思路：
 * 1. 预模拟轨迹：用小时间步长模拟完整轨迹，记录位置、速度、累积弧长
 * 2. 空间采样：按可配置弧长间隔（默认0.1格）从轨迹中采样点
 * 3. 时间插值：对每个空间采样点，通过弧长反查对应的时间
 * 4. 分配到tick：将时间转换为tick偏移，生成粒子
 * 
 * 粒子密度配置：
 * - 默认间距：0.1格/粒子
 * - 可通过客户端配置文件或/dfconfig命令调整
 * - 间距越小粒子越密集（更美观但更卡），间距越大粒子越稀疏（更流畅）
 * 
 * 物理模型（带空气阻力的抛体运动）：
 * vx(t) = vx0 * exp(-kt/m)
 * vy(t) = (vy0 + mg/k) * exp(-kt/m) - mg/k
 * vz(t) = vz0 * exp(-kt/m)
 * 
 * x(t) = x0 + (vx0*m/k) * (1 - exp(-kt/m))
 * y(t) = y0 - (mg*t/k) + (vy0 + mg/k) * (m/k) * (1 - exp(-kt/m))
 * z(t) = z0 + (vz0*m/k) * (1 - exp(-kt/m))
 */
public class TrajectorySpaceSampler {
    
    // 预模拟时间步长：0.005秒（1/4 tick）
    // 足够小以保证弧长计算精度，足够大以保证性能
    private static final double PRE_SIM_DT = 0.005;
    
    /**
     * 获取当前配置的粒子间距
     * @return 粒子间距（格）
     */
    private static double getParticleSpacing() {
        return BetterDynFireworkConfig.getInstance().getParticleSpacing();
    }
    
    /**
     * 轨迹点数据结构 - 预模拟阶段使用
     */
    public static class TrajectoryPoint {
        public double time;        // 时间 (s)
        public double x, y, z;     // 位置 (blocks)
        public double vx, vy, vz;  // 速度 (blocks/s)
        public double arcLength;   // 从起点到此点的累积弧长 (blocks)
        
        public TrajectoryPoint(double time, double x, double y, double z, 
                              double vx, double vy, double vz, double arcLength) {
            this.time = time;
            this.x = x;
            this.y = y;
            this.z = z;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.arcLength = arcLength;
        }
    }
    
    /**
     * 采样点数据结构 - 空间采样后用于生成粒子
     */
    public static class SampledPoint {
        public double time;        // 对应时间 (s)
        public int tickOffset;     // 对应tick偏移
        public double x, y, z;     // 位置 (blocks)
        public double vx, vy, vz;  // 速度 (blocks/s) - 用于计算spark方向等
        public double perturbVx, perturbVy, perturbVz;  // 扰动速度 (blocks/s)
        
        public SampledPoint(double time, int tickOffset, double x, double y, double z,
                           double vx, double vy, double vz) {
            this.time = time;
            this.tickOffset = tickOffset;
            this.x = x;
            this.y = y;
            this.z = z;
            this.vx = vx;
            this.vy = vy;
            this.vz = vz;
            this.perturbVx = 0.0;
            this.perturbVy = 0.0;
            this.perturbVz = 0.0;
        }
    }
    
    /**
     * 轨迹结果数据结构 - 包含采样点和实际终止坐标
     */
    public static class TrajectoryResult {
        public List<SampledPoint> sampledPoints;  // 采样点列表
        public double actualEndX, actualEndY, actualEndZ;  // 实际终止坐标
        public double actualEndVx, actualEndVy, actualEndVz;  // 实际终止速度
        
        public TrajectoryResult(List<SampledPoint> sampledPoints,
                               double actualEndX, double actualEndY, double actualEndZ,
                               double actualEndVx, double actualEndVy, double actualEndVz) {
            this.sampledPoints = sampledPoints;
            this.actualEndX = actualEndX;
            this.actualEndY = actualEndY;
            this.actualEndZ = actualEndZ;
            this.actualEndVx = actualEndVx;
            this.actualEndVy = actualEndVy;
            this.actualEndVz = actualEndVz;
        }
    }
    
    /**
     * 预模拟轨迹 - 使用小时间步长模拟完整轨迹
     * 
     * @param vx0, vy0, vz0 初始速度 (blocks/s)
     * @param x0, y0, z0 起始位置 (blocks)
     * @param duration 轨迹持续时间 (s)
     * @param k 空气阻力系数 (kg/s)
     * @param m 质量 (kg)
     * @param g 重力加速度 (m/s²)
     * @return 轨迹点列表，包含时间、位置、速度、累积弧长
     */
    public static List<TrajectoryPoint> preSimulateTrajectory(
        double vx0, double vy0, double vz0,
        double x0, double y0, double z0,
        double duration,
        double k, double m, double g
    ) {
        List<TrajectoryPoint> trajectory = new ArrayList<>();
        
        double time = 0;
        double prevX = x0, prevY = y0, prevZ = z0;
        double cumulativeArcLength = 0;
        
        // 添加起点
        trajectory.add(new TrajectoryPoint(0, x0, y0, z0, vx0, vy0, vz0, 0));
        
        // 用小时间步长模拟轨迹
        while (time <= duration) {
            time += PRE_SIM_DT;
            
            // 计算当前时刻的速度（物理公式）
            double vx = vx0 * Math.exp(-k * time / m);
            double vz = vz0 * Math.exp(-k * time / m);
            double vy = (vy0 + m * g / k) * Math.exp(-k * time / m) - m * g / k;
            
            // 计算当前时刻的位置（物理公式）
            double x = x0 + (vx0 * m / k) * (1 - Math.exp(-k * time / m));
            double z = z0 + (vz0 * m / k) * (1 - Math.exp(-k * time / m));
            double y = y0 - (m * g * time / k) + (vy0 + m * g / k) * (m / k) * (1 - Math.exp(-k * time / m));
            
            // 计算此段的弧长（欧几里得距离）
            double dx = x - prevX;
            double dy = y - prevY;
            double dz = z - prevZ;
            double segmentLength = Math.sqrt(dx * dx + dy * dy + dz * dz);
            
            // 累积弧长
            cumulativeArcLength += segmentLength;
            
            // 添加轨迹点
            trajectory.add(new TrajectoryPoint(time, x, y, z, vx, vy, vz, cumulativeArcLength));
            
            // 更新前一个点
            prevX = x;
            prevY = y;
            prevZ = z;
        }
        
        return trajectory;
    }
    
    /**
     * 线性插值辅助函数
     * 
     * @param t 目标参数值
     * @param t0 起始参数值
     * @param t1 结束参数值
     * @param v0 起始数值
     * @param v1 结束数值
     * @return 插值结果
     */
    private static double interpolateLinear(double t, double t0, double t1, double v0, double v1) {
        if (Math.abs(t1 - t0) < 1e-9) {
            return v0;
        }
        double ratio = (t - t0) / (t1 - t0);
        return v0 + ratio * (v1 - v0);
    }
    
    /**
     * 根据目标弧长在两个轨迹点之间插值
     * 
     * @param targetArcLength 目标弧长
     * @param p0 前一个轨迹点
     * @param p1 后一个轨迹点
     * @return 插值后的采样点
     */
    private static SampledPoint interpolatePoint(double targetArcLength, TrajectoryPoint p0, TrajectoryPoint p1) {
        // 根据弧长线性插值时间、位置、速度
        double time = interpolateLinear(targetArcLength, p0.arcLength, p1.arcLength, p0.time, p1.time);
        double x = interpolateLinear(targetArcLength, p0.arcLength, p1.arcLength, p0.x, p1.x);
        double y = interpolateLinear(targetArcLength, p0.arcLength, p1.arcLength, p0.y, p1.y);
        double z = interpolateLinear(targetArcLength, p0.arcLength, p1.arcLength, p0.z, p1.z);
        double vx = interpolateLinear(targetArcLength, p0.arcLength, p1.arcLength, p0.vx, p1.vx);
        double vy = interpolateLinear(targetArcLength, p0.arcLength, p1.arcLength, p0.vy, p1.vy);
        double vz = interpolateLinear(targetArcLength, p0.arcLength, p1.arcLength, p0.vz, p1.vz);
        
        // 计算tick偏移（1秒=20ticks）
        int tickOffset = (int)Math.round(time * 20.0);
        
        return new SampledPoint(time, tickOffset, x, y, z, vx, vy, vz);
    }
    
    /**
     * 按弧长采样轨迹 - 实现空间均匀分布
     * 
     * @param trajectory 预模拟的轨迹点列表
     * @param spacing 采样间隔（弧长，单位：blocks）
     * @return 空间均匀采样的点列表
     */
    public static List<SampledPoint> sampleByArcLength(List<TrajectoryPoint> trajectory, double spacing) {
        List<SampledPoint> sampledPoints = new ArrayList<>();
        
        if (trajectory.isEmpty()) {
            return sampledPoints;
        }
        
        // 获取轨迹总长度
        double totalArcLength = trajectory.get(trajectory.size() - 1).arcLength;
        
        // 边界情况：轨迹极短（< spacing）
        if (totalArcLength < spacing) {
            // 至少生成起点和终点
            TrajectoryPoint start = trajectory.get(0);
            TrajectoryPoint end = trajectory.get(trajectory.size() - 1);
            sampledPoints.add(new SampledPoint(start.time, 0, start.x, start.y, start.z, 
                                              start.vx, start.vy, start.vz));
            sampledPoints.add(new SampledPoint(end.time, (int)Math.round(end.time * 20.0), 
                                              end.x, end.y, end.z, end.vx, end.vy, end.vz));
            return sampledPoints;
        }
        
        // 按spacing间隔采样
        double currentArcLength = 0;
        int trajectoryIndex = 0;
        
        while (currentArcLength <= totalArcLength) {
            // 找到包含currentArcLength的轨迹段
            while (trajectoryIndex < trajectory.size() - 1 && 
                   trajectory.get(trajectoryIndex + 1).arcLength < currentArcLength) {
                trajectoryIndex++;
            }
            
            // 边界检查
            if (trajectoryIndex >= trajectory.size() - 1) {
                break;
            }
            
            // 在当前段内插值
            TrajectoryPoint p0 = trajectory.get(trajectoryIndex);
            TrajectoryPoint p1 = trajectory.get(trajectoryIndex + 1);
            
            SampledPoint sampledPoint = interpolatePoint(currentArcLength, p0, p1);
            sampledPoints.add(sampledPoint);
            
            // 前进到下一个采样点
            currentArcLength += spacing;
        }
        
        return sampledPoints;
    }
    
    /**
     * 便捷方法：直接生成空间均匀采样的轨迹
     * 
     * 合并 preSimulateTrajectory() + sampleByArcLength() 两个步骤，
     * 供各烟花类直接调用。
     * 
     * @param vx0, vy0, vz0 初始速度 (blocks/s)
     * @param x0, y0, z0 起始位置 (blocks)
     * @param duration 轨迹持续时间 (s)
     * @param k 空气阻力系数 (kg/s)
     * @param m 质量 (kg)
     * @param g 重力加速度 (m/s²)
     * @param spacing 采样间隔（默认0.1 blocks）
     * @return 空间均匀采样的点列表，可直接用于生成粒子
     */
    public static List<SampledPoint> generateSampledTrajectory(
        double vx0, double vy0, double vz0,
        double x0, double y0, double z0,
        double duration,
        double k, double m, double g,
        double spacing
    ) {
        // 1. 预模拟轨迹
        List<TrajectoryPoint> trajectory = preSimulateTrajectory(
            vx0, vy0, vz0, x0, y0, z0, duration, k, m, g
        );
        
        // 2. 空间采样
        return sampleByArcLength(trajectory, spacing);
    }
    
    /**
     * 便捷方法重载：使用配置的粒子间距
     */
    public static List<SampledPoint> generateSampledTrajectory(
        double vx0, double vy0, double vz0,
        double x0, double y0, double z0,
        double duration,
        double k, double m, double g
    ) {
        return generateSampledTrajectory(vx0, vy0, vz0, x0, y0, z0, duration, k, m, g, getParticleSpacing());
    }
    
    // ==================== 随机偏移系统 ====================
    
    /**
     * 伪随机数生成器（用于随机偏移）
     */
    private static double pseudoRandom(int i, int j, int seed) {
        long hash = ((long)i * 2654435761L + (long)j * 805459861L + (long)seed * 1597334677L);
        hash = hash ^ (hash >> 16);
        return ((hash & 0xFFFFFF) - 8388608) / 8388808.0;  // 范围：-1.0 到 1.0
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
     * Window function: ensures no perturbation at trajectory start and end points
     * 
     * Profile:
     * - First 15%: smooth rise from 0 to 1 (launch phase - stable)
     * - Middle 70%: stays at 1 (maximum perturbation)
     * - Last 15%: smooth fall from 1 to 0 (ensures endpoint hits target precisely)
     * 
     * @param normalizedArcLength Normalized arc length (0.0 to 1.0)
     * @return Window factor (0.0 to 1.0)
     */
    private static double windowFunction(double normalizedArcLength) {
        if (normalizedArcLength < 0.15) {
            // First 15%: smooth rise from 0 to 1
            return smoothstep(0.0, 0.15, normalizedArcLength);
        } else if (normalizedArcLength > 0.85) {
            // Last 15%: smooth fall from 1 to 0
            return smoothstep(1.0, 0.85, normalizedArcLength);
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
     * 3. Covering the entire trajectory (0.0 to 1.0)
     * 
     * @param normalizedArcLength Normalized arc length (0.0 to 1.0)
     * @param seed Random seed for reproducibility
     * @param numKeyPoints Number of random key points (12-20 recommended)
     * @return Smooth noise value between -1.0 and 1.0
     */
    private static double generateSmoothNoiseForVelocity(double normalizedArcLength, int seed, int numKeyPoints) {
        // Generate key values at sparse points
        double[] keyValues = new double[numKeyPoints + 1];
        for (int i = 0; i <= numKeyPoints; i++) {
            // Generate random value between -1 and 1
            keyValues[i] = pseudoRandom(i, seed, 0) * 2.0 - 1.0;
        }
        
        // Map normalized arc length to key point index
        double scaledArcLength = normalizedArcLength * numKeyPoints;
        int idx = (int)scaledArcLength;
        
        // Clamp to valid range
        if (idx >= numKeyPoints) {
            idx = numKeyPoints - 1;
        }
        
        // Calculate fractional part for interpolation
        double frac = scaledArcLength - idx;
        
        // Cosine interpolation for smooth transition
        double smoothFrac = (1.0 - Math.cos(frac * Math.PI)) / 2.0;
        
        // Interpolate between adjacent key values
        return keyValues[idx] * (1.0 - smoothFrac) + keyValues[idx + 1] * smoothFrac;
    }
    
    /**
     * 平滑噪声函数（Perlin-like）
     * 
     * @param x 输入值
     * @param seed 随机种子
     * @return 平滑噪声值（-1.0 到 1.0）
     */
    private static double smoothNoise(double x, int seed) {
        int n = (int)Math.floor(x);
        double frac = x - n;
        
        // 平滑插值（Smoothstep）
        double u = frac * frac * (3.0 - 2.0 * frac);
        
        // 伪随机值
        double v1 = pseudoRandom(n, 0, seed);
        double v2 = pseudoRandom(n + 1, 0, seed);
        
        return v1 * (1.0 - u) + v2 * u;
    }
    
    /**
     * 窗函数（发射轨迹专用）
     * 确保起点和终点偏移为0
     * 
     * @param t 当前时间
     * @param duration 总持续时间
     * @return 窗函数值（0.0 到 1.0）
     */
    private static double launchWindow(double t, double duration) {
        return Math.sin(Math.PI * t / duration);
    }
    
    /**
     * 生成平滑的随机位置偏移（使用平滑噪声）
     * 
     * @param normalizedArcLength 归一化弧长 (0.0 to 1.0)
     * @param strength 偏移强度
     * @param useLaunchWindow 是否使用发射窗函数
     * @param numKeyPoints 噪声关键点数量
     * @param seedX X方向种子
     * @param seedY Y方向种子
     * @param seedZ Z方向种子
     * @return 偏移向量
     */
    private static Vec3Offset generateRandomOffsetSmooth(
        double normalizedArcLength,
        double strength,
        boolean useLaunchWindow,
        int numKeyPoints,
        int seedX, int seedY, int seedZ
    ) {
        // 使用平滑噪声生成偏移
        double noiseX = generateSmoothNoiseForVelocity(normalizedArcLength, seedX, numKeyPoints);
        double noiseY = generateSmoothNoiseForVelocity(normalizedArcLength, seedY, numKeyPoints);
        double noiseZ = generateSmoothNoiseForVelocity(normalizedArcLength, seedZ, numKeyPoints);
        
        // 应用窗函数（如果需要）
        double window = useLaunchWindow ? windowFunction(normalizedArcLength) : 1.0;
        
        // 计算偏移
        double offsetX = noiseX * strength * window;
        double offsetY = noiseY * strength * window;
        double offsetZ = noiseZ * strength * window;
        
        return new Vec3Offset(offsetX, offsetY, offsetZ);
    }
    
    /**
     * 生成随机偏移向量
     * 
     * @param time 当前时间
     * @param duration 总持续时间
     * @param strength 偏移强度
     * @param useLaunchWindow 是否使用窗函数（发射轨迹用）
     * @return 偏移向量 (dx, dy, dz)
     */
    private static class Vec3Offset {
        double x, y, z;
        Vec3Offset(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
    
    private static Vec3Offset generateRandomOffset(
        double time,
        double duration,
        double strength,
        boolean useLaunchWindow
    ) {
        // 基础噪声（频率5.0）
        double noiseX = smoothNoise(time * 5.0, 1);
        double noiseY = smoothNoise(time * 5.0, 2);
        double noiseZ = smoothNoise(time * 5.0, 3);
        
        // 应用窗函数（如果需要）
        double window = useLaunchWindow ? launchWindow(time, duration) : 1.0;
        
        // 计算偏移
        double offsetX = noiseX * strength * window;
        double offsetY = noiseY * strength * window;
        double offsetZ = noiseZ * strength * window;
        
        return new Vec3Offset(offsetX, offsetY, offsetZ);
    }
    
    /**
     * 生成带随机偏移的空间均匀采样轨迹
     * 
     * @param vx0, vy0, vz0 初始速度 (blocks/s)
     * @param x0, y0, z0 起始位置 (blocks)
     * @param duration 轨迹持续时间 (s)
     * @param k 空气阻力系数 (kg/s)
     * @param m 质量 (kg)
     * @param g 重力加速度 (m/s²)
     * @param spacing 采样间隔（默认0.1 blocks）
     * @param randomOffsetStrength 随机偏移强度（0表示无偏移）
     * @param useLaunchWindow 是否使用窗函数（发射轨迹用）
     * @return 轨迹结果（包含采样点和实际终止坐标）
     */
    public static TrajectoryResult generateSampledTrajectoryWithOffset(
        double vx0, double vy0, double vz0,
        double x0, double y0, double z0,
        double duration,
        double k, double m, double g,
        double spacing,
        double randomOffsetStrength,
        boolean useLaunchWindow
    ) {
        // 1. 预模拟轨迹
        List<TrajectoryPoint> trajectory = preSimulateTrajectory(
            vx0, vy0, vz0, x0, y0, z0, duration, k, m, g
        );
        
        // 2. 空间采样
        List<SampledPoint> sampledPoints = sampleByArcLength(trajectory, spacing);
        
        // 3. 计算总弧长用于归一化
        double totalArcLength = trajectory.isEmpty() ? 0 : trajectory.get(trajectory.size() - 1).arcLength;
        
        // 4. 如果启用随机偏移，计算扰动速度和位置偏移
        if (randomOffsetStrength > 0 && !sampledPoints.isEmpty()) {
            // 配置参数
            int numKeyPoints = 15;  // 噪声关键点数量
            double perturbStrength = 3.5;  // 扰动强度
            
            // 生成随机种子（基于起始位置）
            int seedVx = ((int)((x0 * 31 + y0 * 17 + z0 * 13) * 2654435761L) & 0xFFFF) ^ ((int)(Math.random() * 65536));
            int seedVz = (((int)((x0 * 31 + y0 * 17 + z0 * 13) * 2654435761L) & 0xFFFF) + 12345) ^ ((int)(Math.random() * 65536));
            int seedOffsetX = ((int)((x0 * 41 + y0 * 23 + z0 * 19) * 2654435761L) & 0xFFFF) ^ ((int)(Math.random() * 65536));
            int seedOffsetY = ((int)((x0 * 37 + y0 * 29 + z0 * 53) * 2654435761L) & 0xFFFF) ^ ((int)(Math.random() * 65536));
            int seedOffsetZ = ((int)((x0 * 43 + y0 * 47 + z0 * 61) * 2654435761L) & 0xFFFF) ^ ((int)(Math.random() * 65536));
            
            // 初始化累积速度变量
            double prevNoiseX = 0.0;
            double prevNoiseZ = 0.0;
            double accumulatedVx = 0.0;
            double accumulatedVz = 0.0;
            
            // 遍历采样点，计算扰动速度和位置偏移
            for (int i = 0; i < sampledPoints.size(); i++) {
                SampledPoint point = sampledPoints.get(i);
                
                // 计算归一化弧长
                double currentArcLength = i * spacing;
                double normalizedArcLength = totalArcLength > 0 ? currentArcLength / totalArcLength : 0;
                
                // 生成平滑噪声（用于速度扰动）
                double noiseX = generateSmoothNoiseForVelocity(normalizedArcLength, seedVx, numKeyPoints);
                double noiseZ = generateSmoothNoiseForVelocity(normalizedArcLength, seedVz, numKeyPoints);
                
                // 计算噪声变化率（导数/加速度）
                double deltaNoiseX = noiseX - prevNoiseX;
                double deltaNoiseZ = noiseZ - prevNoiseZ;
                
                // 累积速度（积分加速度）
                accumulatedVx += deltaNoiseX * perturbStrength * randomOffsetStrength;
                accumulatedVz += deltaNoiseZ * perturbStrength * randomOffsetStrength;
                
                // 应用窗函数
                double window = windowFunction(normalizedArcLength);
                point.perturbVx = accumulatedVx * window;
                point.perturbVz = accumulatedVz * window;
                point.perturbVy = 0.0;  // 垂直方向无扰动
                
                // 更新前一个噪声值
                prevNoiseX = noiseX;
                prevNoiseZ = noiseZ;
                
                // 应用位置偏移（使用平滑噪声）
                Vec3Offset offset = generateRandomOffsetSmooth(
                    normalizedArcLength, randomOffsetStrength, useLaunchWindow,
                    numKeyPoints, seedOffsetX, seedOffsetY, seedOffsetZ
                );
                point.x += offset.x;
                point.y += offset.y;
                point.z += offset.z;
            }
        }
        
        // 5. 计算实际终止坐标（最后一个采样点的位置）
        double actualEndX = x0;
        double actualEndY = y0;
        double actualEndZ = z0;
        double actualEndVx = vx0;
        double actualEndVy = vy0;
        double actualEndVz = vz0;
        
        if (!sampledPoints.isEmpty()) {
            SampledPoint lastPoint = sampledPoints.get(sampledPoints.size() - 1);
            actualEndX = lastPoint.x;
            actualEndY = lastPoint.y;
            actualEndZ = lastPoint.z;
            actualEndVx = lastPoint.vx;
            actualEndVy = lastPoint.vy;
            actualEndVz = lastPoint.vz;
        }
        
        return new TrajectoryResult(
            sampledPoints,
            actualEndX, actualEndY, actualEndZ,
            actualEndVx, actualEndVy, actualEndVz
        );
    }
    
    /**
     * 便捷方法重载：使用配置的粒子间距，带随机偏移
     */
    public static TrajectoryResult generateSampledTrajectoryWithOffset(
        double vx0, double vy0, double vz0,
        double x0, double y0, double z0,
        double duration,
        double k, double m, double g,
        double randomOffsetStrength,
        boolean useLaunchWindow
    ) {
        return generateSampledTrajectoryWithOffset(
            vx0, vy0, vz0, x0, y0, z0, duration, k, m, g,
            getParticleSpacing(), randomOffsetStrength, useLaunchWindow
        );
    }
}

