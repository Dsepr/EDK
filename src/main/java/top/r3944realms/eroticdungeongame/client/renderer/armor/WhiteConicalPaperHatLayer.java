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
package top.r3944realms.eroticdungeongame.client.renderer.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import top.r3944realms.eroticdungeongame.client.util.RendererUtil;
import top.r3944realms.eroticdungeongame.content.item.WhiteConicalPaperHatItem;

public class WhiteConicalPaperHatLayer extends RenderLayer<LivingEntity, EntityModel<LivingEntity>> {

    private final WhiteConicalPaperHatRenderer renderer = new WhiteConicalPaperHatRenderer();
    private float headYaw, headPitch;

    public WhiteConicalPaperHatLayer(RenderLayerParent<LivingEntity, EntityModel<LivingEntity>> parent) {
        super(parent);
    }

    @Override
    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight,
                       @NotNull LivingEntity entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {

        // 检查是否穿戴了白纸锥形帽
        ItemStack helmet = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (!(helmet.getItem() instanceof WhiteConicalPaperHatItem)) return;

        // 获取父模型（必须是 HumanoidModel 才能正确获取头部变换）
        EntityModel<LivingEntity> parentModel = getParentModel();
        HumanoidModel<?> humanoidModel = RendererUtil.DEFAULT_HUMANOID_MODEL;
        if (parentModel instanceof HumanoidModel<?> _humanoidModel) {
            humanoidModel = _humanoidModel;
        }

        // 保存头部旋转角度用于后续渲染
        this.headYaw = netHeadYaw;
        this.headPitch = headPitch;

        // 准备渲染
        renderer.prepForRender(entity, helmet, EquipmentSlot.HEAD, humanoidModel);

        poseStack.pushPose();

        // 应用头部变换
        humanoidModel.head.translateAndRotate(poseStack);

        // GeckoLib 坐标系调整
        poseStack.scale(1.5F, 1.5F, 1.5F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));

        // 调整帽子位置（根据模型调整这些值）
        poseStack.translate(0.0D, -1.66D, 0.0D);
        // 对于头盔，稍微缩小一点以适应头部
        float scale = 1.0F;
        poseStack.scale(scale, scale, scale);

        // 获取模型和渲染器
        GeoRenderer<WhiteConicalPaperHatItem> armorRenderer = renderer;
        ResourceLocation modelRes = renderer.getGeoModel().getModelResource(
                (WhiteConicalPaperHatItem) helmet.getItem()
        );
        BakedGeoModel baked = renderer.getGeoModel().getBakedModel(modelRes);

        // 获取渲染类型
        RenderType rt = RenderType.entityCutoutNoCull(
                renderer.getGeoModel().getTextureResource((WhiteConicalPaperHatItem) helmet.getItem())
        );
        VertexConsumer vc = buffer.getBuffer(rt);

        // 递归渲染所有骨骼
        for (GeoBone topBone : baked.topLevelBones()) {
            armorRenderer.renderRecursively(
                    poseStack,
                    (WhiteConicalPaperHatItem) helmet.getItem(),
                    topBone,
                    rt,
                    buffer,
                    vc,
                    false,
                    partialTick,
                    packedLight,
                    OverlayTexture.NO_OVERLAY,
                    1.0F, 1.0F, 1.0F, 1.0F
            );
        }

        poseStack.popPose();
    }
}