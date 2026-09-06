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

package top.r3944realms.eroticdungeongame.core.compat.maid.gui.widget;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.FilterTaskData;
import top.r3944realms.eroticdungeongame.core.compat.maid.gui.screen.BindPlayerToDeviceConfigScreen;

/**
 * 筛选列表按钮
 * 用于在绑定玩家设备配置界面中显示和管理筛选列表项
 */
public class FilterListButton extends Button {

    private static final ResourceLocation ICON =
            EroticDungeon.rl("textures/gui/container/maid/dungeon_task.png");
    public static final int SWITCH_BUTTON_SIZE = 13;

    private final BindPlayerToDeviceConfigScreen parent;
    private final String itemValue;
    private final FilterTaskData.FilterType filterType;
    private final int listIndex;

    /**
     * 构造函数
     * @param x X坐标
     * @param y Y坐标
     * @param itemValue 列表项的值
     * @param filterType 筛选类型（TAG, TEAM, WHITELIST, BLACKLIST）
     * @param listIndex 在列表中的索引
     * @param parent 父界面
     */
    public FilterListButton(int x, int y,
                            String itemValue, FilterTaskData.FilterType filterType,
                            int listIndex, BindPlayerToDeviceConfigScreen parent) {
        super(Button.builder(Component.empty(), (b) -> {})
                .pos(x, y)
                .size(80, SWITCH_BUTTON_SIZE)
        );
        this.parent = parent;
        this.itemValue = itemValue;
        this.filterType = filterType;
        this.listIndex = listIndex;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        RenderSystem.enableDepthTest();

        // 根据类型设置不同颜色
        int textColor = 0xfcfc00;
        int offsetX = 0;
        String prefix = "";
        Component displayText;
        boolean isHoverDel = false;

        switch (filterType) {
            case WHITELIST:
                prefix = I18n.get("gui.eroticdungeongame.filter.whitelist.prefix");
                offsetX = 27;
                textColor = 0xffffff;
                break;
            case BLACKLIST:
                prefix = I18n.get("gui.eroticdungeongame.filter.blacklist.prefix");
                offsetX = 27;
                textColor = 0xdd00dd;
                break;
            case TEAM, TAG:
            default:
                break;
        }

        // 根据鼠标悬停位置改变背景色
        if (this.isDeleteHover(mouseX, mouseY)) {
            // 悬停在删除区域 - 红色高亮
            graphics.blit(ICON, this.getX(), this.getY(), 0.0F, 163.0F, this.width, this.height, 256, 256);
            isHoverDel = true;
        } else if (this.isHovered() && filterType != FilterTaskData.FilterType.WHITELIST &&  filterType != FilterTaskData.FilterType.BLACKLIST) {
            // 悬停在按钮上 - 高亮
            graphics.blit(ICON, this.getX(), this.getY(), 0.0F, 150.0F, this.width, this.height, 256, 256);
            graphics.renderTooltip(mc.font, Component.literal(this.itemValue), mouseX, mouseY);
        } else if (this.isHovered() && !isSwitchHover(mouseX, mouseY)) {
            // 悬停在按钮上 - 高亮
            graphics.blit(ICON, this.getX(), this.getY(), 0.0F, 150.0F, this.width, this.height, 256, 256);
            graphics.renderTooltip(mc.font, Component.literal(this.itemValue), mouseX, mouseY);
        } else {
            // 默认状态
            graphics.blit(ICON, this.getX(), this.getY(), 0.0F, 137.0F, this.width, this.height, 256, 256);
        }


        // 绘制列表项名称
        if (!prefix.isBlank()) graphics.drawString(mc.font, prefix, this.getX() + 14, this.getY() + 3, textColor);
        renderScrollingString(graphics, mc.font, Component.literal(this.itemValue), this.getX() + 5 + offsetX, this.getY(),   (isHoverDel ? 64 : 74) - offsetX, 13, textColor, 1, 1.0);
        // 绘制类型切换提示（仅对白名单/黑名单有效）
        if (filterType == FilterTaskData.FilterType.WHITELIST ||
                filterType == FilterTaskData.FilterType.BLACKLIST) {
            graphics.blit(ICON, this.getX(), this.getY(), 80.0F, isSwitchHover(mouseX, mouseY) ? 150.0F : 137.0F, SWITCH_BUTTON_SIZE, SWITCH_BUTTON_SIZE, 256, 256);
        }

    }
    protected static void renderScrollingString(GuiGraphics guiGraphics, Font font, @NotNull Component text,
                                                int x, int y, int width, int height, int color) {
        renderScrollingString(guiGraphics, font, text, x, y, width, height, color, 1, 1.0);
    }

