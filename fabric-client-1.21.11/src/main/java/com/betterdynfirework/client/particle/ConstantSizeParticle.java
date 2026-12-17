package com.betterdynfirework.client.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.particle.*;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.SimpleParticleType;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.math.Box;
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
public class ConstantSizeParticle extends BillboardParticle {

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
    private final double gravity;
    
    // 是否禁用渐出效果（用于闪烁模式）
    private final boolean disableFadeOut;
    
    // 用于反射访问boundingBox字段的Field对象（缓存以提高性能）
    private static Field boundingBoxField = null;
    
    // 上一帧位置（用于渲染插值）- 已废弃，改用父类的prevPos
    // 注意：父类Particle的prevPos字段在Fabric yarn mapping中字段名可能不同
    // 我们通过调用super.tick()来让父类更新prevPos

    /**
     * 初始化boundingBox字段的反射访问（静态初始化）
     */
    static {
        try {
            // 尝试多个可能的字段名（Yarn映射可能使用不同的名称）
            String[] possibleFieldNames = {"boundingBox", "field_3233", "box"};
            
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
        // 创建一个以当前位置为中心的边界框（radius=1.0），避免视锥体剔除导致的角度相关不可见
        double radius = 1.0;
        this.setBoundingBox(new Box(
            this.x - radius, this.y - radius, this.z - radius,
            this.x + radius, this.y + radius, this.z + radius
        ));
    }

    /**
     * 构造函数
     * 
     * @param world 客户端世界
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
     */
    public ConstantSizeParticle(ClientWorld world, double x, double y, double z,
                                double vx, double vy, double vz,
                                int startR, int startG, int startB,
                                int endR, int endG, int endB,
                                int lifetime,
                                double mass,
                                double airResistance,
                                double gravity,
                                double size,
                                boolean disableFadeOut,
                                Sprite sprite) {
        super(world, x, y, z, vx, vy, vz, sprite);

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
        this.velocityX = vx;
        this.velocityY = vy;
        this.velocityZ = vz;

        // 归一化颜色值（0-255 -> 0.0-1.0）
        this.startRed = startR / 255.0f;
        this.startGreen = startG / 255.0f;
        this.startBlue = startB / 255.0f;

        this.endRed = endR / 255.0f;
        this.endGreen = endG / 255.0f;
        this.endBlue = endB / 255.0f;

        // 设置初始颜色
        this.red = this.startRed;
        this.green = this.startGreen;
        this.blue = this.startBlue;

        // 设置生命周期
        this.maxAge = lifetime;

        // 设置粒子大小（固定，不变化）
        this.constantScale = (float)size;  // 使用传入的size参数
        this.scale = this.constantScale;

        // 设置初始透明度（完全不透明）
        this.alpha = 1.0f;

        // 禁用原版重力系统（我们使用自定义物理）
        this.gravityStrength = 0.0f;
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
        double savedVx = this.velocityX;
        double savedVy = this.velocityY;
        double savedVz = this.velocityZ;
        
        // 将velocity设为0，避免父类移动粒子
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        
        // 先调用父类的tick处理基础逻辑（prevPos、age等）
        // 此时velocity=0，父类不会移动粒子，prevPos会正确更新为当前位置
        super.tick();
        
        // 恢复velocity（用于我们的解析解计算）
        this.velocityX = savedVx;
        this.velocityY = savedVy;
        this.velocityZ = savedVz;
        
        // 如果粒子已死亡（被父类的边界检查等杀死），不再更新
        if (this.dead) {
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
        this.velocityX = this.initialVelocityX * expFactor;
        this.velocityZ = this.initialVelocityZ * expFactor;
        double vTerminal = -m * g / k;
        this.velocityY = (this.initialVelocityY - vTerminal) * expFactor + vTerminal;
        
        // 颜色渐变
        float lerpFactor = (float) this.age / (float) this.maxAge;
        this.red = lerp(lerpFactor, this.startRed, this.endRed);
        this.green = lerp(lerpFactor, this.startGreen, this.endGreen);
        this.blue = lerp(lerpFactor, this.startBlue, this.endBlue);
        
        // 渐出效果：在最后1秒（或后半段时间）进行淡出
        // 如果禁用渐出（闪烁模式），则保持完全不透明直到消失
        if (this.disableFadeOut) {
            // 禁用渐出：保持完全不透明和原大小直到消失
            this.alpha = 1.0f;
            this.scale = this.constantScale;
        } else {
            // 正常渐出逻辑
            // 计算淡出开始时间：max(maxAge - 20, maxAge / 2)
            int fadeStartAge = Math.max(this.maxAge - 20, this.maxAge / 2);
            
            if (this.age < fadeStartAge) {
                // 淡出前：保持完全不透明，大小恒定
                this.alpha = 1.0f;
                this.scale = this.constantScale;
            } else {
                // 淡出阶段：透明度降低，大小完全缩小到0
                int fadeAge = this.age - fadeStartAge;
                int fadeDuration = this.maxAge - fadeStartAge;
                float fadeFactor = (float) fadeAge / (float) fadeDuration;
                
                // 透明度：从1.0降到0.0
                this.alpha = 1.0f - fadeFactor;
                
                // 大小：从constantScale完全缩小到0
                this.scale = this.constantScale * (1.0f - fadeFactor);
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
     * @param tint 色调参数
     * @return 亮度值（根据感知亮度动态调整）
     */
    @Override
    protected int getBrightness(float tint) {
        // 计算当前颜色的感知亮度（使用标准感知亮度公式）
        // Luminance = 0.299*R + 0.587*G + 0.114*B
        // 人眼对绿光最敏感，对蓝光最不敏感
        float luminance = 0.299f * this.red + 0.587f * this.green + 0.114f * this.blue;
        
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
     * 获取粒子类型
     * 返回PARTICLE_SHEET_TRANSLUCENT使粒子半透明
     * 注：泛光效果主要由光影mod提供，通过高亮度(getBrightness)实现
     */
    @Override
    protected BillboardParticle.RenderType getRenderType() {
        return BillboardParticle.RenderType.PARTICLE_ATLAS_TRANSLUCENT;
    }
    
    /**
     * 覆盖getBoundingBox方法，返回基于当前位置的边界框
     * 这是解决视锥体剔除问题的关键方法
     * 
     * 注意：此方法可能在Yarn映射中有不同的名称
     * 如果编译错误，可能需要调整方法名
     */
    @Override
    public Box getBoundingBox() {
        // 使用较大的半径确保粒子在各个角度都可见
        double radius = 1.0;
        return new Box(
            this.x - radius, this.y - radius, this.z - radius,
            this.x + radius, this.y + radius, this.z + radius
        );
    }

    /**
     * 粒子工厂类
     * 用于创建ConstantSizeParticle实例
     */
    @Environment(EnvType.CLIENT)
    public static class Factory implements ParticleFactory<SimpleParticleType> {
        private final SpriteProvider spriteProvider;

        public Factory(SpriteProvider spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientWorld world,
                                       double x, double y, double z,
                                       double vx, double vy, double vz,
                                       Random random) {
            // 注意：这个方法用于原版粒子生成
            // 我们的粒子是通过网络数据包创建的，所以这里创建一个默认实例
            // 使用爆炸粒子的默认物理参数
            ConstantSizeParticle particle = new ConstantSizeParticle(
                world, x, y, z, vx, vy, vz,
                255, 255, 255,  // 默认白色
                255, 255, 255,  // 默认白色
                20,             // 默认1秒生命周期
                0.02,           // 默认质量（爆炸粒子）
                3.0,            // 默认空气阻力（爆炸粒子）
                9.8,            // 默认重力（标准重力）
                1.0,            // 默认大小
                false,          // 默认启用渐出
                this.spriteProvider.getFirst()
            );
            particle.updateSprite(this.spriteProvider);
            return particle;
        }

        /**
         * 创建自定义恒定大小粒子实例（带完整参数）
         * 供网络数据包处理器调用
         */
        public Particle createParticle(ClientWorld world,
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
                world, x, y, z, vx, vy, vz,
                startR, startG, startB,
                endR, endG, endB,
                lifetime,
                mass,
                airResistance,
                gravity,
                size,
                disableFadeOut,
                this.spriteProvider.getFirst()
            );
            
            // Set sprite from sprite provider
            // Texture is registered in BetterDynFireworkClient.registerParticleTextures()
            particle.updateSprite(this.spriteProvider);
            
            return particle;
        }
    }
}

