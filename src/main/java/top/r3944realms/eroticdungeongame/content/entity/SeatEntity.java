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

package top.r3944realms.eroticdungeongame.content.entity;


import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.animation.EDGAnimation;
import top.r3944realms.eroticdungeongame.content.block.ISeatBlock;
import top.r3944realms.eroticdungeongame.content.block.blockentity.DefaultSeatBlockEntity;
import top.r3944realms.eroticdungeongame.content.device.SeatType;
import top.r3944realms.eroticdungeongame.content.register.EDGEntities;
import top.r3944realms.eroticdungeongame.content.util.FurnitureHelper;

import java.util.List;
import java.util.UUID;

/**
 * 座椅实体 - 用于处理玩家坐在束缚设备上的逻辑
 */
public class SeatEntity extends Entity {

    private BlockPos linkedBlockPos;
    private boolean isRemoving;

    public SeatEntity(EntityType<? extends SeatEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.isRemoving = false;
    }
    public SeatEntity(Level level) {
        super(EDGEntities.SEAT.get(), level);
        this.noPhysics = true;
    }

    @Override
    public void tick() {
        super.tick();
        List<Entity> passengers = getPassengers();
        if(!this.level().isClientSide) {
            if(passengers.isEmpty() || this.level().isEmptyBlock(linkedBlockPos)) {
                this.remove(RemovalReason.DISCARDED);
                if(this.level().getBlockEntity(linkedBlockPos) != null) {
                    this.level().updateNeighbourForOutputSignal(linkedBlockPos, this.level().getBlockState(linkedBlockPos).getBlock());
                }
            }
        } else {
            if(!passengers.isEmpty()){
                Entity passenger = passengers.get(0);
                if (passenger instanceof LivingEntity) {
                    float vehicleYaw = this.getYRot();
                    passenger.setYBodyRot(vehicleYaw);
                    passenger.setYRot(vehicleYaw);
                    passenger.yRotO = vehicleYaw;
                }
            }
        }
    }

    @Override
    public void positionRider(@NotNull Entity passenger, @NotNull MoveFunction callback) {
        // 客户端不需要处理
       super.positionRider(passenger, callback);
       updateLinkedBlock();
    }

    @Override
    public void removePassenger(@NotNull Entity passenger) {
        super.removePassenger(passenger);

        // 只在服务端处理，且确保没有其他乘客
        if (this.level().isClientSide() || !getPassengers().isEmpty()) {
            return;
        }

        updateLinkedBlock();
    }

    @Override
    public void onPassengerTurned(@NotNull Entity passenger) {
        super.onPassengerTurned(passenger);
        if(passenger instanceof LivingEntity livingEntity){
            limitPassengerRotation(livingEntity);
        }
//        // 如果不是笼子类型的座椅，限制乘客的旋转 (未做)
//        if (!SeatType.CAGE.equals(FurnitureHelper.get(this)) &&
//                passenger instanceof LivingEntity livingEntity) {
//
//            limitPassengerRotation(livingEntity);
//        }
    }

    /**
     * 限制乘客的旋转角度
     */
    private void limitPassengerRotation(LivingEntity passenger) {

    }

    @Override
    protected boolean canRide(@NotNull Entity vehicle) {
        return true;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    /**
     * 更新链接的方块状态
     */
    private void updateLinkedBlock() {
        if (this.linkedBlockPos != null) {
            this.level().blockUpdated(this.linkedBlockPos,
                    this.level().getBlockState(this.linkedBlockPos).getBlock());
        }
    }

    @Override
    @NotNull
    public Vec3 getDismountLocationForPassenger(@NotNull LivingEntity passenger) {
        Direction original = this.getDirection();
        Direction[] offsets = {original, original.getClockWise(), original.getCounterClockWise(), original.getOpposite()};
        for(Direction dir : offsets)
        {
            Vec3 safeVec = DismountHelper.findSafeDismountLocation(passenger.getType(), this.level(), this.blockPosition().relative(dir), false);
            if(safeVec != null)
            {
                return safeVec.add(0, 0.25, 0);
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }

    @Override
    @NotNull
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    protected void defineSynchedData() {
        // 座椅实体不需要同步数据
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        if (this.linkedBlockPos != null) {
            compound.putInt("LinkedBlockX", this.linkedBlockPos.getX());
            compound.putInt("LinkedBlockY", this.linkedBlockPos.getY());
            compound.putInt("LinkedBlockZ", this.linkedBlockPos.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compound) {
        this.linkedBlockPos = new BlockPos(
                compound.getInt("LinkedBlockX"),
                compound.getInt("LinkedBlockY"),
                compound.getInt("LinkedBlockZ")
        );
    }

    // Getter 和 Setter 方法

    public BlockPos getLinkedBlockPos() {
        return this.linkedBlockPos;
    }

    public void setLinkedBlockPos(BlockPos blockPos) {
        this.linkedBlockPos = blockPos;
    }

    public boolean isActive() {
        return !this.isRemoving;
    }

    public void setRemoving(boolean removing) {
        this.isRemoving = removing;
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        super.remove(reason);
        if(!level().isClientSide) {
            BlockPos linkedBlockPos1 = getLinkedBlockPos();
            BlockState blockState = level().getBlockState(linkedBlockPos1);
            SeatType seatType = FurnitureHelper.getSeatType(blockState.getBlock());
            if (seatType != null) {
                FurnitureHelper.setBlockStates(level(), ISeatBlock.OCCUPIED, Boolean.FALSE, seatType.getFurnitureShapeType().getAllPositions(level(), blockState, linkedBlockPos1));
                if (level().getBlockEntity(linkedBlockPos) instanceof DefaultSeatBlockEntity entity) {
                    UUID boundPlayerUUID = entity.getBoundPlayerUUID();
                    if (boundPlayerUUID != null) {
                        EDGAnimation.stop((level().getPlayerByUUID(boundPlayerUUID)));
                        entity.setBoundPlayerUUID(null);
                    }
                    entity.setSeatEntityId(null);
                    entity.setChanged();

                }
            }
        }
    }
}
