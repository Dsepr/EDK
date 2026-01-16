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

package top.r3944realms.eroticdungeongame.content.block.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.animation.EDGAnimation;
import top.r3944realms.eroticdungeongame.content.block.AbstractSeatBlock;
import top.r3944realms.eroticdungeongame.content.device.SeatType;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;
import top.r3944realms.eroticdungeongame.content.register.EDGCapabilities;
import top.r3944realms.eroticdungeongame.content.service.SeatService;
import top.r3944realms.eroticdungeongame.content.util.FurnitureHelper;
import top.r3944realms.lib39.util.nbt.NBTReader;
import top.r3944realms.lib39.util.nbt.NBTWriter;

import java.util.Objects;
import java.util.UUID;

/**
 * 地牢座椅方块实体 - 处理玩家坐在束缚设备上的逻辑
 */
@SuppressWarnings("unused")
public abstract class BaseSeatBlockEntity extends BlockEntity {
    private UUID boundPlayerUUID;
    private String lock = "3944Realms";
    public String getLock() {
        return lock;
    }

    public void setLock(String lock) {
        this.lock = lock;
    }
    public BaseSeatBlockEntity(BlockEntityType<? extends BaseSeatBlockEntity> entity, BlockPos blockPos, BlockState blockState) {
        super(entity, blockPos, blockState);

    }

    public UUID getBoundPlayerUUID() {
        return this.boundPlayerUUID;
    }

    public void setBoundPlayerUUID(UUID uuid) {
        this.boundPlayerUUID = uuid;
        setChanged();
    }


    /**
     * 绑定玩家到座椅
     */
    public boolean bindPlayerToSeat(Level level, BlockPos blockPos, @NotNull BlockState blockState, Player player) {
        SeatType seatType = FurnitureHelper.getSeatType(blockState.getBlock());
        if (seatType != null) {
            boolean success = SeatService.bindPlayerToSeat(level, blockPos, player, seatType);
            if (success) {
                playAnimation(player, seatType);
            }
            return success;
        }
        return false;
    }

    protected final void playAnimation(Player player, SeatType seatType) {
        if(getPlayerAnimationNumber() == 1) {
            SeatService.playBindingAnimation(player, seatType);
        } else SeatService.playBindingAnimation(player, seatType, getPlayerAnimationNumber());
    }

    public void passengerRot(@NotNull Entity passenger, @NotNull SeatEntity seat) {
        passenger.setYBodyRot(seat.getYRot());
        passenger.setYRot(seat.getYRot());
        passenger.yRotO = seat.getYRot();
    }

    public int getPlayerAnimationNumber() {
        return 1;
    }

    /**
     * 翻转座椅方向
     */
    public void flipSeatDirection(Level level, BlockPos blockPos, @NotNull BlockState blockState) {
        Direction direction = blockState.getValue(AbstractSeatBlock.FACING);
        boolean isFlipped = blockState.getValue(AbstractSeatBlock.FLIPPED);
        SeatType furnitureType = FurnitureHelper.getSeatType(blockState.getBlock());
        if (furnitureType == null) {
            return;
        }

        float yaw = calculateSeatYaw(isFlipped ? direction : direction.getOpposite(), furnitureType);
        Player playerByUUID = level.getPlayerByUUID(boundPlayerUUID);
        // 更新实体朝向
        if (playerByUUID != null) {
            playerByUUID.getCapability(EDGCapabilities.PLAYER_DUNGEON_DATA_CAP).ifPresent(cap -> {
                BlockPos deviceMainBlockPos = cap.getDeviceMainBlockPos();
                if (playerByUUID.isPassenger() || deviceMainBlockPos != null) {
                    Entity vehicle = playerByUUID.getVehicle();
                    if (vehicle instanceof SeatEntity seat) {
                        boolean flag = Objects.equals(seat.getLinkedBlockPos(), deviceMainBlockPos);
                        if (flag) {
                            seat.setYRot(yaw);
                            // 翻转方块状态
                            updateBlockState(level, blockPos, blockState, AbstractSeatBlock.FLIPPED, !isFlipped);
                        }
                    }
                }
            });
        }
    }

    /**
     * 释放玩家
     */
    public void releasePlayer(@NotNull Level level, BlockPos blockPos) {
        releasePlayerInternal(level, blockPos);
    }

    private void releasePlayerInternal(@NotNull Level level, BlockPos blockPos) {
        BlockState blockState = level.getBlockState(blockPos);

        // 1. 更新方块状态
        FurnitureHelper.setSeatOccupied(level, blockPos, false);

        // 2. 处理实体（只在服务端）
        if (level instanceof ServerLevel serverLevel) {
            Entity entity = null;
            Player playerByUUID;

            if (boundPlayerUUID != null) {
                playerByUUID = level.getPlayerByUUID(boundPlayerUUID);
                if (playerByUUID != null) {
                    playerByUUID.unRide();
                    playerByUUID.getCapability(EDGCapabilities.PLAYER_DUNGEON_DATA_CAP)
                            .ifPresent(i -> i.clearDungeonData(playerByUUID));
                }
            } else {
                playerByUUID = null;
            }

            // 停止动画
            if (playerByUUID != null) {
                EDGAnimation.stop(playerByUUID);
            }
        }

        // 3. 清理数据
        this.boundPlayerUUID = null;
        setChanged();
    }


    /**
     * 计算座椅朝向
     */
    @Contract(pure = true)
    private float calculateSeatYaw(@NotNull Direction direction, SeatType furnitureType) {
        float yaw = switch (direction) {
            case NORTH -> 0.0f;
            case WEST -> 270.0f;
            case EAST -> 90.0f;
            default -> 180.0f;
        };
        return yaw + (furnitureType.isOppositeDirection() ? -furnitureType.getYawOffset(): furnitureType.getYawOffset());
    }

    /**
     * 更新多方块结构的状态
     */
    private void updateBlockState(Level level, BlockPos blockPos, @NotNull BlockState blockState,
                                  BooleanProperty property, boolean value) {
        SeatType seatType = FurnitureHelper.getSeatType(blockState.getBlock());
        if (seatType == null) return;
        FurnitureHelper.setBlockStates(level, property, value, seatType.getFurnitureShapeType().getAllPositions(level, blockState, blockPos));
    }

    @Override
    public void saveAdditional(@NotNull CompoundTag compoundTag) {
        super.saveAdditional(compoundTag);
        boolean hasBoundPlayer = this.boundPlayerUUID != null;
        NBTWriter.of(compoundTag)
                        .string("Lock", lock)
                        .uuidValueIf("PlayerUUID", hasBoundPlayer, () -> this.boundPlayerUUID);
    }

    @Override
    public void load(@NotNull CompoundTag compoundTag) {
        super.load(compoundTag);
        NBTReader.of(compoundTag)
                .string("Lock",this::setLock)
                .uuid("PlayerUUID", this::setBoundPlayerUUID);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }
}