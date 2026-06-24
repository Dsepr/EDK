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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import top.r3944realms.eroticdungeongame.content.item.SignArmorItem;

import java.util.HashMap;
import java.util.Map;

public class SignArmorLayer extends RenderLayer<LivingEntity, EntityModel<LivingEntity>> {

    // ==================== 可配置的旋转限制 ====================

    /** 垂直速度缩放 */
    private static final float VERTICAL_SCALE = 10.0F;
    /** 垂直旋转钳制 [min, max] 度 */
    private static final float VERTICAL_CLAMP_MIN = -6.0F;
    private static final float VERTICAL_CLAMP_MAX = 32.0F;

    /** 前进速度缩放 */
    private static final float FORWARD_SCALE = 100.0F;
    /** 前进旋转钳制 [min, max] 度 */
    private static final float FORWARD_CLAMP_MIN = 0.0F;
    private static final float FORWARD_CLAMP_MAX = 150.0F;

    /** 侧向速度缩放 */
    private static final float SIDEWAYS_SCALE = 100.0F;
    /** 侧向旋转钳制 [min, max] 度 */
    private static final float SIDEWAYS_CLAMP_MIN = -20.0F;
    private static final float SIDEWAYS_CLAMP_MAX = 20.0F;

    /** 基准俯仰角（负值=后仰远离身体） */
    private static final float BASE_PITCH_DEG = -7.5F;

    /** 旋转除数 */
    private static final float FORWARD_DIVISOR = 2.0F;
    private static final float SIDEWAYS_DIVISOR = 2.0F;
    private static final float YAW_BASE_DEG = 180.0F;

    /** 走路弹跳幅度 */
    private static final float WALK_BOB_SCALE = 32.0F;
    /** 蹲下附加上仰 */
    private static final float CROUCH_BONUS = 25.0F;

    /** 旋转平滑系数 (0=无平滑, 1=完全不更新) */
    private static final float SMOOTHING = 0.5F;

    private static final float BASE_YP_ROTATION = 180F;

    private static final double BASE_X_TRANS = 0;
    private static final double BASE_Y_TRANS = -1.5D;
    private static final double BASE_Z_TRANS = 0;



    // ==================== 实现 ====================

    private static final Map<WoodType, SignArmorRenderer> RENDERERS = new HashMap<>();
    private float smoothPitch, smoothRoll, smoothYaw;

    public SignArmorLayer(RenderLayerParent<LivingEntity, EntityModel<LivingEntity>> parent) {
        super(parent);
    }

    @Override
    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight,
                       LivingEntity entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof SignArmorItem signItem)) return;

        // 模型必须有 body 部分才渲染（即 HumanoidModel 子类）
        EntityModel<LivingEntity> parentModel = getParentModel();
        if (!(parentModel instanceof HumanoidModel<?> humanoidModel)) return;

        SignArmorRenderer renderer = RENDERERS.computeIfAbsent(
                signItem.getWoodType(), SignArmorRenderer::new);

        // CapeLayer 式物理 → bipedBody 骨骼旋转
        applyCapeLayerPhysics(entity, partialTick, limbSwing, limbSwingAmount, renderer);

        renderer.prepForRender(entity, chest, EquipmentSlot.CHEST, humanoidModel);
        // 手动触发文字准备 (renderRecursively 绕过 preRender)
        renderer.prepareSignText(signItem);

        poseStack.pushPose();
        humanoidModel.body.translateAndRotate(poseStack);
        // GeckoLib armor 内部坐标系矫正 (GeoArmorRenderer.render 默认应用此变换)
        poseStack.scale(-1, -1, 1);
        poseStack.mulPose(Axis.YP.rotationDegrees(BASE_YP_ROTATION));
        poseStack.translate(BASE_X_TRANS, BASE_Y_TRANS, BASE_Z_TRANS);


        GeoRenderer<SignArmorItem> gr = renderer;
        ResourceLocation modelRes = renderer.getGeoModel().getModelResource(signItem);
        BakedGeoModel baked = renderer.getGeoModel().getBakedModel(modelRes);
        RenderType rt = RenderType.entityCutoutNoCull(
                renderer.getGeoModel().getTextureResource(signItem));
        VertexConsumer vc = buffer.getBuffer(rt);

        for (GeoBone topBone : baked.topLevelBones()) {
            gr.renderRecursively(poseStack, signItem, topBone, rt, buffer, vc,
                    false, partialTick, packedLight, OverlayTexture.NO_OVERLAY,
                    1, 1, 1, 1);
        }
        poseStack.popPose();
    }

    /**
     * 基于 CapeLayer 的速度分解物理。
     * 对 LivingEntity 使用通用字段 (yBodyRot, walkDist, xo/yo/zo)，
     * 走路弹跳使用传入的 limbSwing 参数代替 Player 专属的 bob。
     */
    private void applyCapeLayerPhysics(@NotNull LivingEntity entity, float partialTick,
                                       float limbSwing, float limbSwingAmount,
                                       SignArmorRenderer renderer) {
        float bodyYaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
        float yawRad = bodyYaw * Mth.DEG_TO_RAD;
        double sin = Mth.sin(yawRad);
        double cos = -Mth.cos(yawRad);

        double dx = entity.getX() - entity.xo;
        double dy = entity.getY() - entity.yo;
        double dz = entity.getZ() - entity.zo;

        float forward = (float) (dx * sin + dz * cos) * FORWARD_SCALE;
        forward = Mth.clamp(forward, FORWARD_CLAMP_MIN, FORWARD_CLAMP_MAX);
        if (forward < 0.0F) forward = 0.0F;

        float sideways = (float) (dx * cos - dz * sin) * SIDEWAYS_SCALE;
        sideways = Mth.clamp(sideways, SIDEWAYS_CLAMP_MIN, SIDEWAYS_CLAMP_MAX);

        float vertical = (float) dy * VERTICAL_SCALE;
        vertical = Mth.clamp(vertical, VERTICAL_CLAMP_MIN, VERTICAL_CLAMP_MAX);

        // 走路弹跳：使用 limbSwing 和 walkDist
        float walkDist = Mth.lerp(partialTick, entity.walkDistO, entity.walkDist);
        float bobAmount = Math.min(limbSwingAmount * 1.5F, 1.0F);
        vertical += Mth.sin(walkDist * 6.0F) * WALK_BOB_SCALE * bobAmount;

        if (entity.isCrouching()) {
            vertical += CROUCH_BONUS;
        }

        float targetPitch = BASE_PITCH_DEG + forward / FORWARD_DIVISOR + vertical;
        float targetRoll = sideways / SIDEWAYS_DIVISOR;
        float targetYaw = YAW_BASE_DEG - sideways / SIDEWAYS_DIVISOR;

        float a = SMOOTHING;
        smoothPitch = Mth.lerp(a, smoothPitch, targetPitch);
        smoothRoll = Mth.lerp(a, smoothRoll, targetRoll);
        smoothYaw = Mth.lerp(a, smoothYaw, targetYaw);

        renderer.getGeoModel().getBone("bipedBody").ifPresent(b -> {
            b.setRotX(smoothPitch * Mth.DEG_TO_RAD);
            b.setRotY(smoothYaw * Mth.DEG_TO_RAD);
            b.setRotZ(smoothRoll * Mth.DEG_TO_RAD);
        });
    }
}
