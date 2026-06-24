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

import java.util.HashMap;
import java.util.Map;

public class SeatTypeConfig implements ISeatTypeConfig {
    private final FurnitureShapeType furnitureShapeType;
    private final String registryName;
    private final Class<?> blockClass;
    private final double offsetX;
    private final double offsetY;
    private final double offsetZ;
    private final float yawOffset;
    private final boolean isOppositeDirection;
    private final AABB playerBB;
    private final float eyeHeight;
    private final Vec3 firstModelOffset;
    private final Map<String, Object> customParameters;

    private SeatTypeConfig(Builder builder) {
        this.furnitureShapeType = builder.furnitureShapeType;
        this.registryName = builder.registryName;
        this.blockClass = builder.blockClass;
        this.offsetX = builder.offsetX;
        this.offsetY = builder.offsetY;
        this.offsetZ = builder.offsetZ;
        this.yawOffset = builder.yawOffset;
        this.isOppositeDirection = builder.isOppositeDirection;
        this.playerBB = builder.playerBB;
        this.eyeHeight = builder.eyeHeight;
        this.firstModelOffset = builder.firstModelOffset;
        this.customParameters = new HashMap<>(builder.customParameters);
    }

    @Override
    public FurnitureShapeType getFurnitureShapeType() {
        return furnitureShapeType;
    }

    @Override
    public String getRegistryName() {
        return registryName;
    }

    @Override
    public Class<?> getBlockClass() {
        return blockClass;
    }

    @Override
    public double getOffsetX() {
        return offsetX;
    }

    @Override
    public double getOffsetY() {
        return offsetY;
    }

    @Override
    public double getOffsetZ() {
        return offsetZ;
    }

    @Override
    public float getYawOffset() {
        return yawOffset;
    }

    @Override
    public boolean isOppositeDirection() {
        return isOppositeDirection;
    }

    @Override
    public AABB getPlayerBB() {
        return playerBB;
    }

    @Override
    public float getEyeHeight() {
        return eyeHeight;
    }

    @Override
    public Vec3 getFirstModelOffset() {
        return firstModelOffset;
    }

    @Override
    public Map<String, Object> getCustomParameters() {
        return customParameters;
    }

    public static class Builder {
        private final FurnitureShapeType furnitureShapeType;
        private final String registryName;
        private final Class<?> blockClass;
        private double offsetX = 0;
        private double offsetY = 0;
        private double offsetZ = 0;
        private float yawOffset = 0;
        private boolean isOppositeDirection = false;
        private AABB playerBB = null;
        private float eyeHeight = -1;
        private Vec3 firstModelOffset = Vec3.ZERO;
        private final Map<String, Object> customParameters = new HashMap<>();

        public Builder(FurnitureShapeType furnitureShapeType, String registryName, Class<?> blockClass) {
            this.furnitureShapeType = furnitureShapeType;
            this.registryName = registryName;
            this.blockClass = blockClass;
        }

        public Builder offset(double x, double y, double z) {
            this.offsetX = x;
            this.offsetY = y;
            this.offsetZ = z;
            return this;
        }

        public Builder yawOffset(float yawOffset) {
            this.yawOffset = yawOffset;
            return this;
        }

        public Builder oppositeDirection(boolean opposite) {
            this.isOppositeDirection = opposite;
            return this;
        }

        public Builder playerBB(AABB playerBB) {
            this.playerBB = playerBB;
            return this;
        }

        public Builder eyeHeight(float eyeHeight) {
            this.eyeHeight = eyeHeight;
            return this;
        }

        public Builder firstModelOffset(Vec3 offset) {
            this.firstModelOffset = offset;
            return this;
        }

        public Builder addCustomParameter(String key, Object value) {
            this.customParameters.put(key, value);
            return this;
        }

        public Builder addCustomParameters(Map<String, Object> params) {
            this.customParameters.putAll(params);
            return this;
        }

        public SeatTypeConfig build() {
            return new SeatTypeConfig(this);
        }
    }
}