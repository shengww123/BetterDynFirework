package com.betterdynfirework.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

/**
 * 自定义发光粒子类
 *
 * 功能：
 * - 颜色渐变（从起始颜色到结束颜色）
 * - 粒子发光（在黑暗中可见）
 * - 可控速度
 * - 可控生命周期
 *
 * 参考：Fabric官方Wiki粒子教程
 */
@Environment(EnvType.CLIENT)
public class CustomGlowParticle extends SingleQuadParticle {

    // 物理系统参数（重力现在是实例变量，每个粒子可配置）

    // 起始颜色（归一化到0-1范围）
    private final float startRed;
    private final float startGreen;
    private final float startBlue;

    // 结束颜色（归一化到0-1范围）
    private final float endRed;
    private final float endGreen;
    private final float endBlue;

    // 初始大小（用于大小渐变）
    private final float initialScale;

    // 初始速度（用于物理计算）
    private final double initialVelocityX;
    private final double initialVelocityY;
    private final double initialVelocityZ;

    // 粒子质量（可配置，不同烟花类型使用不同质量）
    private final double particleMass;

    // 空气阻力系数（可配置，不同烟花类型使用不同阻力）
    private final double airResistance;

    // 重力加速度（可配置，不同粒子类型使用不同重力）
    // 注意：此字段隐藏了父类 Particle 的 protected float gravity（原版重力倍率，保持默认值 0.0f 即关闭原版重力）
    private final double gravity;

    // trajectoryTime字段（保留以兼容网络传输，但不使用）
    private final double trajectoryTime;

    /**
     * 构造函数
     *
     * @param level 客户端世界
     * @param x X坐标
     * @param y Y坐标
     * @param z Z坐标
     * @param vx X轴速度
     * @param vy Y轴速度
     * @param vz Z轴速度
     * @param startR 起始红色值(0-255)
     * @param startG 起始绿色值(0-255)
     * @param startB 起始蓝色值(0-255)
     * @param endR 结束红色值(0-255)
     * @param endG 结束绿色值(0-255)
     * @param endB 结束蓝色值(0-255)
     * @param lifetime 生命周期(ticks)
     * @param mass 粒子质量(kg)
     * @param airResistance 空气阻力系数(kg/s)
     * @param gravity 重力加速度(m/s²)
     * @param size 粒子大小
     * @param trajectoryTime 轨迹时间(s)，用于独立物理计算
     * @param sprite 粒子贴图（26.4 SingleQuadParticle 构造函数要求非空）
     */
    public CustomGlowParticle(ClientLevel level, double x, double y, double z,
                              double vx, double vy, double vz,
                              int startR, int startG, int startB,
                              int endR, int endG, int endB,
                              int lifetime,
                              double mass,
                              double airResistance,
                              double gravity,
                              double size,
                              double trajectoryTime,
                              TextureAtlasSprite sprite) {
        super(level, x, y, z, vx, vy, vz, sprite);

        // 使用传入的粒子物理参数
        this.particleMass = mass;
        this.airResistance = airResistance;
        this.gravity = gravity;
        this.trajectoryTime = trajectoryTime; // 保留但不使用

        // 保存初始速度（用于物理计算）
        this.initialVelocityX = vx;
        this.initialVelocityY = vy;
        this.initialVelocityZ = vz;

        // 设置速度
        this.xd = vx;
        this.yd = vy;
        this.zd = vz;

        // 归一化颜色值（0-255 -> 0.0-1.0）
        this.startRed = startR / 255.0f;
        this.startGreen = startG / 255.0f;
        this.startBlue = startB / 255.0f;

        this.endRed = endR / 255.0f;
        this.endGreen = endG / 255.0f;
        this.endBlue = endB / 255.0f;

        // 设置初始颜色
        this.rCol = this.startRed;
        this.gCol = this.startGreen;
        this.bCol = this.startBlue;

        // 设置生命周期
        this.lifetime = lifetime;

        // 设置粒子大小
        this.initialScale = (float)size;
        this.quadSize = this.initialScale;

        // 设置初始透明度（完全不透明）
        this.alpha = 1.0f;

        // 禁用原版重力系统（我们使用自定义物理）
        // 注意：26.4 中 Particle 已无 gravityStrength 字段；父类的 gravity 字段默认为 0.0f（原版重力倍率为0），无需赋值
    }

