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

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.r3944realms.eroticdungeongame.client.renderer.armor.SignArmorLayer;
import top.r3944realms.eroticdungeongame.client.renderer.armor.WhiteConicalPaperHatLayer;

@Mixin(LivingEntityRenderer.class)
public class MixinLivingEntityRenderer {

    @SuppressWarnings({"unchecked"})
    @Inject(method = "<init>", at = @At("RETURN"))
    private void edg$addSignArmorLayer(CallbackInfo ci) {
        var livingEntityRenderer = LivingEntityRenderer.class.cast(this);
        livingEntityRenderer.addLayer(
                new SignArmorLayer(
                        (RenderLayerParent<LivingEntity, EntityModel<LivingEntity>>) this)
        );
        livingEntityRenderer.addLayer(
                new WhiteConicalPaperHatLayer(
                        (RenderLayerParent<LivingEntity, EntityModel<LivingEntity>>) this)
        );
    }
}