    /**
     * 在指定区域内渲染滚动文字（可配置）
     * @param direction 滚动方向: 1 从左到右, -1 从右到左
     * @param speedMultiplier 速度倍数 (1.0 为默认速度)
     */
    protected static void renderScrollingString(GuiGraphics guiGraphics, @NotNull Font font, Component text,
                                                int x, int y, int width, int height, int color, int direction, double speedMultiplier) {
        int textWidth = font.width(text);
        int centerY = y + (height - 9) / 2 + 1;

        // 统一左对齐
        if (textWidth > width) {
            // 需要滚动
            int totalScroll = textWidth - width;
            long currentTime = System.currentTimeMillis();
            long baseTime = 0;
            long period = (long)(Math.max(4000, totalScroll * 25) / Math.max(0.1, speedMultiplier));
            double progress = (double)((currentTime - baseTime) % period) / period;
            double position = progress < 0.5 ? progress * 2 : 2 - progress * 2;
            double easedProgress = smoothstep(Math.abs(position));
            int scrollOffset = (int)(easedProgress * totalScroll);
            if (direction < 0) {
                scrollOffset = totalScroll - scrollOffset;
            }

            guiGraphics.enableScissor(x, y, x + width, y + height);
            guiGraphics.drawString(font, text, x - scrollOffset, centerY, color);
            guiGraphics.disableScissor();
        } else {
            guiGraphics.drawString(font, text, x, centerY, color);

        }
    }

    private static double smoothstep(double t) {
        return t * t * (3 - 2 * t);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        // 修复：取消注释并使用具体的调用逻辑
        if (this.isDeleteHover(mouseX, mouseY)) {
            // 删除操作
            this.parent.removeFilterItem(this.filterType, this.listIndex);
        } else if (this.isSwitchHover(mouseX, mouseY) &&
                (filterType == FilterTaskData.FilterType.WHITELIST ||
                        filterType == FilterTaskData.FilterType.BLACKLIST)) {
            // 白名单/黑名单切换
            this.parent.switchFilterType(this.filterType, this.listIndex);
        }
        // 其他区域点击无操作
    }

    /**
     * 判断鼠标是否在删除区域
     */
    private boolean isDeleteHover(double mouseX, double mouseY) {
        boolean isY = this.getY() <= mouseY && mouseY <= this.getY() + this.getHeight();
        boolean isDeleteX = this.getX() + 70 <= mouseX && mouseX <= this.getX() + 76;
        return isY && isDeleteX;
    }

    /**
     * 判断鼠标是否在类型切换区域
     */
    private boolean isSwitchHover(double mouseX, double mouseY) {
        boolean isY = this.getY() <= mouseY && mouseY <= this.getY() + this.getHeight();
        boolean isSwitchX = this.getX()  <= mouseX && mouseX <= this.getX() + SWITCH_BUTTON_SIZE;
        return isY && isSwitchX;
    }


    /**
     * 判断按钮是否悬停或聚焦
     */
    public boolean isHoveredOrFocused() {
        return this.isHovered() || this.isFocused();
    }

    public String getItemValue() {
        return itemValue;
    }

    public FilterTaskData.FilterType getFilterType() {
        return filterType;
    }

    public int getListIndex() {
        return listIndex;
    }
}