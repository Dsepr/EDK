/*
 *  Copyright 2025-2026 R3944Realms
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package top.r3944realms.eroticdungeongame.mixin.minecraft;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import top.r3944realms.eroticdungeongame.api.workspace.Services;

import javax.annotation.Nullable;

@Mixin(Minecraft.class)
public class MixinMinecraft {
    @Shadow
    @Nullable
    public LocalPlayer player;

    @WrapMethod(
            method = "startAttack"
    )
    private boolean edg$forbiddenAttack(Operation<Boolean> original){
        return Services.WORK_SPACE.tryToDoIfInDeviceAndRet(player, data -> false, original::call);
    }

    @WrapMethod(
            method = "startUseItem"
    )
    private void edg$forbiddenUseItem(Operation<Void> original){
        Services.WORK_SPACE.tryToDoIfInDevice(player, data -> {}, original::call);
    }

    @WrapMethod(
            method = "continueAttack"
    )
    private void edg$forbiddenContinueAttack(boolean leftClick, Operation<Void> original){
        Services.WORK_SPACE.tryToDoIfInDeviceAndRet(player, data -> false, () -> original.call(leftClick));
    }
}
