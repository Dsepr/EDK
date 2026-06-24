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

import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.raw.pojo.Bone;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import top.r3944realms.eroticdungeongame.client.model.item.SignArmorModel;
import top.r3944realms.eroticdungeongame.content.item.SignArmorItem;
import top.r3944realms.eroticdungeongame.util.ColorUtil;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.function.Consumer;

public class SignArmorRenderer extends GeoArmorRenderer<SignArmorItem> {
    private static final float TEXT_SCALE = 0.015625F * 0.9f;
    private static final float LINE_HEIGHT = 9.5F;

    // 文字在 bone 局部空间的偏移（手调值，对应牌面在 bone pivot 的相对位置）
    // bone pivot = [0, 24, 0], board face center ≈ [0, 21, -2.025]
    // 相对 pivot = [0, -3, -2.025] BB单位 → /16 → /TEXT_SCALE → 手调修正
    private static final float BONE_LOCAL_TEXT_Y = (-3f / 16f) / TEXT_SCALE - 43;
    private static final float BONE_LOCAL_TEXT_Z = (-2.025f / 16f) / TEXT_SCALE + 30;
    private static final float BONE_ROTATE_XP = 7.5f;

    private float crouchingYOffset;

    private FormattedCharSequence[] signMessages;
    private boolean signHasGlowingText;
    private int signTextColor;
    private int signDarkColor;

    private static class CapePhysics {
        Vec3 prevPos = Vec3.ZERO;
        float prevYRot;
        float accYaw, accPitch, accRoll;
        float targetYaw, targetPitch, targetRoll;
        float walkTime;
        boolean wasOnGround;
    }

    public SignArmorRenderer(WoodType woodType) {
        super(new SignArmorModel(woodType));
    }

    @Override
    public void preRender(PoseStack poseStack, SignArmorItem animatable, BakedGeoModel model,
                          @Nullable MultiBufferSource bufferSource, @Nullable VertexConsumer buffer,
                          boolean isReRender, float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {
        super.preRender(poseStack, animatable, model, bufferSource, buffer,
                isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);

        if (currentEntity != null && currentEntity.isCrouching()) {
            crouchingYOffset = -4.5f;
            this.model.getBone("bipedBody")
                    .ifPresent(geoBone -> geoBone.setPosY(crouchingYOffset));
        } else {
            crouchingYOffset = 0;
        }

        prepareSignText(animatable);
    }

    @Override
    public void renderRecursively(PoseStack poseStack, SignArmorItem animatable, GeoBone bone,
                                   RenderType renderType, MultiBufferSource bufferSource,
                                   VertexConsumer buffer, boolean isReRender, float partialTick,
                                   int packedLight, int packedOverlay,
                                   float red, float green, float blue, float alpha) {
        super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource,
                buffer, isReRender, partialTick, packedLight, packedOverlay,
                red, green, blue, alpha);

        if ("bone".equals(bone.getName()) && signMessages != null) {
            renderSignTextInBoneSpace(poseStack, bufferSource, packedLight);
        }
    }

    // ==================== 文字渲染 ====================

    void prepareSignText(SignArmorItem armorItem) {
        SignText signText = armorItem.getSignText(currentStack);
        if (signText == null) { signMessages = null; return; }
        boolean any = false;
        for (int i = 0; i < 4; i++) {
            if (!signText.getMessage(i, false).getString().isEmpty()) { any = true; break; }
        }
        if (!any) { signMessages = null; return; }

        signHasGlowingText = signText.hasGlowingText();
        signDarkColor = ColorUtil.getDarkColor(signText);
        signTextColor = signHasGlowingText ? signText.getColor().getTextColor() : signDarkColor;

        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        int maxWidth = armorItem.getMaxTextLineWidth();
        FormattedCharSequence[] msgs = signText.getRenderMessages(mc.isTextFilteringEnabled(), split -> {
            List<FormattedCharSequence> l = font.split(split, maxWidth);
            return l.isEmpty() ? FormattedCharSequence.EMPTY : l.get(0);
        });
        signMessages = new FormattedCharSequence[4];
        for (int i = 0; i < 4; i++) {
            signMessages[i] = msgs[i] != null ? msgs[i] : null;
        }
    }

    /**
     * 在 bone 骨骼局部空间中渲染文字。
     * PoseStack 已累积了 bipedBody → bone 的完整层级变换（含任意角度骨骼旋转），
     * 此处的 translate 在已旋转空间中位移至牌面位置，无需手动 mulPose。
     */
    private void renderSignTextInBoneSpace(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        if (signMessages == null) return;

        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        int light = signHasGlowingText ? 15728880 : packedLight;

        poseStack.pushPose();
        poseStack.scale(-TEXT_SCALE, -TEXT_SCALE, -TEXT_SCALE);
        poseStack.translate(0, BONE_LOCAL_TEXT_Y, BONE_LOCAL_TEXT_Z);
        poseStack.mulPose(Axis.XP.rotationDegrees(BONE_ROTATE_XP));

        for (int i = 0; i < 4; i++) {
            FormattedCharSequence message = signMessages[i];
            if (message == null) continue;

            float x = -font.width(message) / 2f;
            float y = i * LINE_HEIGHT - 4 * LINE_HEIGHT / 2f;

            if (signHasGlowingText) {
                font.drawInBatch8xOutline(
                        message, x, y, signTextColor, signDarkColor,
                        poseStack.last().pose(), bufferSource, light);
            } else {
                font.drawInBatch(
                        message, x, y, signTextColor,
                        false, poseStack.last().pose(), bufferSource,
                        Font.DisplayMode.POLYGON_OFFSET, 0, light);
            }
        }

        poseStack.popPose();
    }

    @Override
    public void actuallyRender(PoseStack poseStack, SignArmorItem animatable, BakedGeoModel model,
                                RenderType renderType, MultiBufferSource bufferSource,
                                VertexConsumer buffer, boolean isReRender, float partialTick,
                                int packedLight, int packedOverlay,
                                float red, float green, float blue, float alpha) {
        super.actuallyRender(poseStack, animatable, model, renderType, bufferSource,
                buffer, isReRender, partialTick, packedLight, packedOverlay,
                red, green, blue, alpha);
        signMessages = null;
    }
}
