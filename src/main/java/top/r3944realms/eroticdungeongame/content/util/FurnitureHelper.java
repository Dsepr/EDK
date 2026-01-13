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

package top.r3944realms.eroticdungeongame.content.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.content.block.multiply.IHasPrimaryPart;
import top.r3944realms.eroticdungeongame.core.event.CommonHandler;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.block.AbstractSeatBlock;
import top.r3944realms.eroticdungeongame.content.block.blockentity.BaseSeatBlockEntity;
import top.r3944realms.eroticdungeongame.content.capability.DungeonDataSyncManager;
import top.r3944realms.eroticdungeongame.content.device.SeatType;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;

import java.util.*;

public class FurnitureHelper {
    private FurnitureHelper() {
    }
    public static List<Block> RESTRAINT_FURNACES = new ArrayList<>();

    public static @Nullable String getEntityDeviceId(@NotNull Entity entity) {
        // "entity.eroticdungeongame.wall_cuff -> 8 + modid -> wall_cuff"
        return entity.getEncodeId() == null ? null : entity.getEncodeId().substring(8 + EroticDungeon.MOD_ID.length());
    }

    public static Optional<Entity> getEntityByUUID(@NotNull Level level, UUID entityId) {
        if (level instanceof ServerLevel serverLevel) {
            return Optional.ofNullable(serverLevel.getEntity(entityId));
        }
        return Optional.empty();
    }

    public static @Nullable BaseSeatBlockEntity getSeatBlockEntity(@NotNull Level level, BlockPos blockPos) {
        BlockState blockState = level.getBlockState(blockPos);
        if (blockState.getBlock() instanceof IHasPrimaryPart<?> primaryPart) {
            BlockPos interactionBEPos = primaryPart.getPrimaryPartPos(blockState, blockPos);
            return getBaseSeatBlockEntity(level, interactionBEPos);
        } else if (blockState.getBlock() instanceof AbstractSeatBlock) {
            return getBaseSeatBlockEntity(level, blockPos);
        } else
        return null;
    }

    private static @Nullable BaseSeatBlockEntity getBaseSeatBlockEntity(@NotNull Level level, BlockPos blockPos) {
        BlockEntity blockEntity = level.getBlockEntity(blockPos);
        if (blockEntity instanceof BaseSeatBlockEntity seatBlockEntity) {
            return seatBlockEntity;
        }
        return null;
    }

    public static boolean isRestraintDevice(Block block) {
        return block instanceof AbstractSeatBlock;
    }

    public static void setBlockStates(Level level, BooleanProperty property, boolean value, BlockPos @NotNull ... blockPositions) {
        for (BlockPos blockPos : blockPositions) {
            BlockState blockState = level.getBlockState(blockPos);
            if (blockState.hasProperty(property)) {
                level.setBlock(blockPos, blockState.setValue(property, value), Block.UPDATE_ALL);
            }
        }
    }

    public static SeatType getSeatType(@NotNull Block block) {
        return Arrays.stream(SeatType.values())
                .filter(seatType -> seatType.getBlockClass().equals(block.getClass()))
                .findFirst()
                .orElse(null);
    }

    public static boolean isPlayerBound(@NotNull UUID player) {
        DungeonDataSyncManager dungeonDataSyncManager = Objects.requireNonNull(CommonHandler.Game.dungeonDataSyncManager, "DungeonDataSyncManager is not initialized");
        return Optional.ofNullable(dungeonDataSyncManager.getPlayerDungeonData(player)).map(i->i.getSeatEntityId() != null).orElse(false);
    }



    public static void releasePlayerFromDevice(@NotNull Player player) {
        BaseSeatBlockEntity deviceBlockEntity;

        // 检查玩家是否骑乘在实体上
        if (player.isPassenger()) {
            Entity vehicle = player.getVehicle();

            // 检查骑乘的实体是否是设备实体
            if (vehicle instanceof SeatEntity seatEntity) {

                // 检查设备是否释放
                if (seatEntity.isActive()) {
                    // 标记设备为已释放状态
                    seatEntity.setRemoving(true);

                    // 移除设备实体
                    seatEntity.remove(Entity.RemovalReason.DISCARDED);

                    // 获取对应的方块实体并处理释放逻辑
                    if (seatEntity.getLinkedBlockPos() == null ||
                            (deviceBlockEntity = getSeatBlockEntity(player.level(), seatEntity.getLinkedBlockPos())) == null) {
                        return;
                    }

                    // 通知方块实体玩家已释放
                    deviceBlockEntity.releasePlayer(player.level(), deviceBlockEntity.getBlockPos());

                    // 从设备管理器中移除会话
                    CommonHandler.Game.dungeonDataSyncManager.removePlayerSeatEntity(deviceBlockEntity.getBoundPlayerUUID());
                }
            }
        }
    }
//    public static void bindPlayerToSeat(
//            @NotNull Level level,
//            @NotNull BlockPos pos,
//            @NotNull Player player,
//            @NotNull SeatType seatType
//    ) {
//        if (level.isClientSide) return;
//
//        // 防止重复绑定
//        if (player.isPassenger()) return;
//
//        SeatEntity seatEntity = EDGEntities.SEAT.get().create(level);
//
//        // 关键：位置一定要对
//        if (seatEntity != null) {
//            seatEntity.setPos(
//                    pos.getX() + 0.5,
//                    pos.getY() + 0.0,   // 根据座椅高度微调
//                    pos.getZ() + 0.5
//            );
//            // 绑定 BlockPos（你 release 时要用）
//            seatEntity.setLinkedBlockPos(pos);
//
//
//            // 生成到世界
//            level.addFreshEntity(seatEntity);
//
//            // 让玩家骑上去（这是最关键的一行）
//            player.startRiding(seatEntity, true);
//
//            // 同步到你的 DungeonData
//            player.getCapability(EDGCapabilities.PLAYER_DUNGEON_DATA_CAP).ifPresent(i -> i.setSeatEntityId(seatEntity.getId()));
//        }
//
//
//    }
}
