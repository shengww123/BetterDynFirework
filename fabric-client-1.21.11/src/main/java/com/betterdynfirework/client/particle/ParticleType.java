package com.betterdynfirework.client.particle;

/**
 * 粒子类型枚举
 * 用于在网络传输中标识不同的粒子类型
 */
public enum ParticleType {
    /**
     * 普通粒子（会随时间缩小）
     */
    NORMAL(0),
    
    /**
     * 恒定大小粒子（不缩小，用于模拟烟花炮弹）
     */
    CONSTANT_SIZE(1);
    
    private final int id;
    
    ParticleType(int id) {
        this.id = id;
    }
    
    public int getId() {
        return id;
    }
    
    /**
     * 从ID获取粒子类型
     * @param id 类型ID
     * @return 对应的粒子类型，如果ID无效则返回NORMAL
     */
    public static ParticleType fromId(int id) {
        for (ParticleType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        return NORMAL;  // 默认返回普通类型
    }
}

