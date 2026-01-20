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

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import top.r3944realms.eroticdungeongame.content.capability.AbstractPlayerDungeonData;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;
import top.r3944realms.eroticdungeongame.content.register.EDGCapabilities;

@Mixin(GameRenderer.class)
public class MixinGameRender {
    @WrapMethod(
            method = "renderItemInHand"
    )
    private void warpRenderHand(PoseStack poseStack, Camera activeRenderInfo, float partialTicks, Operation<Void> original) {
        Minecraft mc = Minecraft.getInstance();
        if(mc.player != null)
            if (mc.player.isPassenger() && mc.player.getVehicle() instanceof SeatEntity) {
                try {
                    AbstractPlayerDungeonData playerDungeonData = mc.player.getCapability(EDGCapabilities.PLAYER_DUNGEON_DATA_CAP).resolve()
                            .orElseThrow();
                    if (playerDungeonData.getDeviceMainBlockPos() != null) {
                        return;
                    }
                } catch (Exception ignored) {}
            }
        original.call(poseStack, activeRenderInfo, partialTicks);
    }
}
