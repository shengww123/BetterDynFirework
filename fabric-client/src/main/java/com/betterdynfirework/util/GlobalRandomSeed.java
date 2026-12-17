package com.betterdynfirework.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Global Random Seed Manager
 * 全局随机种子管理器
 * 
 * 用于为伪随机算法提供递增的种子值，避免每次生成相同的随机序列
 * 使用AtomicLong确保线程安全
 */
public class GlobalRandomSeed {
    private static final AtomicLong counter = new AtomicLong(System.currentTimeMillis());
    
    /**
     * Get next unique seed value
     * 获取下一个唯一的种子值
     * 
     * @return unique seed value
     */
    public static long next() {
        return counter.getAndIncrement();
    }
    
    /**
     * Get next seed as int (for compatibility with existing code)
     * 获取下一个种子值（int类型，用于兼容现有代码）
     * 
     * @return unique seed value as int
     */
    public static int nextInt() {
        return (int)(counter.getAndIncrement() & 0x7FFFFFFF);
    }
}
