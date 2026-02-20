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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import top.r3944realms.eroticdungeongame.api.workspace.Services;

@Mixin(Player.class)
public abstract class MixinPlayer extends LivingEntity {
    protected MixinPlayer(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @WrapMethod(method = "shouldShowName")
    public boolean shouldShowName(Operation<Boolean> original) {
        Player player = Player.class.cast(this);
        return Services.WORK_SPACE.tryToDoIfInDeviceAndRet(player, data -> false, original::call);
    }

    @WrapMethod(method = "wantsToStopRiding")
    private boolean wantToStopRide(Operation<Boolean> original) {
        Player player = Player.class.cast(this);
        return Services.WORK_SPACE.tryToDoIfInDeviceAndRet(player, data -> false, original::call);
    }
}
