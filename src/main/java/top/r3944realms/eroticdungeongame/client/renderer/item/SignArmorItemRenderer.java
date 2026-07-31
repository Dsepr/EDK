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

package top.r3944realms.eroticdungeongame.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.SignText;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import top.r3944realms.eroticdungeongame.client.model.armor.SignArmorModel;
import top.r3944realms.eroticdungeongame.content.item.SignArmorItem;
import top.r3944realms.eroticdungeongame.util.ColorUtil;

import java.util.List;

public class SignArmorItemRenderer extends GeoItemRenderer<SignArmorItem> {
    private static final float TEXT_SCALE = 0.015625F * 0.9f;
    private static final float LINE_HEIGHT = 9.5F;
    private static final float BONE_ROTATE_XP = 7.5f;

    // 文字在 bone 局部空间的偏移（bone pivot [0,24,0], face cube [0,21,-2.025]）
    private static final float BONE_LOCAL_TEXT_Y = (-3f / 16f) / TEXT_SCALE - 43;
    private static final float BONE_LOCAL_TEXT_Z = (-2.025f / 16f) / TEXT_SCALE + 30;

    private final SignArmorItem item;
    private FormattedCharSequence[] signMessages;
    private boolean signHasGlowingText;
    private int signTextColor;
    private int signDarkColor;

    public SignArmorItemRenderer(@NotNull SignArmorItem item) {
        super(new SignArmorModel(item.getWoodType()));
        this.item = item;
    }

    @Override
    public void preRender(PoseStack poseStack, SignArmorItem animatable, BakedGeoModel model,
                          MultiBufferSource bufferSource, VertexConsumer buffer,
                          boolean isReRender, float partialTick, int packedLight, int packedOverlay,
                          float red, float green, float blue, float alpha) {

        // 调用父类的preRender（这会应用GeckoLib的默认变换）
        super.preRender(poseStack, animatable, model, bufferSource, buffer,
                isReRender, partialTick, packedLight, packedOverlay,
                red, green, blue, alpha);
    }
    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext transformType,
                             @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource,
                             int packedLight, int packedOverlay) {
        prepareSignText(stack);
        // 获取模型
        BakedGeoModel model = this.getGeoModel().getBakedModel(
                this.getGeoModel().getModelResource(this.animatable)
        );
        float rx = 0, ry = 0, rz = 0, tx = 0, ty = 0, tz = 0;
        boolean t = false;
        switch (transformType) {
            case NONE, THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND,
                 FIRST_PERSON_RIGHT_HAND, HEAD -> {

            }
            case GUI -> {
                ry = 60;
                rz = 0;
                t = true;
            }
        }
        // 找到"bone"骨骼并固定其旋转
        for (CoreGeoBone bone : model.getBones()) {
            if ("bipedBody".equals(bone.getName())) {
                if (t) {
                    bone.setPosX(tx);
                    bone.setPosY(ty);
                    bone.setPosZ(tz);
                }
                bone.setRotX(rx);
                bone.setRotY(ry);
                bone.setRotZ(rz);
            }

        }

        super.renderByItem(stack, transformType, poseStack, bufferSource, packedLight, packedOverlay);
        signMessages = null;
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

        // 当遍历到 "bone" 骨骼时渲染文字
        if ("bone".equals(bone.getName()) && signMessages != null) {
            renderSignTextInBoneSpace(poseStack, bufferSource, packedLight);
        }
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

    private void prepareSignText(ItemStack stack) {
        SignText signText = item.getSignText(stack);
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
        int maxWidth = item.getMaxTextLineWidth();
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
     * PoseStack 已累积了完整的层级变换（含任意角度骨骼旋转），
     * 此处的 translate 在已旋转空间中位移至牌面位置。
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
}