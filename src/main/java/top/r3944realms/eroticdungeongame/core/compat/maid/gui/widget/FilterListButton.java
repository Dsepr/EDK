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
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.FilterTaskData;
import top.r3944realms.eroticdungeongame.core.compat.maid.gui.screen.BindPlayerToDeviceConfigScreen;

/**
 * 筛选列表按钮
 * 用于在绑定玩家设备配置界面中显示和管理筛选列表项
 */
public class FilterListButton extends Button {

    private static final ResourceLocation ICON =
            EroticDungeon.rl("textures/gui/container/bind_player_config.png");

    private final BindPlayerToDeviceConfigScreen parent;
    private final String itemValue;
    private final FilterTaskData.FilterType filterType;
    private final int listIndex;

    /**
     * 构造函数
     * @param displayName 显示名称
     * @param x X坐标
     * @param y Y坐标
     * @param itemValue 列表项的值
     * @param filterType 筛选类型（TAG, TEAM, WHITELIST, BLACKLIST）
     * @param listIndex 在列表中的索引
     * @param parent 父界面
     */
    public FilterListButton(Component displayName, int x, int y,
                            String itemValue, FilterTaskData.FilterType filterType,
                            int listIndex, BindPlayerToDeviceConfigScreen parent) {
        super(Button.builder(displayName, (b) -> {})
                .pos(x, y)
                .size(164, 13)
        );
        this.parent = parent;
        this.itemValue = itemValue;
        this.filterType = filterType;
        this.listIndex = listIndex;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        RenderSystem.enableDepthTest();

        // 根据鼠标悬停位置改变背景色
        if (this.isDeleteHover(mouseX, mouseY)) {
            // 悬停在删除区域 - 红色高亮
            graphics.blit(ICON, this.getX(), this.getY(), 0.0F, 163.0F, this.width, this.height, 256, 256);
        } else if (this.isHoveredOrFocused()) {
            // 悬停在按钮上 - 高亮
            graphics.blit(ICON, this.getX(), this.getY(), 0.0F, 150.0F, this.width, this.height, 256, 256);
        } else {
            // 默认状态
            graphics.blit(ICON, this.getX(), this.getY(), 0.0F, 137.0F, this.width, this.height, 256, 256);
        }

        // 根据类型设置不同颜色
        int textColor = 0x333333;
        String prefix = "";
        Component displayText;

        switch (filterType) {
            case TAG:
                textColor = 0x0066CC; // 蓝色
                prefix = "[Tag] ";
                break;
            case TEAM:
                textColor = 0xCC6600; // 橙色
                prefix = "[Team] ";
                break;
            case WHITELIST:
                textColor = 0x00AA00; // 绿色
                prefix = "[WL] ";
                break;
            case BLACKLIST:
                textColor = 0xCC0000; // 红色
                prefix = "[BL] ";
                break;
            default:
                break;
        }

        // 绘制列表项名称
        String displayName = prefix + this.itemValue;
        graphics.drawString(mc.font, displayName, this.getX() + 5, this.getY() + 3, textColor, false);

        // 绘制删除提示
        if (this.isDeleteHover(mouseX, mouseY)) {
            graphics.drawString(mc.font, "×", this.getX() + 120, this.getY() + 3, 0xFF0000, false);
        } else {
            graphics.drawString(mc.font, "×", this.getX() + 120, this.getY() + 3, 0x999999, false);
        }

        // 绘制类型切换提示（仅对白名单/黑名单有效）
        if (filterType == FilterTaskData.FilterType.WHITELIST ||
                filterType == FilterTaskData.FilterType.BLACKLIST) {
            graphics.drawString(mc.font, "↕", this.getX() + 145, this.getY() + 3, 0x666666, false);
        }
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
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
        boolean isDeleteX = this.getX() + 110 <= mouseX && mouseX <= this.getX() + 130;
        return isY && isDeleteX;
    }

    /**
     * 判断鼠标是否在类型切换区域
     */
    private boolean isSwitchHover(double mouseX, double mouseY) {
        boolean isY = this.getY() <= mouseY && mouseY <= this.getY() + this.getHeight();
        boolean isSwitchX = this.getX() + 140 <= mouseX && mouseX <= this.getX() + 160;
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