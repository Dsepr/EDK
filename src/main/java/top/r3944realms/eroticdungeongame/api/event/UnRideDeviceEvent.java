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

package top.r3944realms.eroticdungeongame.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.Cancelable;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

public abstract class UnRideDeviceEvent extends Event implements IModBusEvent {
    private final Player target;
    private final BlockPos deviceBlockPos;
    private final BlockState deviceBlockState;
    private final BlockEntity seatBlockEntity;

    protected UnRideDeviceEvent(Player target, BlockPos deviceBlockPos, BlockState deviceBlockState, BlockEntity seatBlockEntity) {
        this.target = target;
        this.deviceBlockPos = deviceBlockPos;
        this.deviceBlockState = deviceBlockState;
        this.seatBlockEntity = seatBlockEntity;
    }

    public BlockState getDeviceBlockState() {
        return deviceBlockState;
    }

    public Player getTarget() {
        return target;
    }

    public BlockPos getDeviceBlockPos() {
        return deviceBlockPos;
    }

    public BlockEntity getSeatBlockEntity() {
        return seatBlockEntity;
    }

    @Cancelable
    public static class Pre extends UnRideDeviceEvent {
        public final Entity seatEntity;
        public Pre(Player target, BlockPos deviceBlockPos, BlockState deviceBlockState, BlockEntity seatBlockEntity, Entity seatEntity) {
            super(target, deviceBlockPos, deviceBlockState, seatBlockEntity);
            this.seatEntity = seatEntity;
        }
        public Entity getSeatEntity() {
            return seatEntity;
        }
    }

    public static class Post extends UnRideDeviceEvent {

        public Post(Player target, BlockPos deviceBlockPos, BlockState deviceBlockState, BlockEntity seatBlockEntity) {
            super(target, deviceBlockPos, deviceBlockState, seatBlockEntity);
        }

    }
}
