package com.betterdynfirework.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import java.lang.reflect.Field;

/**
 * 恒定大小粒子类（不缩小）
 *
 * 功能：
 * - 颜色渐变（从起始颜色到结束颜色）
 * - 粒子发光（在黑暗中可见）
 * - 可控速度
 * - 可控生命周期
 * - **大小保持恒定**（与CustomGlowParticle的主要区别）
 *
 * 用途：
 * - 模拟烟花炮弹
 * - 发射轨迹端点的发光物体
 * - 爆炸轨迹端点的发光粒子
 * - 任何需要保持大小不变的发光效果
 */
@Environment(EnvType.CLIENT)
public class ConstantSizeParticle extends SingleQuadParticle {

    // 起始颜色（归一化到0-1范围）
    private final float startRed;
    private final float startGreen;
    private final float startBlue;

    // 结束颜色（归一化到0-1范围）
    private final float endRed;
    private final float endGreen;
    private final float endBlue;

    // 固定大小（不随时间变化）
    private final float constantScale;

    // 初始速度（用于物理计算）
    private final double initialVelocityX;
    private final double initialVelocityY;
    private final double initialVelocityZ;

    // 初始位置（用于解析解位置计算）
    private final double initialX;
    private final double initialY;
    private final double initialZ;

    // 粒子质量（可配置，不同烟花类型使用不同质量）
    private final double particleMass;

    // 空气阻力系数（可配置，不同烟花类型使用不同阻力）
    private final double airResistance;

    // 重力加速度（可配置，不同粒子类型使用不同重力）
    // 注意：此字段隐藏了父类 Particle 的 protected float gravity（原版重力倍率，保持默认值 0.0f 即关闭原版重力）
    private final double gravity;

    // 是否禁用渐出效果（用于闪烁模式）
    private final boolean disableFadeOut;

    // 用于反射访问boundingBox字段的Field对象（缓存以提高性能）
    private static Field boundingBoxField = null;

    // 上一帧位置（用于渲染插值）- 已废弃，改用父类的xo/yo/zo
    // 注意：父类Particle的上一帧位置字段在26.4官方名称为xo/yo/zo
    // 我们通过调用super.tick()来让父类更新xo/yo/zo

    /**
     * 初始化boundingBox字段的反射访问（静态初始化）
     */
    static {
        try {
            // 尝试多个可能的字段名（不同映射/版本可能使用不同的名称；26.4 官方名为 "bb"）
            String[] possibleFieldNames = {"boundingBox", "field_3233", "box", "bb"};

            for (String fieldName : possibleFieldNames) {
                try {
                    boundingBoxField = Particle.class.getDeclaredField(fieldName);
                    boundingBoxField.setAccessible(true);
                    break;
                } catch (NoSuchFieldException e) {
                    // 继续尝试下一个字段名
                }
            }
        } catch (Exception e) {
            // 静默处理，不输出错误信息
        }
    }

