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

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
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
import top.r3944realms.eroticdungeongame.client.util.RendererUtil;
import top.r3944realms.eroticdungeongame.content.item.SignArmorItem;
import top.r3944realms.eroticdungeongame.util.IEDGEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class SignArmorLayer extends RenderLayer<LivingEntity, EntityModel<LivingEntity>> {

    // ==================== 可配置的旋转限制 ====================

    /** 垂直速度缩放 */
    private static final float VERTICAL_SCALE = 10.0F;
    /** 垂直旋转钳制 [min, max] 度 */
    private static final float VERTICAL_CLAMP_MIN = -6.0F;
    private static final float VERTICAL_CLAMP_MAX = 32.0F;

    /** 前进速度缩放 */
    private static final float FORWARD_SCALE = 100.0F;
    /** 前进旋转钳制 [min, max] 度 - 限制后仰 */
    private static final float FORWARD_CLAMP_MIN = 0.0F;      // 不允许后仰
    private static final float FORWARD_CLAMP_MAX = 150.0F;    // 允许前倾

    /** 侧向速度缩放 */
    private static final float SIDEWAYS_SCALE = 100.0F;
    /** 侧向旋转钳制 [min, max] 度 */
    private static final float SIDEWAYS_CLAMP_MIN = -20.0F;
    private static final float SIDEWAYS_CLAMP_MAX = 20.0F;

    /** 基准俯仰角（改为0或正值，避免初始后仰） */
    private static final float BASE_PITCH_DEG = 0.0F;  // 改为0，不再默认后仰

    /** 旋转除数 */
    private static final float FORWARD_DIVISOR = 2.0F;
    private static final float SIDEWAYS_DIVISOR = 2.0F;
    private static final float YAW_BASE_DEG = 180.0F;

    /** 走路弹跳幅度 - 减小以减少上下晃动 */
    private static final float WALK_BOB_SCALE = 16.0F;  // 从32减半
    /** 蹲下附加上仰 - 减小 */
    private static final float CROUCH_BONUS = 20.0F;    // 从25减小

    /** 旋转平滑系数 */
    private static final float SMOOTHING = 0.5F;

    /** 最终俯仰角总范围限制 [min, max] 度 - 新增 */
    private static final float TOTAL_PITCH_MIN = -10.0F;   // 最小后仰10度
    private static final float TOTAL_PITCH_MAX = 45.0F;    // 最大前倾45度

    private static final float BASE_YP_ROTATION = 180F;
    private static final double BASE_X_TRANS = 0;
    private static final double BASE_Y_TRANS = -1.5D;
    private static final double BASE_Z_TRANS = 0;



    // ==================== 实现 ====================

    private static final Map<WoodType, SignArmorRenderer> RENDERERS = new HashMap<>();

    /**
     * Guava Cache 存储每个实体的平滑值
     * - expireAfterAccess: 5分钟无访问自动过期，防止内存泄漏
     * - maximumSize: 限制最大条目数，防止无限增长
     */
    private static final Cache<UUID, SmoothValues> SMOOTH_VALUES = CacheBuilder.newBuilder()
            .expireAfterAccess(5, TimeUnit.MINUTES)  // 5分钟无访问自动清理
            .maximumSize(1000)                       // 最多缓存1000个实体
            .build();

    // 内部类存储平滑值
    private static class SmoothValues {
        float pitch;
        float roll;
        float yaw;

        SmoothValues() {
            this.pitch = 0f;
            this.roll = 0f;
            this.yaw = 0f;
        }

        // 方便调试的 toString
        @Override
        public String toString() {
            return String.format("SmoothValues{pitch=%.2f, roll=%.2f, yaw=%.2f}", pitch, roll, yaw);
        }
    }
    public SignArmorLayer(RenderLayerParent<LivingEntity, EntityModel<LivingEntity>> parent) {
        super(parent);
    }

    @Override
    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight,
                       @NotNull LivingEntity entity, float limbSwing, float limbSwingAmount,
                       float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof SignArmorItem signItem)) return;

        // 模型必须有 body 部分才渲染（即 HumanoidModel 子类）
        EntityModel<LivingEntity> parentModel = getParentModel();
        HumanoidModel<?> humanoidModel = RendererUtil.DEFAULT_HUMANOID_MODEL;
        if (parentModel instanceof HumanoidModel<?> _humanoidModel) {
            humanoidModel = _humanoidModel;
        }

        SignArmorRenderer renderer = RENDERERS.computeIfAbsent(
                signItem.getWoodType(), SignArmorRenderer::new);

        // CapeLayer 式物理 → bipedBody 骨骼旋转
        applyCapeLayerPhysics(entity, partialTick, limbSwing, limbSwingAmount, renderer);

        renderer.prepForRender(entity, chest, EquipmentSlot.CHEST, humanoidModel);
        // 手动触发文字准备 (renderRecursively 绕过 preRender)
        renderer.prepareSignText(signItem);

        poseStack.pushPose();
        if (humanoidModel != RendererUtil.DEFAULT_HUMANOID_MODEL) humanoidModel.body.translateAndRotate(poseStack);
        // GeckoLib armor 内部坐标系矫正 (GeoArmorRenderer.render 默认应用此变换)
        poseStack.scale(-1, -1, 1);
        poseStack.mulPose(Axis.YP.rotationDegrees(BASE_YP_ROTATION));
        poseStack.translate(BASE_X_TRANS, BASE_Y_TRANS, BASE_Z_TRANS +0.03f);


        GeoRenderer<SignArmorItem> armorRenderer = renderer;
        ResourceLocation modelRes = renderer.getGeoModel().getModelResource(signItem);
        BakedGeoModel baked = renderer.getGeoModel().getBakedModel(modelRes);
        RenderType rt = RenderType.entityCutoutNoCull(
                renderer.getGeoModel().getTextureResource(signItem));
        VertexConsumer vc = buffer.getBuffer(rt);

        for (GeoBone topBone : baked.topLevelBones()) {
            armorRenderer.renderRecursively(poseStack, signItem, topBone, rt, buffer, vc,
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
        // ============ 1. 计算基础运动数据 ============
        float bodyYaw = Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
        float yawRad = bodyYaw * Mth.DEG_TO_RAD;
        double sin = Mth.sin(yawRad);
        double cos = -Mth.cos(yawRad);

        double dx = entity.getX() - entity.xo;
        double dy = entity.getY() - entity.yo;
        double dz = entity.getZ() - entity.zo;

        // ============ 2. 计算各方向速度分量 ============
        float forwardRaw = (float) (dx * sin + dz * cos) * FORWARD_SCALE;
        float sidewaysRaw = (float) (dx * cos - dz * sin) * SIDEWAYS_SCALE;
        float verticalRaw = (float) dy * VERTICAL_SCALE;

        // ============ 3. 应用钳制 ============
        float forward = Mth.clamp(forwardRaw, FORWARD_CLAMP_MIN, FORWARD_CLAMP_MAX);
        float sideways = Mth.clamp(sidewaysRaw, SIDEWAYS_CLAMP_MIN, SIDEWAYS_CLAMP_MAX);
        float vertical = Mth.clamp(verticalRaw, VERTICAL_CLAMP_MIN, VERTICAL_CLAMP_MAX);

        // ============ 4. 走路弹跳（减小影响） ============
        float walkDist = Mth.lerp(partialTick, entity.walkDistO, entity.walkDist);
        float bobAmount = Math.min(limbSwingAmount * 1.5F, 1.0F);
        float walkBob = Mth.sin(walkDist * 6.0F) * WALK_BOB_SCALE * bobAmount;
        vertical += walkBob;

        // ============ 5. 蹲下修正（减小影响） ============
        if (entity.isCrouching()) {
            vertical += CROUCH_BONUS;
        }

        // ============ 6. 计算目标旋转角度 ============
        // 俯仰角
        float targetPitch = BASE_PITCH_DEG + forward / FORWARD_DIVISOR + vertical;

        // **关键修改：限制总俯仰角范围，防止穿模**
        targetPitch = Mth.clamp(targetPitch, TOTAL_PITCH_MIN, TOTAL_PITCH_MAX);

        float targetRoll = sideways / SIDEWAYS_DIVISOR;
        float targetYaw = YAW_BASE_DEG - sideways / SIDEWAYS_DIVISOR;

        // ============ 7. 从 Guava Cache 获取该实体的平滑值 ============
        UUID uuid = entity.getUUID();
        SmoothValues smooth;
        try {
            smooth = SMOOTH_VALUES.get(uuid, SmoothValues::new);
        } catch (Exception e) {
            // 如果获取失败，创建新实例
            smooth = new SmoothValues();
            SMOOTH_VALUES.put(uuid, smooth);
        }

        // ============ 8. 平滑插值 ============
        float a = SMOOTHING;
        smooth.pitch = Mth.lerp(a, smooth.pitch, targetPitch);
        smooth.roll = Mth.lerp(a, smooth.roll, targetRoll);
        smooth.yaw = Mth.lerp(a, smooth.yaw, targetYaw);

        // ============ 9. 获取实体额外数据 ============
        float exPitch;
        float exRoll;
        float exYaw;

        if (entity instanceof IEDGEntity iedgEntity) {
            if (iedgEntity.getExtraEDGData().getExtraData("exSignArmorPitch") instanceof Float f) exPitch = f;
            else {
                exPitch = 0f;
            }
            if (iedgEntity.getExtraEDGData().getExtraData("exSignArmorRoll") instanceof Float f) exRoll = f;
            else {
                exRoll = 0f;
            }
            if (iedgEntity.getExtraEDGData().getExtraData("exSignArmorYaw") instanceof Float f) exYaw = f;
            else {
                exYaw = 0f;
            }
        } else {
            exRoll = 0f;
            exYaw = 0f;
            exPitch = 0f;
        }

        // ============ 10. 应用到模型骨骼 ============
        SmoothValues finalSmooth = smooth;
        renderer.getGeoModel().getBone("bipedBody").ifPresent(b -> {
            b.setRotX((finalSmooth.pitch + exPitch) * Mth.DEG_TO_RAD);
            b.setRotY((finalSmooth.yaw + exYaw) * Mth.DEG_TO_RAD);
            b.setRotZ((finalSmooth.roll + exRoll) * Mth.DEG_TO_RAD);
        });
    }
}
