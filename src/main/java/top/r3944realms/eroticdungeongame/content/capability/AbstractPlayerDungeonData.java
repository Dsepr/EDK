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

package top.r3944realms.eroticdungeongame.content.capability;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.device.SeatType;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;
import top.r3944realms.lib39.core.sync.NBTEntitySyncData;

import java.util.Objects;

//todo: 使用方块坐标代替UUID（保存一致性）
public sealed abstract class AbstractPlayerDungeonData extends NBTEntitySyncData permits PlayerDungeonData {
    protected AbstractPlayerDungeonData(ResourceLocation id) {
        super(id);
    }
    public abstract void setDeviceMainBlockPos(BlockPos pos);
    public abstract BlockPos getDeviceMainBlockPos();
    public abstract void setAnimationResourceLocation(ResourceLocation location);
    public abstract ResourceLocation getAnimationResourceLocation();
    public abstract AABB getPlayerBoundingBox();
    public abstract void setPlayerBoundingBox(AABB boundingBox);
    public abstract float getEyeHeight();
    public abstract void setEyeHeight(float eyeHeight);
    public void setDungeonData(@NotNull SeatType seatType, SeatEntity seat) {
        setAnimationResourceLocation(Objects.requireNonNull(seatType.getAnimation(), "Seat Type has no animation.").getDefaultRL());
        setDungeonData_(seat, seatType);
    }

    public void setDungeonData(@NotNull SeatType seatType, int varNumber, SeatEntity seat) {
        setAnimationResourceLocation(Objects.requireNonNull(seatType.getAnimation(), "Seat Type has no animation.").getVarietyRL(varNumber));
        setDungeonData_(seat, seatType);
    }

    public void clearDungeonData(@NotNull Player player) {
        setDeviceMainBlockPos(null);
        setAnimationResourceLocation(null);
        setEyeHeight(-1.0f);
        setPlayerBoundingBox(null);
        AABB aabb = player.getDimensions(player.getPose()).makeBoundingBox(player.position());
        player.setBoundingBox(aabb);
    }

    private void setDungeonData_(@NotNull SeatEntity seat, @NotNull SeatType type) {
        setEyeHeight(type.getEyeHeight());
        setPlayerBoundingBox(type.getPlayerBB());
        setDeviceMainBlockPos(seat.getLinkedBlockPos());
    }
}
