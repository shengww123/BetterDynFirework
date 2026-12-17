package com.betterdynfirework.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * BetterDynFirework客户端配置管理器
 * 
 * 配置文件位置: .minecraft/config/better-dynfirework-client.json
 * 
 * 配置项说明：
 * - particleSpacing: 粒子间距（单位：格/方块），默认0.1
 *   - 值越小粒子越密集（更美观但更卡）
 *   - 值越大粒子越稀疏（更流畅但不太美观）
 *   - 建议范围：0.05 ~ 0.5
 * - maxParticles: 粒子上限（单位：个），默认65536（已解除原版16384限制）
 *   - 值越大可以同时显示更多粒子（适合大型烟花秀）
 *   - 值越小性能越好但粒子可能被提前清除
 *   - 建议范围：16384 ~ 200000
 */
public class BetterDynFireworkConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("BetterDynFirework/Config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
        .getConfigDir()
        .resolve("better-dynfirework-client.json");
    
    private static BetterDynFireworkConfig INSTANCE = null;
    
    // 配置字段
    private double particleSpacing = 0.1;  // 默认0.1格/粒子
    private int maxParticles = 65536;      // 默认65536个（已解除原版16384限制）
    
    /**
     * 获取配置实例（单例模式）
     */
    public static BetterDynFireworkConfig getInstance() {
        if (INSTANCE == null) {
            INSTANCE = load();
        }
        return INSTANCE;
    }
    
    /**
     * 获取粒子间距配置
     * @return 粒子间距（格）
     */
    public double getParticleSpacing() {
        return particleSpacing;
    }
    
    /**
     * 设置粒子间距并保存
     * @param spacing 粒子间距（格），范围：0.01 ~ 1.0
     * @return 是否设置成功
     */
    public boolean setParticleSpacing(double spacing) {
        if (spacing < 0.01 || spacing > 1.0) {
            LOGGER.warn("Invalid particle spacing value: {}. Must be between 0.01 and 1.0", spacing);
            return false;
        }
        this.particleSpacing = spacing;
        save();
        LOGGER.info("Particle spacing updated to: {} blocks", spacing);
        return true;
    }
    
    /**
     * 获取粒子上限配置
     * @return 粒子上限（个）
     */
    public int getMaxParticles() {
        return maxParticles;
    }
    
    /**
     * 设置粒子上限并保存
     * @param max 粒子上限（个），范围：1000 ~ 1000000
     * @return 是否设置成功
     */
    public boolean setMaxParticles(int max) {
        if (max < 1000 || max > 1000000) {
            LOGGER.warn("Invalid max particles value: {}. Must be between 1000 and 1000000", max);
            return false;
        }
        this.maxParticles = max;
        save();
        LOGGER.info("Max particles updated to: {}", max);
        return true;
    }
    
    /**
     * 从文件加载配置
     */
    private static BetterDynFireworkConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                BetterDynFireworkConfig config = GSON.fromJson(json, BetterDynFireworkConfig.class);
                if (config != null) {
                    LOGGER.info("Loaded BetterDynFirework config from {}", CONFIG_PATH);
                    LOGGER.info("Particle spacing: {} blocks", config.particleSpacing);
                    LOGGER.info("Max particles: {}", config.maxParticles);
                    return config;
                }
                LOGGER.warn("Config file is empty or invalid, using defaults");
            } catch (IOException | RuntimeException e) {
                // 同时捕获 JSON 解析错误（JsonSyntaxException 等 RuntimeException），避免损坏的配置文件导致客户端崩溃
                LOGGER.error("Failed to load config file, using defaults", e);
            }
        } else {
            LOGGER.info("Config file not found, creating default config");
        }
        
        // 创建默认配置
        BetterDynFireworkConfig config = new BetterDynFireworkConfig();
        config.save();
        return config;
    }
    
    /**
     * 保存配置到文件
     */
    private void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            String json = GSON.toJson(this);
            Files.writeString(CONFIG_PATH, json);
            LOGGER.info("Saved BetterDynFirework config to {}", CONFIG_PATH);
        } catch (IOException e) {
            LOGGER.error("Failed to save config file", e);
        }
    }
    
    /**
     * 重置为默认配置
     */
    public void reset() {
        this.particleSpacing = 0.1;
        this.maxParticles = 65536;
        save();
        LOGGER.info("Config reset to defaults");
    }
}


