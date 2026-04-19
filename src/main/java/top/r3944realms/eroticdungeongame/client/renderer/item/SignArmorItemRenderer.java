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
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.SignText;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.item.SignArmorItem;
import top.r3944realms.eroticdungeongame.util.ColorUtil;

public class SignArmorItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final SignArmorItem item;

    public SignArmorItemRenderer(SignArmorItem item) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(),
                Minecraft.getInstance().getEntityModels());
        this.item = item;
    }

    @Override
    public void renderByItem(@NotNull ItemStack stack, @NotNull ItemDisplayContext transformType,
                             @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource,
                             int packedLight, int packedOverlay) {

        // 1. 渲染原版 JSON 模型
        Minecraft mc = Minecraft.getInstance();
        ItemRenderer itemRenderer = mc.getItemRenderer();
        BakedModel bakedModel = itemRenderer.getModel(stack, null, null, 0);

        // 使用原版渲染器渲染模型
        itemRenderer.render(stack, transformType, false, poseStack, bufferSource, packedLight, packedOverlay, bakedModel);

        // 2. 在模型之上渲染文字
        renderSignText(stack, transformType, poseStack, bufferSource, packedLight);
    }

    private void renderSignText(ItemStack stack, ItemDisplayContext transformType,
                                PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        SignText signText = item.getSignText(stack);
        if (signText == null) return;

        // 检查是否有文字内容
        boolean hasText = false;
        for (int i = 0; i < 4; i++) {
            if (!signText.getMessage(i, false).getString().isEmpty()) {
                hasText = true;
                break;
            }
        }
        if (!hasText) return;

        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;

        poseStack.pushPose();

        // 根据不同显示模式调整文字位置和缩放
        applyTransform(transformType, poseStack);

        boolean hasGlowingText = signText.hasGlowingText();
        int textColor = signText.getColor().getTextColor();
        int darkColor = ColorUtil.getDarkColor(signText);
        int glowLight = hasGlowingText ? 15728880 : packedLight;

        // 渲染4行文字
        for (int line = 0; line < 4; line++) {
            String message = signText.getMessage(line, false).getString();
            if (message.isEmpty()) continue;

            float xOffset = -font.width(message) / 2.0f;
            float yOffset = line * item.getTextLineHeight() - ((float) (4 * item.getTextLineHeight()) / 2);

            if (hasGlowingText) {
                font.drawInBatch8xOutline(
                        FormattedCharSequence.forward(message, Style.EMPTY),
                        xOffset, yOffset,
                        textColor, darkColor,
                        poseStack.last().pose(),
                        bufferSource,
                        glowLight
                );
            } else {
                font.drawInBatch(
                        message,
                        xOffset, yOffset,
                        textColor,
                        false,
                        poseStack.last().pose(),
                        bufferSource,
                        Font.DisplayMode.NORMAL,
                        0,
                        packedLight
                );
            }
        }

        poseStack.popPose();
    }

    private void applyTransform(@NotNull ItemDisplayContext transformType, PoseStack poseStack) {
        switch (transformType) {
            case GUI -> {
                // 物品栏显示
                poseStack.translate(8, 4, 0);
                poseStack.scale(0.025f, 0.025f, 0.025f);
                poseStack.mulPose(Axis.ZP.rotationDegrees(180));
            }
            case GROUND -> {
                // 掉落物实体
                poseStack.translate(8, 2, 0);
                poseStack.scale(0.03f, 0.03f, 0.03f);
            }
            case FIRST_PERSON_RIGHT_HAND, FIRST_PERSON_LEFT_HAND -> {
                // 第一人称手持
                poseStack.translate(6, 4, 5);
                poseStack.scale(0.02f, 0.02f, 0.02f);
            }
            case THIRD_PERSON_RIGHT_HAND, THIRD_PERSON_LEFT_HAND -> {
                // 第三人称手持
                poseStack.translate(4, 2, 3);
                poseStack.scale(0.02f, 0.02f, 0.02f);
            }
            case FIXED -> {
                // 展示框
                poseStack.translate(8, 4, 0);
                poseStack.scale(0.025f, 0.025f, 0.025f);
            }
            default -> {
                poseStack.translate(8, 4, 0);
                poseStack.scale(0.025f, 0.025f, 0.025f);
            }
        }
    }
}
