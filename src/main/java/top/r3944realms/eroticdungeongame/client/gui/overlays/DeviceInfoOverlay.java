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

package top.r3944realms.eroticdungeongame.client.gui.overlays;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.config.EDGConfig;
import top.r3944realms.eroticdungeongame.content.block.blockentity.BaseSeatBlockEntity;
import top.r3944realms.eroticdungeongame.content.util.FurnitureHelper;

public enum DeviceInfoOverlay implements IGuiOverlay {
    INSTANCE;
    private float alpha = 0f;
    private long lastUpdateTime = 0;
    private boolean isShowing = false;
    private float easeInOutCubic(float t) {
        return t < 0.5f ? 4 * t * t * t : 1 - (float) Math.pow(-2 * t + 2, 3) / 2;
    }
    private static final Minecraft mc = Minecraft.getInstance();
    public static boolean shouldNotShowOverlay() {
        return mc.level == null || mc.player == null || mc.player.isSpectator() || !EDGConfig.COMMON.SHOW_LOCK_OVERLAY.get();
    }
    @Override
    public void render(ForgeGui gui, GuiGraphics guiGraphics, float partialTick, int screenWidth, int screenHeight) {
        if (shouldNotShowOverlay()) return;
        if (!EDGConfig.COMMON.SHOW_LOCK_OVERLAY.get()) return;

        BlockPos lookingAtBlock = getLookingAtBlock();
        boolean shouldShow = false;

        if (lookingAtBlock != null) {
            assert mc.level != null;
            BaseSeatBlockEntity seatBlockEntity = FurnitureHelper.getSeatBlockEntity(mc.level, lookingAtBlock);
            if (seatBlockEntity != null && seatBlockEntity.hasLockCode()) {
                shouldShow = true;
            }
        }

        long currentTime = System.currentTimeMillis();
        float deltaTime = Math.min(0.05f, (currentTime - lastUpdateTime) / 1000f);
        lastUpdateTime = currentTime;

        if (shouldShow && !isShowing) {
            isShowing = true;
        } else if (!shouldShow && isShowing) {
            isShowing = false;
        }

        // 使用缓动函数使动画更平滑
        float fadeDuration = 0.3f; // 淡入淡出持续时间（秒）
        float targetAlpha = isShowing ? 1f : 0f;

        if (Math.abs(alpha - targetAlpha) < 0.01f) {
            alpha = targetAlpha;
        } else {
            float step = deltaTime / fadeDuration;
            if (isShowing) {
                alpha = Math.min(1f, alpha + step);
            } else {
                alpha = Math.max(0f, alpha - step);
            }
        }

        if (alpha > 0.01f) {
            // 应用缓动效果到alpha值
            float easedAlpha = easeInOutCubic(alpha);
            renderLockText(guiGraphics, screenWidth, screenHeight, easedAlpha);
        }
    }

    private void renderLockText(GuiGraphics guiGraphics, int screenWidth, int screenHeight, float alpha) {
        String message = Component.translatable("eroticdungeongame.overlay.info.device.locked").getString();

        Player player = mc.player;
        BlockPos lookingAtBlock = getLookingAtBlock();
        if (player != null && lookingAtBlock != null) {
            assert mc.level != null;
            BaseSeatBlockEntity seatBlockEntity = FurnitureHelper.getSeatBlockEntity(mc.level, lookingAtBlock);
            if (seatBlockEntity != null) {
                double distance = Math.sqrt(player.distanceToSqr(seatBlockEntity.getBlockPos().getCenter()));
                double maxDistance = 5.0;
                double minDistance = 2.0;

                float scale;
                if (distance >= maxDistance) {
                    scale = 0.8f;
                } else if (distance <= minDistance) {
                    scale = 1.5f;
                } else {
                    double t = (distance - minDistance) / (maxDistance - minDistance);
                    scale = (float) (1.5 - t * 0.7);
                }

                // 计算颜色，包含alpha通道
                int color = (int)(alpha * 255) << 24 | 0xFF5555; // 保留红色，应用alpha

                int scaledTextWidth = (int)(mc.font.width(message) * scale);
                int x = (screenWidth - scaledTextWidth) / 2;
                int y = screenHeight - 80;

                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(x, y, 0);
                guiGraphics.pose().scale(scale, scale, scale);
                guiGraphics.drawString(mc.font, message, 0, 0, color);
                guiGraphics.pose().popPose();
            }
        }
    }

    private @Nullable BlockPos getLookingAtBlock() {
        if (mc.player == null) return null;

        HitResult hit = mc.player.pick(5.0D, 1.0F, false);

        if (hit.getType() == HitResult.Type.BLOCK) {
            return ((BlockHitResult) hit).getBlockPos();
        }
        return null;
    }
}
