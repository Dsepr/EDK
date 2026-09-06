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

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.content.animation.EDGDeviceAnimations;
import top.r3944realms.eroticdungeongame.content.animation.IEDGAnimation;
import top.r3944realms.eroticdungeongame.content.block.FurnitureShapeType;
import top.r3944realms.eroticdungeongame.content.block.type.*;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;
import top.r3944realms.eroticdungeongame.core.register.EDGEntities;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public enum SeatTypes implements ISeatType {

    CUFF_BED(new SeatTypeConfig.Builder(FurnitureShapeType.HORIZONTAL_DOUBLE, "cuff_bed", CuffBedBlock.class)
            .offset(-0.5d, -0.2d, 0.75d)
            .playerBB(new AABB(0, 0, 0, 1, 1, 1))
            .eyeHeight(0.25f)
            .firstModelOffset(new Vec3(0, 0, -0.2))
            .build()),

    IRON_CAGE(new SeatTypeConfig.Builder(FurnitureShapeType.VERTICAL_DOUBLE, "iron_cage", IronCageBlock.class)
            .offset(-0.5d, -0.1d, 0.5d)
            .build()),

    RACK(new SeatTypeConfig.Builder(FurnitureShapeType.HORIZONTAL_TRIPLE, "rack", RackBlock.class)
            .offset(-0.5d, 0.0d, 1.4d)
            .playerBB(new AABB(0, 0, 0, 1, 1, 1))
            .eyeHeight(0.25f)
            .build()),

    CRUX(new SeatTypeConfig.Builder(FurnitureShapeType.CRUX, "crux", CruxBlock.class)
            .offset(0.5d, -0.15d, -0.8d)
            .oppositeDirection(true)
            .playerBB(new AABB(0, 0, 0, 0.32, 1.85, 0.32))
            .firstModelOffset(new Vec3(0, 0, -0.2))
            .build()),

    PETRINE_CROSS(new SeatTypeConfig.Builder(FurnitureShapeType.PETRINE_CROSS, "petrine_cross", PetrineCrossBlock.class)
            .offset(0.5d, -0.2d, -0.8d)
            .oppositeDirection(true)
            .playerBB(new AABB(0, 0, 0, 0.32, 1.85, 0.32))
            .firstModelOffset(new Vec3(0, 0, -0.2))
            .build()),

    X_CROSS(new SeatTypeConfig.Builder(FurnitureShapeType.VERTICAL_DOUBLE, "x_cross", XCrossBlock.class)
            .offset(0.5d, -0.15d, -0.8d)
            .oppositeDirection(true)
            .playerBB(new AABB(0, 0, 0, 0.32, 1.85, 0.32))
            .firstModelOffset(new Vec3(0, 0, -0.2))
            .build()),

    SPANISH_DONKEY(new SeatTypeConfig.Builder(FurnitureShapeType.NORMAL, "spanish_donkey", SpanishDonkeyBlock.class)
            .offset(-0.5d, 0.1d, 0.5d)
            .yawOffset(90.0f)
            .eyeHeight(0.75f)
            .firstModelOffset(new Vec3(-0.25, 0, 0))
            .build()),

    PILLORY(new SeatTypeConfig.Builder(FurnitureShapeType.VERTICAL_DOUBLE, "pillory", PilloryBlock.class)
            .offset(-0.5d, -0.2d, 1.05d)
            .playerBB(new AABB(0, 0, 0, 0.4, 1.25, 0.4))
            .eyeHeight(0.65f)
            .addCustomParameter("SignArmorPitch", 90f)
            .build()),

    WALL_RACK(new SeatTypeConfig.Builder(FurnitureShapeType.OVERRIDE_VERTICAL_TRIPLE, "wall_rack", WallRackBlock.class)
            .offset(0.5d, -1.5d, -0.8d)
            .oppositeDirection(true)
            .playerBB(new AABB(0, 0, 0, 0.32, 1.85, 0.32))
            .firstModelOffset(new Vec3(0, 0, -0.2))
            .build()),

    CUFF_POLE(new SeatTypeConfig.Builder(FurnitureShapeType.VERTICAL_DOUBLE, "cuff_pole", CuffPoleBlock.class)
            .offset(0.5d, -0.1d, -0.3d)
            .oppositeDirection(true)
            .firstModelOffset(new Vec3(0, 0, -0.2))
            .build()),

    PRONE_BENCH(new SeatTypeConfig.Builder(FurnitureShapeType.NORMAL, "prone_bench", ProneBenchBlock.class)
            .offset(0.5d, 0.10d, -0.7d)
            .oppositeDirection(true)
            .playerBB(new AABB(0, 0, 0, 1, 1, 1))
            .firstModelOffset(new Vec3(0, 0, -0.2))
            .addCustomParameter("SignArmorPitch", 90f)
            .build()),

    HANGING_POST(new SeatTypeConfig.Builder(FurnitureShapeType.VERTICAL_TRIPLE, "hanging_post", HangingPostBlock.class)
            .offset(0.5d, 0.0d, -0.2d)
            .oppositeDirection(true)
            .playerBB(new AABB(0, 0, 0, 1, 2, 1))
            .firstModelOffset(new Vec3(0, 0, -0.1))
            .addCustomParameter("SignArmorPitch", 40f)
            .build()),

    DISPLAY_RACK(new SeatTypeConfig.Builder(FurnitureShapeType.VERTICAL_DOUBLE, "display_rack", DisplayRackBlock.class)
            .offset(0.5d, 0.0d, -0.5d)
            .oppositeDirection(true)
            .firstModelOffset(new Vec3(0, 0, -0.1))
            .build()),

    GLASS_DISPLAY_RACK(new SeatTypeConfig.Builder(FurnitureShapeType.VERTICAL_DOUBLE, "glass_display_rack", GlassDisplayRackBlock.class)
            .offset(-0.5d, -0.2d, 0.5d)
            .build()),

    METAL_FRAME(new SeatTypeConfig.Builder(FurnitureShapeType.HOLLOW_FRAME_3x3, "metal_frame", MetalFrameBlock.class)
            .offset(0.5d, 0.2d, -0.95d)
            .oppositeDirection(true)
            .firstModelOffset(new Vec3(0, 0.05, -0.2))
            .build()),

    PRONE_POSITION_LIMB_RESTRAINT(new SeatTypeConfig.Builder(FurnitureShapeType.HORIZONTAL_DOUBLE, "prone_position_limb_restraint", PronePositionLimbRestraintBlock.class)
            .offset(0.5d, -0.1d, 0.1d)
            .oppositeDirection(true)
            .playerBB(new AABB(0, 0, 0, 1, 1, 1))
            .firstModelOffset(new Vec3(0, 0.08d, 0))
            .addCustomParameter("SignArmorPitch", 60f)
            .build()),

    KNEEL_DISPLAY_RACK(new SeatTypeConfig.Builder(FurnitureShapeType.VERTICAL_DOUBLE, "kneel_display_rack", KneelDisplayRackBlock.class)
            .offset(0.5d, -0.3d, -0.35d)
            .firstModelOffset(new Vec3(0, 0, -0.2))
            .oppositeDirection(true)
            .build());

    private final SeatTypeConfig config;
    private final Map<ISeatType, IEDGAnimation> cache = new WeakHashMap<>();

    public static final SeatTypeRegistry REGISTRY = new SeatTypeRegistry();

    private static void register(ISeatType seatType) {
        REGISTRY.register(seatType, EDGEntities.SEAT);
    }

    static {
        register(CUFF_BED);
        register(IRON_CAGE);
        register(RACK);
        register(SPANISH_DONKEY);
        register(CRUX);
        register(PETRINE_CROSS);
        register(X_CROSS);
        register(PILLORY);
        register(WALL_RACK);
        register(CUFF_POLE);
        register(PRONE_BENCH);
        register(HANGING_POST);
        register(DISPLAY_RACK);
        register(GLASS_DISPLAY_RACK);
        register(METAL_FRAME);
        register(PRONE_POSITION_LIMB_RESTRAINT);
        register(KNEEL_DISPLAY_RACK);
    }

    SeatTypes(SeatTypeConfig config) {
        this.config = config;
    }

    @Override
    public FurnitureShapeType getFurnitureShapeType() {
        return config.getFurnitureShapeType();
    }

    @Override
    public boolean isOppositeDirection() {
        return config.isOppositeDirection();
    }

    @Override
    public @NotNull Vec3 getFirstModelOffset() {
        return config.getFirstModelOffset();
    }

    @Override
    public double getOffsetZ() {
        return config.getOffsetZ();
    }

    @Override
    public double getOffsetY() {
        return config.getOffsetY();
    }

    @Override
    public double getOffsetX() {
        return config.getOffsetX();
    }

    @Override
    public Class<?> getBlockClass() {
        return config.getBlockClass();
    }

    @Override
    public float getYawOffset() {
        return config.getYawOffset();
    }

    @Override
    public float getEyeHeight() {
        return config.getEyeHeight();
    }

    @Override
    public AABB getPlayerBB() {
        return config.getPlayerBB();
    }

    @Override
    public @Nullable IEDGAnimation getAnimation() {
        IEDGAnimation edgAnimation = cache.get(this);
        if (edgAnimation == null) {
            IEDGAnimation animation = EDGDeviceAnimations.getAnimation(config.getBlockClass());
            if (animation != null) {
                cache.put(this, animation);
                return animation;
            }
            return null;
        }
        return edgAnimation;
    }

    @Override
    @Contract()
    public @NotNull String getName() {
        return config.getRegistryName() + "_seat";
    }

    @Override
    public @NotNull EntityType<SeatEntity> getEntityType() {
        return REGISTRY.getEntityType(this);
    }

    /**
     * 获取配置对象
     */
    public Optional<SeatTypeConfig> getConfig() {
        return Optional.ofNullable(config);
    }
}