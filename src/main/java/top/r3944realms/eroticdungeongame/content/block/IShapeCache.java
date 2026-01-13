/*
 * *
 *  * Copyright (c) 2026 R3944Realms. All rights reserved.
 *  *
 *  * This work is licensed under the Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License.
 *  * To view a copy of this license, visit http://creativecommons.org/licenses/by-nc-sa/4.0/
 *  * or send a letter to Creative Commons, PO Box 1866, Mountain View, CA 94042, USA.
 *  *
 *  * 本作品采用知识共享署名-非商业性使用-相同方式共享 4.0 国际许可协议进行许可。
 *
 */

package top.r3944realms.eroticdungeongame.content.block;

/**
 * 形状缓存接口
 * 提供形状缓存管理功能
 * @param <M> 形状映射
 */
public interface IShapeCache<M> {
    Object SINGLE = new Object();
    /**
     * 初始化形状缓存
     */
    void initCache();

    /**
     * 获取形状映射
     * @return 方向到形状的映射
     */
    default M getShapeCacheMap() {
        return getShapeCacheMap(SINGLE);
    }

    /**
     * 获取形状映射
     * @param key 键
     * @return 方向到形状的映射
     */
     M getShapeCacheMap(Object key);

    /**
     * 设置形状映射
     * @param shapeMap 方向到形状的映射
     */
    void setShapeCacheMap(M shapeMap);

    /**
     * 重新加载形状缓存
     */
    void reloadShapesCache();

    /**
     * 清理缓存
     */
    default void clearCache() {
        setShapeCacheMap(null);
    }

    /**
     * 检查缓存是否已初始化
     * @return 是否已初始化
     */
    default boolean isCacheInitialized() {
        return isCacheInitialized(SINGLE);
    }

    /**
     * 检查对应key下的缓存是否已初始化
     * @param key 键
     * @return 是否已初始化
     */
    default boolean isCacheInitialized(Object key) {
        return getShapeCacheMap(key) != null;
    }
}
