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

package top.r3944realms.eroticdungeongame.content.block.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;
import top.r3944realms.eroticdungeongame.core.register.EDGBlockEntities;

public class KneelDisplayRackBlockEntity extends BaseSeatBlockEntity {
    public KneelDisplayRackBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(EDGBlockEntities.KNEEL_DISPLAY_RACK.get(), blockPos, blockState);
    }

    @Override
    public void passengerRot(@NotNull Entity passenger, @NotNull SeatEntity seat) {
        super.passengerRot(passenger, seat);
        // 仅允许头部左右旋转（偏航角），锁定俯仰角
        // 限制俯仰角范围
        if (passenger instanceof LivingEntity living) {
            float currentPitch = living.getXRot();
            float targetPitch = 0f;

            // 指数平滑，类似弹性效果
            float decay = 0.85f; // 衰减因子，0-1之间
            float newPitch = currentPitch * decay + targetPitch * (1 - decay);

            // 当角度足够小时归零
            if (Math.abs(newPitch) < 0.001f) {
                living.setXRot(0f);
            } else {
                living.setXRot(newPitch);
            }
        }
    }
}
