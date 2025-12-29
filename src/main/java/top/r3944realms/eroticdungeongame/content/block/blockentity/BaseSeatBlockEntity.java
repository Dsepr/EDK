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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.block.AbstractSeatBlock;
import top.r3944realms.eroticdungeongame.content.device.SeatType;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;
import top.r3944realms.eroticdungeongame.content.util.FurnitureHelper;
import top.r3944realms.lib39.util.nbt.NBTReader;
import top.r3944realms.lib39.util.nbt.NBTWriter;

import java.util.UUID;

/**
 * 地牢座椅方块实体 - 处理玩家坐在束缚设备上的逻辑
 */
@SuppressWarnings("unused")
public abstract class BaseSeatBlockEntity extends BlockEntity {
    private UUID seatEntityUUID;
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

    public UUID getSeatEntityUUID() {
        return this.seatEntityUUID;
    }

    public void setSeatEntityId(UUID entityId) {
        this.seatEntityUUID = entityId;
        setChanged();
    }

    /**
     * 绑定玩家到座椅
     */
    public void bindPlayerToSeat(Level level, BlockPos blockPos, @NotNull BlockState blockState, Player player) {
        SeatType furnitureType = FurnitureHelper.getSeatType(blockState.getBlock());
        if (furnitureType == null) {
            return;
        }

        Direction direction = blockState.getValue(AbstractSeatBlock.FACING);
        if (furnitureType.isOppositeDirection()) {
            direction = direction.getOpposite();
        }

        // 创建座椅实体
        SeatEntity seatEntity = new SeatEntity(level);
        double[] seatPosition = calculateSeatPosition(blockPos, direction, furnitureType);

        seatEntity.setPos(seatPosition[0], seatPosition[1], seatPosition[2]);

        // 设置座椅和玩家的朝向
        float yaw = calculateSeatYaw(direction);
        seatEntity.setYRot(yaw);
        player.setYRot(yaw);

        level.addFreshEntity(seatEntity);
        seatEntity.setLinkedBlockPos(blockPos);

        // 更新方块实体数据
        setSeatEntityId(seatEntity.getUUID());
        setBoundPlayerUUID(player.getUUID());

        // 更新方块状态
        updateBlockState(level, blockPos, blockState, AbstractSeatBlock.OCCUPIED, Boolean.TRUE);
        updateBlockState(level, blockPos, blockState, AbstractSeatBlock.FLIPPED, Boolean.FALSE);

        // 让玩家乘坐座椅
        player.startRiding(seatEntity, true);
    }

    /**
     * 翻转座椅方向
     */
    public void flipSeatDirection(Level level, BlockPos blockPos, @NotNull BlockState blockState) {
        Direction direction = blockState.getValue(AbstractSeatBlock.FACING);
        boolean isFlipped = blockState.getValue(AbstractSeatBlock.FLIPPED);

        float yaw = calculateSeatYaw(isFlipped ? direction : direction.getOpposite());

        // 更新实体朝向
        FurnitureHelper.getEntityByUUID(level, getSeatEntityUUID())
                .filter(e -> e instanceof SeatEntity)
                .ifPresent(seat -> seat.setYRot(yaw));

        // 翻转方块状态
        updateBlockState(level, blockPos, blockState, AbstractSeatBlock.FLIPPED, !isFlipped);
    }

    /**
     * 释放玩家
     */
    public void releasePlayer(@NotNull Level level, BlockPos blockPos) {
        BlockState blockState = level.getBlockState(blockPos);
        updateBlockState(level, blockPos, blockState, AbstractSeatBlock.OCCUPIED, Boolean.FALSE);
        updateBlockState(level, blockPos, blockState, AbstractSeatBlock.FLIPPED, Boolean.FALSE);

        // 清理数据
        this.seatEntityUUID = null;
        this.boundPlayerUUID = null;
        setChanged();
    }

    /**
     * 计算座椅位置
     */
    @Contract("_, _, _ -> new")
    private double @NotNull [] calculateSeatPosition(@NotNull BlockPos blockPos, @NotNull Direction direction, @NotNull SeatType furnitureType) {
        double x = furnitureType.getOffsetX(blockPos.getX());
        double y = furnitureType.getOffsetY(blockPos.getY());
        double z = furnitureType.getOffsetZ(blockPos.getZ());
        double offset = furnitureType.getGeneralOffset();

        // 根据方向调整位置
        switch (direction) {
            case NORTH -> x -= offset;
            case SOUTH -> x += offset;
            case WEST -> z -= offset;
            case EAST -> z += offset;
        }

        return new double[]{x, y, z};
    }

    /**
     * 计算座椅朝向
     */
    @Contract(pure = true)
    private float calculateSeatYaw(@NotNull Direction direction) {
        return switch (direction) {
            case NORTH -> 180.0f;
            case WEST -> 90.0f;
            case EAST -> 270.0f;
            default -> 0.0f;
        };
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
                        .uuidValueIf("SeatEntityUUID",() -> this.seatEntityUUID, hasBoundPlayer)
                        .uuidValueIf("PlayerUUID", () -> this.boundPlayerUUID, hasBoundPlayer);
    }

    @Override
    public void load(@NotNull CompoundTag compoundTag) {
        super.load(compoundTag);
        NBTReader.of(compoundTag)
                .string("Lock",this::setLock)
                .uuid("SeatEntityUUID", this::setSeatEntityId)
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