    /**
     * 更新粒子的边界框以匹配当前位置
     * 这确保视锥体剔除使用正确的边界框
     */
    private void updateBoundingBox() {
        if (boundingBoxField == null) {
            return; // 如果反射失败，跳过
        }

        try {
            // 创建一个以当前位置为中心的边界框
            // 使用较大的半径（1.0）确保粒子在各个角度都可见
            // 这可以避免视锥体剔除导致的可见性问题
            double radius = 1.0;
            AABB newBoundingBox = new AABB(
                this.x - radius, this.y - radius, this.z - radius,
                this.x + radius, this.y + radius, this.z + radius
            );
            boundingBoxField.set(this, newBoundingBox);
        } catch (IllegalAccessException e) {
            // 静默处理
        }
    }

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
     * @param disableFadeOut 是否禁用渐出
     * @param sprite 粒子贴图（26.4 SingleQuadParticle 构造函数要求非空）
     */
    public ConstantSizeParticle(ClientLevel level, double x, double y, double z,
                                double vx, double vy, double vz,
                                int startR, int startG, int startB,
                                int endR, int endG, int endB,
                                int lifetime,
                                double mass,
                                double airResistance,
                                double gravity,
                                double size,
                                boolean disableFadeOut,
                                TextureAtlasSprite sprite) {
        super(level, x, y, z, vx, vy, vz, sprite);

        // 保存初始位置（用于解析解计算）
        this.initialX = x;
        this.initialY = y;
        this.initialZ = z;

        // 使用传入的粒子物理参数
        this.particleMass = mass;
        this.airResistance = airResistance;
        this.gravity = gravity;
        this.disableFadeOut = disableFadeOut;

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

        // 设置粒子大小（固定，不变化）
        this.constantScale = (float)size;  // 使用传入的size参数
        this.quadSize = this.constantScale;

        // 设置初始透明度（完全不透明）
        this.alpha = 1.0f;

        // 禁用原版重力系统（我们使用自定义物理）
        // 注意：26.4 中 Particle 已无 gravityStrength 字段；父类的 gravity 字段默认为 0.0f（原版重力倍率为0），无需赋值
    }

    /**
     * 每帧更新粒子
     * 使用解析解直接计算位置，确保与轨迹预模拟完美同步
     * 实现真实物理系统（重力+空气阻力）、颜色渐变和透明度渐变
     * **关键：大小保持恒定，不缩小**
     */
    @Override
    public void tick() {
        // 保存当前velocity，然后设为0
        // 这样super.tick()不会移动粒子，prevPos会正确更新为当前位置
        double savedVx = this.xd;
        double savedVy = this.yd;
        double savedVz = this.zd;

        // 将velocity设为0，避免父类移动粒子
        this.xd = 0.0;
        this.yd = 0.0;
        this.zd = 0.0;

        // 先调用父类的tick处理基础逻辑（prevPos、age等）
        // 此时velocity=0，父类不会移动粒子，prevPos会正确更新为当前位置
        super.tick();

        // 恢复velocity（用于我们的解析解计算）
        this.xd = savedVx;
        this.yd = savedVy;
        this.zd = savedVz;

        // 如果粒子已死亡（被父类的边界检查等杀死），不再更新
        // 26.4 中 Particle 的移除标志字段名为 removed（对应旧版 Yarn 的 dead）
        if (this.removed) {
            return;
        }

        // 【关键】用解析解重新计算位置，覆盖父类计算的位置
        // 【修复】使用(age + 1)提前1 tick，补偿MC的插值渲染延迟
        // 这样炮弹粒子会与轨迹粒子同步，不会落后
        double t = (this.age + 1) / 20.0;
        double m = this.particleMass;
        double k = this.airResistance;
        double g = this.gravity;

        double expFactor = Math.exp(-k * t / m);

        // 用解析解直接计算位置（与TrajectorySpaceSampler完全一致）
        this.x = this.initialX + (this.initialVelocityX * m / k) * (1 - expFactor);
        this.z = this.initialZ + (this.initialVelocityZ * m / k) * (1 - expFactor);
        this.y = this.initialY - (m * g * t / k) +
                 (this.initialVelocityY + m * g / k) * (m / k) * (1 - expFactor);

        // 【关键修复】更新边界框以匹配新位置
        // 这确保视锥体剔除使用正确的边界框，解决角度相关的可见性问题
        updateBoundingBox();

        // 更新速度（保持一致性）
        this.xd = this.initialVelocityX * expFactor;
        this.zd = this.initialVelocityZ * expFactor;
        double vTerminal = -m * g / k;
        this.yd = (this.initialVelocityY - vTerminal) * expFactor + vTerminal;

        // 颜色渐变
        float lerpFactor = (float) this.age / (float) this.lifetime;
        this.rCol = lerp(lerpFactor, this.startRed, this.endRed);
        this.gCol = lerp(lerpFactor, this.startGreen, this.endGreen);
        this.bCol = lerp(lerpFactor, this.startBlue, this.endBlue);

        // 渐出效果：在最后1秒（或后半段时间）进行淡出
        // 如果禁用渐出（闪烁模式），则保持完全不透明直到消失
        if (this.disableFadeOut) {
            // 禁用渐出：保持完全不透明和原大小直到消失
            this.alpha = 1.0f;
            this.quadSize = this.constantScale;
        } else {
            // 正常渐出逻辑
            // 计算淡出开始时间：max(maxAge - 20, maxAge / 2)
            int fadeStartAge = Math.max(this.lifetime - 20, this.lifetime / 2);

            if (this.age < fadeStartAge) {
                // 淡出前：保持完全不透明，大小恒定
                this.alpha = 1.0f;
                this.quadSize = this.constantScale;
            } else {
                // 淡出阶段：透明度降低，大小完全缩小到0
                int fadeAge = this.age - fadeStartAge;
                int fadeDuration = this.lifetime - fadeStartAge;
                float fadeFactor = (float) fadeAge / (float) fadeDuration;

                // 透明度：从1.0降到0.0
                this.alpha = 1.0f - fadeFactor;

                // 大小：从constantScale完全缩小到0
                this.quadSize = this.constantScale * (1.0f - fadeFactor);
            }
        }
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
        // - 高感知亮度（>= 0.3）：红色、绿色、黄色等，使用正常亮度14

        if (luminance < 0.3f) {
            // 低感知亮度（< 0.3）：蓝色、深紫色、深色系等
            // 使用最大亮度确保在光影下可见（特别是AcademyCustom色调映射器）
            return 0xF000F0;  // 亮度15（天空光15，方块光15）
        } else {
            // 中高感知亮度（>= 0.3）：红色、绿色、黄色等
            // 使用正常亮度避免过度曝光
            return 0xE000E0;  // 亮度14（天空光14，方块光14）
        }
    }

