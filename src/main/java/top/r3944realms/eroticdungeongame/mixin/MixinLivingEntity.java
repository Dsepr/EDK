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

package top.r3944realms.eroticdungeongame.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import top.r3944realms.eroticdungeongame.content.capability.AbstractPlayerDungeonData;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;
import top.r3944realms.eroticdungeongame.content.register.EDGCapabilities;

@Mixin(LivingEntity.class)
public class MixinLivingEntity {
    @WrapOperation(
            method = "baseTick",
            at = @At(
                    value = "INVOKE",
                    target= "Lnet/minecraft/world/entity/LivingEntity;isInWall()Z"
            )
    )
    private boolean inWall$Warp(LivingEntity instance, Operation<Boolean> original) {
        if (instance instanceof Player player && player.isPassenger() && player.getVehicle() instanceof SeatEntity) {
            try {
                AbstractPlayerDungeonData playerDungeonData = player.getCapability(EDGCapabilities.PLAYER_DUNGEON_DATA_CAP).resolve()
                        .orElseThrow();
                if (playerDungeonData.getDeviceMainBlockPos() != null) {
                    return false;
                }
            } catch (Exception ignored) {}
        }
        return original.call(instance);
    }
}
