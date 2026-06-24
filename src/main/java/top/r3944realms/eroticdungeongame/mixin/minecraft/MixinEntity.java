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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.r3944realms.eroticdungeongame.api.workspace.Services;
import top.r3944realms.eroticdungeongame.content.block.blockentity.BaseSeatBlockEntity;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;
import top.r3944realms.eroticdungeongame.content.entity.npc.v1.NPCServerPlayer;
import top.r3944realms.eroticdungeongame.core.service.SeatService;
import top.r3944realms.eroticdungeongame.util.BoundingBoxCalculator;
import top.r3944realms.eroticdungeongame.util.IEDGEntity;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Mixin(Entity.class)
public abstract class MixinEntity implements IEDGEntity {
    @Shadow private Level level;

    @Shadow public abstract void stopRiding();

    @Shadow @Nullable private Entity vehicle;

    @Shadow public boolean noPhysics;

    @Shadow public abstract void removeVehicle();

    @Shadow @Nullable public abstract LivingEntity getControllingPassenger();

    @WrapMethod(
            method = "getBoundingBox"
    )
    private AABB edg$redefinedBoundingBox(@NotNull Operation<AABB> original){
        Entity self = Entity.class.cast(this);
        return Services.WORK_SPACE.tryToDoIfInDeviceAndRet(self, data-> {
            AABB playerBoundingBox = data.getPlayerBoundingBox();
            if (playerBoundingBox != null) {
                return BoundingBoxCalculator.positionBoundingBox(playerBoundingBox, self.position());
            } else return original.call();
        }, original::call);
    }

    @WrapMethod(
            method = "startRiding(Lnet/minecraft/world/entity/Entity;Z)Z"
    )
    private boolean edg$redefineStartRiding(Entity vehicle, boolean force, Operation<Boolean> original) {
        Entity entity = Entity.class.cast(this);
        return Services.WORK_SPACE.tryToDoIfInDeviceAndRet(entity,
                data -> {
                    if (data.getDeviceMainBlockPos() != null && level.getBlockEntity(data.getDeviceMainBlockPos()) instanceof BaseSeatBlockEntity seatBe && seatBe.hasLockCode()) {
                        if (entity instanceof Player player && SeatService.getPlayerSeat(player).isPresent()) {
                            return false;
                        }
                    }
                    boolean result = original.call(vehicle, force);
                    if (result && vehicle instanceof SeatEntity) {
                        this.noPhysics = true;
                    }
                    return result;
                },
                () -> {
                    boolean result = original.call(vehicle, force);
                    if (result && vehicle instanceof SeatEntity) {
                        this.noPhysics = true;
                    }
                    return result;
                }
        );
    }

    @WrapMethod(
            method = "stopRiding"
    )
    private void edg$redefineStopRiding(Operation<Void> original) {
          Entity entity = Entity.class.cast(this);
        Services.WORK_SPACE.tryToDoIfInDevice(entity,
                data -> {
                    if (data.getDeviceMainBlockPos() == null || !(level.getBlockEntity(data.getDeviceMainBlockPos()) instanceof BaseSeatBlockEntity seatBe) || !seatBe.hasLockCode()) {
                        original.call();
                        this.noPhysics = false;
                    } else if (entity instanceof Player player) {
                        Optional<SeatEntity> playerSeat = SeatService.getPlayerSeat(player);
                        if (playerSeat.isEmpty() || playerSeat.get().isRemoved()) {
                            original.call();
                            this.noPhysics = false;
                        }
                    }
                },
                () -> {
                    original.call();
                    this.noPhysics = false;
                }
        );
    }
    @WrapMethod(
            method = {"isControlledByLocalInstance"}
    )
    private boolean isFakePlayer(Operation<Boolean> original) {
        if (this.getControllingPassenger() instanceof NPCServerPlayer) {
            return !this.level.isClientSide;
        }
        return original.call();
    }


    @Inject(method = "removeVehicle", at = @At("HEAD"))
    private void edg$onRemoveVehicle(CallbackInfo ci) {
        if (this.vehicle instanceof SeatEntity) {
            this.noPhysics = false;
        }
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public void releaseEntityFromEDGDevice(long lock, boolean forced) {
        Services.WORK_SPACE.tryToDoIfInDevice(Entity.class.cast(this),
                data -> {
                    if (data.getDeviceMainBlockPos() != null && level.getBlockEntity(data.getDeviceMainBlockPos()) instanceof BaseSeatBlockEntity seatBe) {
                        if ((Entity.class.cast(this) instanceof Player player && player.isCreative()) || forced || (seatBe.hasLockCode() && Objects.equals(seatBe.getLockCode(), lock)) || !seatBe.hasLockCode()) {
                            removeVehicle();
                        }
                    }
                }
        );
    }

    @Unique
    ExtraData<Object> edg$ExtraData = new ExtraData<>() {
        final Map<String, Object> extraData = new HashMap<>();
        @Override
        public Map<String, Object> getExtraDataMap() {
            return extraData;
        }

        @Override
        public Object setExtraData(String key, Object value) {
            return extraData.put(key, value);
        }

        @Override
        public void clear() {
            extraData.clear();
        }
    };

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public ExtraData<Object> getExtraEDGData() {
        return edg$ExtraData;
    }
}
