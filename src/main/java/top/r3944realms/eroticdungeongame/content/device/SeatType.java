/*
 * *
 *  * Copyright (c) 2025 R3944Realms. All rights reserved.
 *  *
 *  * This work is licensed under the Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License.
 *  * To view a copy of this license, visit http://creativecommons.org/licenses/by-nc-sa/4.0/
 *  * or send a letter to Creative Commons, PO Box 1866, Mountain View, CA 94042, USA.
 *  *
 *  * 本作品采用知识共享署名-非商业性使用-相同方式共享 4.0 国际许可协议进行许可。
 *
 */

package top.r3944realms.eroticdungeongame.content.device;

import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.block.FurnitureShapeType;
import top.r3944realms.eroticdungeongame.content.block.type.*;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;
import top.r3944realms.eroticdungeongame.content.register.EDGEntities;

@SuppressWarnings("unused")
public enum SeatType {
    CUFF_BED(FurnitureShapeType.HORIZONTAL_DOUBLE, "cuff_bed", CuffBedBlock.class,  0.0d, 0.0d, 0.0d, 0.0d, true),
    IRON_CAGE(FurnitureShapeType.VERTICAL_DOUBLE, "iron_cage", IronCageBlock.class, 0.0d, 0.0d, 0.00d, 0.0d, true),
    RACK(FurnitureShapeType.HORIZONTAL_TRIPLE, "rack", RackBlock.class,0.0d, 0.0d, 0.0d, 0.0d,true),
    CRUX(FurnitureShapeType.CRUX, "crux", CruxBlock.class,0.0d, 0.0d, 0.0d, 0.0d, true),
    PETRINE_CROSS(FurnitureShapeType.PETRINE_CROSS, "petrine_cross", PetrineCrossBlock.class,0.0d, 0.0d, 0.0d, 0.0d, true),
    X_CROSS(FurnitureShapeType.VERTICAL_DOUBLE, "x_cross", XCrossBlock.class,0.0d, 0.0d, 0.0d, 0.0d,true),
    SPANISH_DONKEY(FurnitureShapeType.NORMAL, "spanish_donkey", SpanishDonkeyBlock.class, 0.0d, 0.0d, 0.0d, 0.0d,true),
    PILLORY(FurnitureShapeType.VERTICAL_DOUBLE, "pillory", PilloryBlock.class, 0.0d, 0.0d, 0.0d, 0.0d, true),
    WALL_RACK(FurnitureShapeType.OVERRIDE_VERTICAL_TRIPLE, "wall_rack", WallRackBlock.class, 0.0d, 0.0d, 0.0d, 0.0d, true),
    CUFF_POLE(FurnitureShapeType.VERTICAL_DOUBLE, "cuff_pole", CuffPoleBlock.class, 0.0d, 0.0d, 0.0d, 0.0d, true),
    PRONE_BENCH(FurnitureShapeType.NORMAL, "prone_bench", ProneBenchBlock.class, 0.0d, 0.0d, 0.0d, 0.0d, true),
    HANGING_POST(FurnitureShapeType.VERTICAL_TRIPLE, "hanging_post", HangingPostBlock.class, 0.0d, 0.0d, 0.0d, 0.0d, true),
    ;
    private final String name;
    private final Class<?> blockClass;
    private final double offsetX;
    private final double offsetY;
    private final double offsetZ;
    private final double generalOffset;

    private static final SeatTypeRegistry REGISTRY = new SeatTypeRegistry();

    static {
        REGISTRY.register(CUFF_BED, EDGEntities.SEAT);
        REGISTRY.register(IRON_CAGE, EDGEntities.SEAT);
        REGISTRY.register(RACK, EDGEntities.SEAT);
        REGISTRY.register(SPANISH_DONKEY, EDGEntities.SEAT);
        REGISTRY.register(CRUX, EDGEntities.SEAT);
        REGISTRY.register(PETRINE_CROSS, EDGEntities.SEAT);
        REGISTRY.register(X_CROSS, EDGEntities.SEAT);
        REGISTRY.register(PILLORY, EDGEntities.SEAT);
        REGISTRY.register(WALL_RACK, EDGEntities.SEAT);
        REGISTRY.register(CUFF_POLE, EDGEntities.SEAT);
        REGISTRY.register(PRONE_BENCH, EDGEntities.SEAT);
        REGISTRY.register(HANGING_POST, EDGEntities.SEAT);
    }
    public FurnitureShapeType getFurnitureShapeType() {
        return furnitureShapeType;
    }

    public boolean isOppositeDirection() {
        return isOppositeDirection;
    }

    public double getGeneralOffset() {
        return generalOffset;
    }

    public double getOffsetZ(double partialTick) {
        return offsetZ + partialTick;
    }

    public double getOffsetY(double partialTick) {
        return offsetY + partialTick;
    }

    public double getOffsetX(double partialTick) {
        return offsetX + partialTick;
    }

    public Class<?> getBlockClass() {
        return blockClass;
    }

    @Contract(pure = true)
    public @NotNull String getName() {
        return name + "_seat";
    }

    /**
     * 获取座位对应的实体类型
     */
    public @NotNull EntityType<SeatEntity> getEntityType() {
        return REGISTRY.getEntityType(this);
    }


    private final boolean isOppositeDirection;
    private final FurnitureShapeType furnitureShapeType;

    SeatType(FurnitureShapeType furnitureType, String name, Class<?> blockClass, double offsetX, double offsetY, double offsetZ, double generalOffset, boolean isOppositeDirection) {
        this.name = name;
        this.blockClass = blockClass;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
        this.generalOffset = generalOffset;
        this.isOppositeDirection = isOppositeDirection;
        this.furnitureShapeType = furnitureType;
    }
}
