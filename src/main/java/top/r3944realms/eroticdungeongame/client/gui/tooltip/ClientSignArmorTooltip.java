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

package top.r3944realms.eroticdungeongame.client.gui.tooltip;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.tooltip.SignArmorTooltip;
import top.r3944realms.eroticdungeongame.util.ColorUtil;

public class ClientSignArmorTooltip implements ClientTooltipComponent {
    public static final ResourceLocation SIGN_BASE = EroticDungeon.mrl("textures/gui/hanging_signs/");
    private static final int SIGN_WIDTH = 16;
    private static final int SIGN_HEIGHT = 16;
    private static final int TOOLTIP_SCALE = 5;
    private static final int TEXT_SCALE = 1;

    private final SignText signText;
    private final ResourceLocation texture;
    private final String[] messages;

    private final int textLineHeight;
    private final int textLineWidth;

    public ClientSignArmorTooltip(@NotNull SignArmorTooltip tooltip) {
        this(tooltip.signText(), tooltip.woodType(), tooltip.textLineHeight(), tooltip.textLineWidth());
    }

    public ClientSignArmorTooltip(SignText signText, @NotNull WoodType woodType, int textLineHeight, int textLineWidth) {
        this.signText = signText;
        this.texture = SIGN_BASE.withSuffix(woodType.name() + ".png");
        this.textLineHeight = textLineHeight;
        this.textLineWidth = textLineWidth;
        this.messages = new String[4];
        for (int i = 0; i < 4; i++) {
            this.messages[i] = signText.getMessage(i, false).getString();
        }
    }

    @Override
    public int getHeight() {
        return (SIGN_HEIGHT * TOOLTIP_SCALE) + 8;
    }

    @Override
    public int getWidth(@NotNull Font font) {
        return (SIGN_WIDTH * TOOLTIP_SCALE) + 8;
    }
    @Override
    public void renderImage(@NotNull Font font, int tooltipX, int tooltipY, @NotNull GuiGraphics guiGraphics) {
        PoseStack poseStack = guiGraphics.pose();
        poseStack.pushPose();

        // 移动到工具提示位置
        poseStack.translate(tooltipX + 4, tooltipY + 4, 100);
        poseStack.scale(TOOLTIP_SCALE , TOOLTIP_SCALE, 1.0F);

        // 渲染告示牌背景
        guiGraphics.blit(texture, 0, 0, 0, 0, SIGN_WIDTH, SIGN_HEIGHT, SIGN_WIDTH, SIGN_HEIGHT);

        poseStack.popPose();
        renderTextOnGraphics(font, tooltipX, tooltipY, poseStack.last().pose(), guiGraphics.bufferSource());
    }

    public void renderTextOnGraphics(@NotNull Font font, int tooltipX, int tooltipY, @NotNull Matrix4f matrix4f, @NotNull MultiBufferSource.BufferSource bufferSource) {
        PoseStack poseStack = new PoseStack();
        poseStack.pushPose();
        poseStack.mulPoseMatrix(matrix4f);

        // 移动到文字位置（告示牌中央）
        int centerX = tooltipX + 4 + (SIGN_WIDTH * TOOLTIP_SCALE) / 2;
        int centerY = tooltipY + 4 + (SIGN_HEIGHT * TOOLTIP_SCALE) / 2 + 28;

        poseStack.translate(centerX, centerY - (textLineHeight * 1.5), 200);
        poseStack.scale(TEXT_SCALE, TEXT_SCALE, 1.0F);

        int textColor = signText.getColor().getTextColor();
        int darkColor = ColorUtil.getDarkColor(signText);
        int lineHeight = textLineHeight;
        boolean hasGlowingText = signText.hasGlowingText();

        // 发光文字使用高亮度
        int glowLight = 15728880;

        for (int i = 0; i < messages.length; i++) {
            String message = messages[i];
            if (message != null && !message.isEmpty()) {
                int yOffset = i * lineHeight - (lineHeight * 2);
                float xOffset = -font.width(message) / 2.0F;

                if (hasGlowingText) {
                    // 使用原版发光文字渲染方法
                    font.drawInBatch8xOutline(
                            FormattedCharSequence.forward(message, Style.EMPTY),
                            xOffset,
                            yOffset,
                            textColor,      // 内部颜色
                            darkColor,      // 轮廓颜色
                            poseStack.last().pose(),
                            bufferSource,
                            glowLight
                    );
                } else {
                    // 普通文字
                    font.drawInBatch(
                            message,
                            xOffset,
                            yOffset,
                            textColor,
                            false,
                            poseStack.last().pose(),
                            bufferSource,
                            Font.DisplayMode.NORMAL,
                            0,
                            15728880
                    );
                }
            }
        }

        poseStack.popPose();
        bufferSource.endBatch();
    }
}