    /**
     * 获取粒子渲染层
     * 返回TRANSLUCENT使粒子半透明
     * 注：泛光效果主要由光影mod提供，通过高亮度(getLightCoords)实现
     * （26.4 中 getType()/ParticleTextureSheet 已移除，渲染类型由 getGroup() 固定返回 SINGLE_QUADS）
     */
    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    /**
     * 覆盖getBoundingBox方法，返回基于当前位置的边界框
     * 这是解决视锥体剔除问题的关键方法
     */
    @Override
    public AABB getBoundingBox() {
        // 使用较大的半径确保粒子在各个角度都可见
        double radius = 1.0;
        return new AABB(
            this.x - radius, this.y - radius, this.z - radius,
            this.x + radius, this.y + radius, this.z + radius
        );
    }

    /**
     * 粒子工厂类
     * 用于创建ConstantSizeParticle实例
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
            ConstantSizeParticle particle = new ConstantSizeParticle(
                level, x, y, z, vx, vy, vz,
                255, 255, 255,  // 默认白色
                255, 255, 255,  // 默认白色
                20,             // 默认1秒生命周期
                0.02,           // 默认质量（爆炸粒子）
                3.0,            // 默认空气阻力（爆炸粒子）
                9.8,            // 默认重力（标准重力）
                1.0,            // 默认大小
                false,          // 默认启用渐出
                this.sprites.first()
            );
            particle.setSpriteFromAge(this.sprites);
            return particle;
        }

        /**
         * 创建自定义恒定大小粒子实例（带完整参数）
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
                                       boolean disableFadeOut) {
            ConstantSizeParticle particle = new ConstantSizeParticle(
                level, x, y, z, vx, vy, vz,
                startR, startG, startB,
                endR, endG, endB,
                lifetime,
                mass,
                airResistance,
                gravity,
                size,
                disableFadeOut,
                this.sprites.first()
            );

            // Set sprite from sprite set
            // Texture is registered in BetterDynFireworkClient.registerParticleTextures()
            particle.setSpriteFromAge(this.sprites);

            return particle;
        }
    }
}
