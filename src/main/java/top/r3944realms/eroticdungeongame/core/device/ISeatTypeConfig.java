/*
 *  Copyright 2025-2026 R3944Realms
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package top.r3944realms.eroticdungeongame.core.device;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import top.r3944realms.eroticdungeongame.content.block.FurnitureShapeType;

import java.util.Map;

interface ISeatTypeConfig {
    FurnitureShapeType getFurnitureShapeType();
    String getRegistryName();
    Class<?> getBlockClass();
    double getOffsetX();
    double getOffsetY();
    double getOffsetZ();
    float getYawOffset();
    boolean isOppositeDirection();
    AABB getPlayerBB();
    float getEyeHeight();
    Vec3 getFirstModelOffset();

    // 自定义参数列表
    Map<String, Object> getCustomParameters();

    // 泛型方法方便获取特定类型的参数
    default <T> T getCustomParameter(String key, Class<T> type) {
        Object value = getCustomParameters().get(key);
        if (value != null && type.isAssignableFrom(value.getClass())) {
            return type.cast(value);
        }
        return null;
    }

    default <T> T getCustomParameterOrDefault(String key, Class<T> type, T defaultValue) {
        T value = getCustomParameter(key, type);
        return value != null ? value : defaultValue;
    }
}