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

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.content.animation.EDGAnimation;
import top.r3944realms.eroticdungeongame.content.block.ISeatBlock;
import top.r3944realms.eroticdungeongame.content.register.EDGCapabilities;
import top.r3944realms.eroticdungeongame.content.util.FurnitureHelper;
import top.r3944realms.lib39.core.sync.CachedSyncManager;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DungeonDataSyncManager extends CachedSyncManager<UUID, AbstractPlayerDungeonData> {
    public static Map<UUID, AbstractPlayerDungeonData> playerDungeonData = new HashMap<>();
    @Override
    public Map<UUID, AbstractPlayerDungeonData> getSyncMap() {
        return playerDungeonData;
    }

    @Nullable
    public AbstractPlayerDungeonData getPlayerDungeonData(UUID uuid) {
        return playerDungeonData.get(uuid);
    }

    public static void tick(@NotNull Player player) {
        player.getCapability(EDGCapabilities.PLAYER_DUNGEON_DATA_CAP).ifPresent(
          cap -> {
              if (player.level().isClientSide) {
                  clientTick(player);
              } else if (cap.getDeviceMainBlockPos() != null) {
                  if (cap.getEyeHeight() != -1.0 && cap.getEyeHeight() >= 0.0) {
                      EntityDimensions dimensions = player.getDimensions(player.getPose());
                      player.eyeHeight = cap.getEyeHeight() * dimensions.height;
                  }
                  if (cap.getPlayerBoundingBox() != null) {
                      player.setBoundingBox(cap.getPlayerBoundingBox());
                  }
              }
          }
        );
    }

    @OnlyIn(Dist.CLIENT)
    public static void clientTick(@NotNull Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (player == mc.player) {
            player.getCapability(EDGCapabilities.PLAYER_DUNGEON_DATA_CAP).ifPresent(cap -> mc.gameRenderer.setRenderHand(cap.getDeviceMainBlockPos() == null));
        }
    }

    public static void login(@NotNull Player player) {
        player.getCapability(EDGCapabilities.PLAYER_DUNGEON_DATA_CAP).ifPresent(
                cap -> {
                    if (cap.getDeviceMainBlockPos() != null) {
                        BlockState blockState = player.level().getBlockState(cap.getDeviceMainBlockPos());
                        if (blockState.getBlock() instanceof ISeatBlock iSeatBlock) {
                            if (!iSeatBlock.bindPlayerToSeat(player.level(), cap.getDeviceMainBlockPos(), blockState, player)) {
                                cap.clearDungeonData(player);
                            } else return;
                        }
                    }
                    EDGAnimation.stop(player);
                }
        );
    }

    public static void logout(@NotNull Player player) {
        player.getCapability(EDGCapabilities.PLAYER_DUNGEON_DATA_CAP).ifPresent(
                cap -> {
                    if (cap.getDeviceMainBlockPos() != null) {
                        player.unRide();
                        FurnitureHelper.setSeatOccupied(player.level(), cap.getDeviceMainBlockPos(), false);
                    }
                }
        );
    }
}
