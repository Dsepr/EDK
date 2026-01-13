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
import software.bernie.geckolib.core.animation.Animation;
import top.r3944realms.eroticdungeongame.content.animation.EDGAnimation;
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
        float yaw = calculateSeatYaw(direction, furnitureType);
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
        setChanged();

        EDGAnimation animation = furnitureType.getAnimation();
        if (animation != null) {
            playAnimation(player, animation);
        }
    }
    protected void playAnimation(Player player, @NotNull EDGAnimation animation) {
        animation.play(player);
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
        if(level instanceof ServerLevel serverLevel) {
            Entity entity = null;
            Player playerByUUID = null;
            if (seatEntityUUID != null && boundPlayerUUID != null) {
                entity = serverLevel.getEntity(seatEntityUUID);
                playerByUUID = level.getPlayerByUUID(boundPlayerUUID);
            }
            if(playerByUUID != null) {
                EDGAnimation.stop(playerByUUID);
            }
            if(entity instanceof SeatEntity seatEntity) {
                seatEntity.discard();
            }
        }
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
        double baseX = blockPos.getX();
        double baseY = blockPos.getY() + 0.5;
        double baseZ = blockPos.getZ();

        double offsetX = furnitureType.getOffsetX();
        double offsetY = furnitureType.getOffsetY() ;
        double offsetZ = furnitureType.getOffsetZ();

        // 如果isOppositeDirection为true，则取反x和z偏移量
        if (furnitureType.isOppositeDirection()) {
            offsetX = -offsetX;
            offsetZ = -offsetZ;
        }

        // 计算方向向量
        double frontX = direction.getStepX();
        double frontZ = direction.getStepZ();
        double rightX = frontZ;
        double rightZ = -frontX;

        // 计算左边前边角位置
        double leftFrontCornerX;
        double leftFrontCornerZ;

        // 左边前边角 = 没有向右偏移 + 向前1个单位
        // 更准确地说：左边 = 右方向的相反方向，前边 = 前方向

        if (frontX != 0) { // EAST或WEST方向
            // 对于东西方向，左边是右方向的z分量的相反方向
            leftFrontCornerX = frontX > 0 ? 0 : 1; // 东：x=0，西：x=1

            // 右边方向z>0表示南，我们要左边（北）
            // 右边方向z<0表示北，我们要左边（南）
            if (rightZ > 0) { // 右边是南
                leftFrontCornerZ = 1; // 左边是北（z=1）
            } else { // 右边是北
                leftFrontCornerZ = 0; // 左边是南（z=0）
            }
        } else { // NORTH或SOUTH方向
            // 对于南北方向，左边是右方向的x分量的相反方向
            leftFrontCornerZ = frontZ > 0 ? 0 : 1; // 南：z=0，北：z=1

            //右边方向x>0表示东，我们要左边（西）
            // 右边方向x<0表示西，我们要左边（东）
            if (rightX > 0) { // 右边是东
                leftFrontCornerX = 1; // 左边是西（x=1）
            } else { // 右边是西
                leftFrontCornerX = 0; // 左边是东（x=0）
            }
        }

        // 计算最终位置
        double finalX = baseX + leftFrontCornerX + rightX * offsetX + frontX * offsetZ;
        double finalZ = baseZ + leftFrontCornerZ + rightZ * offsetX + frontZ * offsetZ;

        return new double[]{finalX, baseY + offsetY, finalZ};
    }

    /**
     * 计算座椅朝向
     */
    @Contract(pure = true)
    private float calculateSeatYaw(@NotNull Direction direction, SeatType furnitureType) {
        float yaw = switch (direction) {
//            case NORTH -> furnitureType.isOppositeDirection() ? 180.0f : 0.0f;
//            case WEST -> furnitureType.isOppositeDirection() ? 90.0f : 270.0f;
//            case EAST -> furnitureType.isOppositeDirection() ? 270.0f : 90.0f;
//            default -> furnitureType.isOppositeDirection() ? 0.0f : 180.0f;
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