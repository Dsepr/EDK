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

package top.r3944realms.eroticdungeongame.content.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.block.ISeatBlock;
import top.r3944realms.lib39.core.compat.ICompat;
import tschipp.carryon.common.carry.CarryOnData;
import tschipp.carryon.common.carry.CarryOnDataManager;

public class CarryOnCompat implements ICompat {
    public static CarryOnCompat INSTANCE = new CarryOnCompat();
    public static ResourceLocation ID = EroticDungeon.rl("carryon");
    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public boolean isModLoaded() {
        return ModList.get().isLoaded("carryon");
    }

    @Override
    public void initialize() {

    }

    @Override
    public void addCommonGameListener(@NotNull IEventBus gameBus) {
        gameBus.addListener(EventPriority.HIGHEST, this::onCarry);
    }

    private void onCarry(PlayerInteractEvent.@NotNull RightClickBlock event) {
        if (!event.isCanceled()) {
            Player player = event.getEntity();
            Level level = event.getLevel();
            BlockPos pos = event.getPos();
            if (!level.isClientSide) {
                CarryOnData carry = CarryOnDataManager.getCarryData(player);
                if (carry.isCarrying(CarryOnData.CarryType.PLAYER)) {
                    if (!player.getPassengers().isEmpty() && player.getPassengers().get(0) instanceof Player carried) {
                        carried.unRide();
                        BlockState blockState = level.getBlockState(pos);
                        if (blockState.getBlock() instanceof ISeatBlock seatBlock) {
                            boolean success = seatBlock.bindPlayerToSeat(level, pos, blockState, carried);
                            if (success) {
                                event.setCanceled(true);
                            }
                        }
                    }
                }
            }
        }
    }
}