    /**
     * 每帧更新粒子
     * 实现真实物理系统（重力+空气阻力）、颜色渐变、透明度渐变和大小渐变
     * 其他逻辑（位置更新、年龄增长等）由父类处理
     */
    @Override
    public void tick() {
        // ====== 真实物理系统 ======
        // 使用简单的速度积分方法，让父类处理位置更新

        // 物理参数（全部使用实例变量，每个粒子可配置）
        double m = this.particleMass;
        double k = this.airResistance;
        double g = this.gravity;

        // 【重要】速度单位约定：
        // - initialVelocityX/Y/Z 单位：blocks/s（构造函数传入的单位）
        // - this.xd/yd/zd 单位：blocks/tick（Minecraft父类要求的单位）
        // - 转换关系：1 blocks/s = 0.05 blocks/tick（因为1秒=20ticks）

        // 计算经过的时间（秒）
        double t = this.age / 20.0;  // age是tick数，转换为秒

        // 计算指数衰减因子
        double expFactor = Math.exp(-k * t / m);

        // 【水平方向】仅受空气阻力影响
        // 物理公式: v(t) = v0 * exp(-k*t/m)  [单位: blocks/s]
        // 转换为Minecraft单位: velocity = v(t) / 20.0  [单位: blocks/tick]
        double vx_blocksPerSec = this.initialVelocityX * expFactor;
        double vz_blocksPerSec = this.initialVelocityZ * expFactor;
        this.xd = vx_blocksPerSec / 20.0;
        this.zd = vz_blocksPerSec / 20.0;

        // 【垂直方向】受重力和空气阻力影响
        // 物理公式: v(t) = (v0 + m*g/k) * exp(-k*t/m) - m*g/k  [单位: blocks/s]
        // 终端速度: v_terminal = -m*g/k  [单位: blocks/s]
        double vy_blocksPerSec = (this.initialVelocityY + m * g / k) * expFactor - m * g / k;
        this.yd = vy_blocksPerSec / 20.0;

        // 调用父类的tick处理基础逻辑（位置、年龄、prevPos等）
        // 父类会使用上面计算的velocity移动粒子
        super.tick();

        // 计算生命周期进度因子（0.0 -> 1.0）
        float lerpFactor = (float) this.age / (float) this.lifetime;

        // 【颜色渐变】线性插值计算当前颜色
        this.rCol = lerp(lerpFactor, this.startRed, this.endRed);
        this.gCol = lerp(lerpFactor, this.startGreen, this.endGreen);
        this.bCol = lerp(lerpFactor, this.startBlue, this.endBlue);

        // 【透明度渐变】从1.0渐变到0.5（半透明，不完全消失）
        this.alpha = 1.0f - (lerpFactor * 0.5f);

        // 【大小渐变】从初始大小逐渐缩小到0
        this.quadSize = this.initialScale * (1.0f - lerpFactor);
    }

    /**
     * 线性插值函数
     *
     * @param t 插值因子 (0.0 - 1.0)
     * @param start 起始值
     * @param end 结束值
     * @return 插值结果
     */
    private float lerp(float t, float start, float end) {
        return start + t * (end - start);
    }

    /**
     * 获取粒子亮度（动态亮度补偿）
     * 根据颜色的感知亮度动态调整粒子亮度值，解决光影包对低亮度颜色（如纯蓝色）的过滤问题
     *
     * @param partialTick 部分刻参数（光照插值）
     * @return 亮度值（根据感知亮度动态调整）
     */
    @Override
    protected int getLightCoords(float partialTick) {
        // 计算当前颜色的感知亮度（使用标准感知亮度公式）
        // Luminance = 0.299*R + 0.587*G + 0.114*B
        // 人眼对绿光最敏感，对蓝光最不敏感
        float luminance = 0.299f * this.rCol + 0.587f * this.gCol + 0.114f * this.bCol;

        // 动态亮度补偿策略（针对光影包优化）：
        // - 极低感知亮度（< 0.15）：纯蓝色等，使用最大亮度15
        // - 低感知亮度（0.15-0.3）：深色系，使用亮度15
        // - 高感知亮度（>= 0.3）：红色、绿色、黄色等，使用正常亮度13

        if (luminance < 0.3f) {
            // 低感知亮度（< 0.3）：蓝色、深紫色、深色系等
            // 使用最大亮度确保在光影下可见（特别是AcademyCustom色调映射器）
            return 0xF000F0;  // 亮度15（天空光15，方块光15）
        } else {
            // 中高感知亮度（>= 0.3）：红色、绿色、黄色等
            // 使用正常亮度避免过度曝光
            return 0xD000D0;  // 亮度13（天空光13，方块光13）
        }
    }

    /**
     * 获取粒子渲染层
     * 返回TRANSLUCENT使粒子半透明
     * （26.4 中 getType()/ParticleTextureSheet 已移除，渲染类型由 getGroup() 固定返回 SINGLE_QUADS）
     */
    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    /**
     * 粒子工厂类
     * 用于创建CustomGlowParticle实例
     */
    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Factory(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level,
                                       double x, double y, double z,
                                       double vx, double vy, double vz,
                                       RandomSource random) {
            // 注意：这个方法用于原版粒子生成
            // 我们的粒子是通过网络数据包创建的，所以这里创建一个默认实例
            // 使用爆炸粒子的默认物理参数
            CustomGlowParticle particle = new CustomGlowParticle(
                level, x, y, z, vx, vy, vz,
                255, 255, 255,  // 默认白色
                255, 255, 255,  // 默认白色
                20,             // 默认1秒生命周期
                0.02,           // 默认质量（爆炸粒子）
                3.0,            // 默认空气阻力（爆炸粒子）
                9.8,            // 默认重力（标准重力）
                0.3,            // 默认大小
                0.0,            // 默认trajectoryTime=0
                this.sprites.first()
            );
            particle.setSpriteFromAge(this.sprites);
            return particle;
        }

        /**
         * 创建自定义粒子实例（带完整参数）
         * 供网络数据包处理器调用
         */
        public Particle createParticle(ClientLevel level,
                                       double x, double y, double z,
                                       double vx, double vy, double vz,
                                       int startR, int startG, int startB,
                                       int endR, int endG, int endB,
                                       int lifetime,
                                       double mass,
                                       double airResistance,
                                       double gravity,
                                       double size,
                                       double trajectoryTime) {
            CustomGlowParticle particle = new CustomGlowParticle(
                level, x, y, z, vx, vy, vz,
                startR, startG, startB,
                endR, endG, endB,
                lifetime,
                mass,
                airResistance,
                gravity,
                size,
                trajectoryTime,
                this.sprites.first()
            );

            // Set sprite from sprite set
            // Texture is registered in BetterDynFireworkClient.registerParticleTextures()
            particle.setSpriteFromAge(this.sprites);

            return particle;
        }
    }
}
