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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;
import top.r3944realms.eroticdungeongame.content.register.EDGCapabilities;
import top.r3944realms.eroticdungeongame.util.BoundingBoxCalculator;

import java.util.concurrent.atomic.AtomicReference;

@Mixin(Entity.class)
public abstract class MixinEntity {

    @WrapMethod(
            method = "getBoundingBox"
    )
    private AABB redefinedBoundingBox(Operation<AABB> original){
        Entity self = Entity.class.cast(this);
        if(self instanceof Player player && player.isPassenger() && player.getVehicle() instanceof SeatEntity seat) {
            AtomicReference<AABB> boundingBox = new AtomicReference<>();
            player.getCapability(EDGCapabilities.PLAYER_DUNGEON_DATA_CAP).ifPresent(
                    cap -> {
                        if (cap.getPlayerBoundingBox() != null) {
                            Vec3 playerPos = player.position();
                            AABB dynamicBB = BoundingBoxCalculator.positionBoundingBox(cap.getPlayerBoundingBox(), playerPos);

                            boundingBox.set(dynamicBB);
                        }
                    });
            if (boundingBox.get() != null) {
                return boundingBox.get();
            }
        }
        return original.call();
    }
}
