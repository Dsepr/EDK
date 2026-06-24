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

package top.r3944realms.eroticdungeongame.core.compat.maid.gui.screen;

import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.task.MaidTaskConfigGui;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.core.compat.maid.LittleMaid;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.FilterTaskData;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.TaskFilterConfig;
import top.r3944realms.eroticdungeongame.core.compat.maid.gui.container.BindPlayerToDeviceTaskConfigContainer;
import top.r3944realms.eroticdungeongame.core.compat.maid.gui.widget.FilterListButton;
import top.r3944realms.eroticdungeongame.core.compat.maid.network.SetFilterDataMessage;
import top.r3944realms.eroticdungeongame.core.network.EDGNetworkHandler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@OnlyIn(Dist.CLIENT)
public class BindPlayerToDeviceConfigScreen extends MaidTaskConfigGui<BindPlayerToDeviceTaskConfigContainer> {

    private static final ResourceLocation BG =
            EroticDungeon.rl("textures/gui/container/bind_player_config.png");

    // 筛选模式相关
    private Button modeBtn;
    private final Map<FilterTaskData.GameMode, Boolean> gameModeStates = new LinkedHashMap<>();
    private final List<Button> gameModeButtons = new ArrayList<>();

    // 输入框
    private EditBox tagInput;
    private EditBox teamInput;
    private EditBox playerInput;

    // 当前配置数据（可修改）
    private TaskFilterConfig config;

    // 分页相关
    private int tagPage = 0;
    private int teamPage = 0;
    private int playerPage = 0;

    // 每页显示数量
    private static final int ITEMS_PER_PAGE = 5;

    public BindPlayerToDeviceConfigScreen(BindPlayerToDeviceTaskConfigContainer container,
                                          Inventory inv, Component title) {
        super(container, inv, title);
        this.imageWidth = 256;
        this.imageHeight = 222;

        // 初始化游戏模式状态
        for (FilterTaskData.GameMode gm : FilterTaskData.GameMode.values()) {
            gameModeStates.put(gm, false);
        }

        // 从女仆数据中读取配置
        var maid = container.getMaid();
        if (maid != null) {
            FilterTaskData saved = maid.getData(LittleMaid.FILTER_DATA_KEY);
            if (saved != null) {
                this.config = saved.toMutable();
                // 同步游戏模式状态
                for (FilterTaskData.GameMode gm : config.gameModes) {
                    gameModeStates.put(gm, true);
                }
            } else {
                this.config = new TaskFilterConfig();
            }
        } else {
            this.config = new TaskFilterConfig();
        }
    }

    @Override
    protected void initAdditionWidgets() {
        int startLeft = this.leftPos + 8;
        int startTop = this.topPos + 20;

        // === 筛选模式切换按钮 ===
        this.modeBtn = Button.builder(Component.empty(), this::toggleFilterMode)
                .pos(startLeft, startTop)
                .size(80, 20)
                .build();
        this.addRenderableWidget(this.modeBtn);
        updateModeButton();

        // === 游戏模式选择按钮 ===
        int gmStartX = startLeft + 90;
        int gmIndex = 0;
        for (FilterTaskData.GameMode gm : FilterTaskData.GameMode.values()) {
            Button btn = Button.builder(
                            Component.literal(gm.getName()),
                            b -> toggleGameMode(gm)
                    ).pos(gmStartX + gmIndex * 50, startTop)
                    .size(46, 20)
                    .build();
            this.gameModeButtons.add(btn);
            this.addRenderableWidget(btn);
            gmIndex++;
        }
        updateGameModeButtons();

        // === Tag 输入和添加 ===
        int tagLabelY = startTop + 30;
        this.tagInput = new EditBox(this.font, startLeft, tagLabelY + 14, 100, 16,
                Component.literal("Tag输入"));
        this.tagInput.setMaxLength(64);
        this.addWidget(this.tagInput);

        Button addTagBtn = Button.builder(
                        Component.translatable("gui.eroticdungeongame.filter.add_tag"),
                        b -> addTag()
                ).pos(startLeft + 104, tagLabelY + 14)
                .size(40, 16)
                .build();
        this.addRenderableWidget(addTagBtn);

        // Tag 列表显示区域（带翻页）
        int tagListY = tagLabelY + 36;
        this.addRenderableWidget(Button.builder(
                        Component.literal("<"),
                        b -> { this.tagPage = Math.max(0, this.tagPage - 1); this.init(); }
                ).pos(startLeft, tagListY + ITEMS_PER_PAGE * 10 + 4)
                .size(16, 14)
                .build());

        this.addRenderableWidget(Button.builder(
                        Component.literal(">"),
                        b -> {
                            int maxPage = Math.max(0, (config.tags.size() - 1) / ITEMS_PER_PAGE);
                            this.tagPage = Math.min(maxPage, this.tagPage + 1);
                            this.init();
                        }
                ).pos(startLeft + 24, tagListY + ITEMS_PER_PAGE * 10 + 4)
                .size(16, 14)
                .build());

        // 渲染 Tag 列表（在 renderAddition 中处理）

        // === Team 输入和添加 ===
        int teamLabelY = startTop + 30 + 70;
        this.teamInput = new EditBox(this.font, startLeft, teamLabelY + 14, 100, 16,
                Component.literal("Team输入"));
        this.teamInput.setMaxLength(64);
        this.addWidget(this.teamInput);

        Button addTeamBtn = Button.builder(
                        Component.translatable("gui.eroticdungeongame.filter.add_team"),
                        b -> addTeam()
                ).pos(startLeft + 104, teamLabelY + 14)
                .size(40, 16)
                .build();
        this.addRenderableWidget(addTeamBtn);

        // Team 列表显示区域
        int teamListY = teamLabelY + 36;
        this.addRenderableWidget(Button.builder(
                        Component.literal("<"),
                        b -> { this.teamPage = Math.max(0, this.teamPage - 1); this.init(); }
                ).pos(startLeft, teamListY + ITEMS_PER_PAGE * 10 + 4)
                .size(16, 14)
                .build());

        this.addRenderableWidget(Button.builder(
                        Component.literal(">"),
                        b -> {
                            int maxPage = Math.max(0, (config.teams.size() - 1) / ITEMS_PER_PAGE);
                            this.teamPage = Math.min(maxPage, this.teamPage + 1);
                            this.init();
                        }
                ).pos(startLeft + 24, teamListY + ITEMS_PER_PAGE * 10 + 4)
                .size(16, 14)
                .build());

        // === Player UUID 输入和添加 ===
        int playerLabelY = startTop + 30 + 140;
        this.playerInput = new EditBox(this.font, startLeft, playerLabelY + 14, 100, 16,
                Component.literal("UUID输入"));
        this.playerInput.setMaxLength(36);
        this.addWidget(this.playerInput);

        Button addPlayerBtn = Button.builder(
                        Component.translatable("gui.eroticdungeongame.filter.add_player"),
                        b -> addPlayer()
                ).pos(startLeft + 104, playerLabelY + 14)
                .size(40, 16)
                .build();
        this.addRenderableWidget(addPlayerBtn);

        // Player 列表显示区域
        int playerListY = playerLabelY + 36;
        this.addRenderableWidget(Button.builder(
                        Component.literal("<"),
                        b -> { this.playerPage = Math.max(0, this.playerPage - 1); this.init(); }
                ).pos(startLeft, playerListY + ITEMS_PER_PAGE * 10 + 4)
                .size(16, 14)
                .build());

        this.addRenderableWidget(Button.builder(
                        Component.literal(">"),
                        b -> {
                            int maxPage = Math.max(0, (config.whitelist.size() + config.blacklist.size() - 1) / ITEMS_PER_PAGE);
                            this.playerPage = Math.min(maxPage, this.playerPage + 1);
                            this.init();
                        }
                ).pos(startLeft + 24, playerListY + ITEMS_PER_PAGE * 10 + 4)
                .size(16, 14)
                .build());

        // === 重置按钮 ===
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.eroticdungeongame.filter.reset"),
                        b -> resetConfig()
                ).pos(startLeft + 150, startTop + 180)
                .size(60, 20)
                .build());
    }

    @Override
    protected void renderAddition(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        // 渲染输入框
        this.tagInput.render(graphics, mouseX, mouseY, partialTicks);
        this.teamInput.render(graphics, mouseX, mouseY, partialTicks);
        this.playerInput.render(graphics, mouseX, mouseY, partialTicks);

        int startLeft = this.leftPos + 8;
        int startTop = this.topPos + 20;

        // === 渲染标签说明 ===
        graphics.drawString(this.font,
                Component.translatable("gui.eroticdungeongame.filter.tags"),
                startLeft, startTop + 32, 0x404040, false);
        graphics.drawString(this.font,
                Component.translatable("gui.eroticdungeongame.filter.teams"),
                startLeft, startTop + 102, 0x404040, false);
        graphics.drawString(this.font,
                Component.translatable("gui.eroticdungeongame.filter.players"),
                startLeft, startTop + 172, 0x404040, false);

        // === 渲染 Tag 列表使用 FilterListButton ===
        int tagListY = startTop + 48;
        int startIdx = tagPage * ITEMS_PER_PAGE;
        int endIdx = Math.min(startIdx + ITEMS_PER_PAGE, config.tags.size());

        for (int i = startIdx; i < endIdx; i++) {
            String tag = config.tags.get(i);
            int yOffset = tagListY + (i - startIdx) * 10;

            FilterListButton btn = new FilterListButton(
                    Component.literal(tag),
                    startLeft, yOffset - 2,
                    tag,
                    FilterTaskData.FilterType.TAG,
                    i,
                    this
            );
            this.addRenderableWidget(btn);
        }

        // Tag 分页信息
        int maxTagPage = Math.max(0, (config.tags.size() - 1) / ITEMS_PER_PAGE);
        MutableComponent tagPageText = Component.literal(
                String.format("%d/%d", this.tagPage + 1, maxTagPage + 1));
        graphics.drawString(this.font, tagPageText, startLeft + 42, tagListY + ITEMS_PER_PAGE * 10 + 4, 0x666666, false);

        // === 渲染 Team 列表使用 FilterListButton ===
        int teamListY = startTop + 118;
        startIdx = teamPage * ITEMS_PER_PAGE;
        endIdx = Math.min(startIdx + ITEMS_PER_PAGE, config.teams.size());

        for (int i = startIdx; i < endIdx; i++) {
            String team = config.teams.get(i);
            int yOffset = teamListY + (i - startIdx) * 10;

            FilterListButton btn = new FilterListButton(
                    Component.literal(team),
                    startLeft, yOffset - 2,
                    team,
                    FilterTaskData.FilterType.TEAM,
                    i,
                    this
            );
            this.addRenderableWidget(btn);
        }

        int maxTeamPage = Math.max(0, (config.teams.size() - 1) / ITEMS_PER_PAGE);
        MutableComponent teamPageText = Component.literal(
                String.format("%d/%d", this.teamPage + 1, maxTeamPage + 1));
        graphics.drawString(this.font, teamPageText, startLeft + 42, teamListY + ITEMS_PER_PAGE * 10 + 4, 0x666666, false);

        // === 渲染 Player 列表（白名单+黑名单合并显示）使用 FilterListButton ===
        int playerListY = startTop + 188;
        // 合并所有玩家列表
        List<String> allPlayers = new ArrayList<>();
        allPlayers.addAll(config.whitelist.stream().map(s -> "[W] " + s).collect(Collectors.toList()));
        allPlayers.addAll(config.blacklist.stream().map(s -> "[B] " + s).collect(Collectors.toList()));

        startIdx = playerPage * ITEMS_PER_PAGE;
        endIdx = Math.min(startIdx + ITEMS_PER_PAGE, allPlayers.size());

        for (int i = startIdx; i < endIdx; i++) {
            String playerEntry = allPlayers.get(i);
            int yOffset = playerListY + (i - startIdx) * 10;

            boolean isWhitelist = playerEntry.startsWith("[W]");
            String displayName = playerEntry.substring(4); // 去掉 "[W] " 或 "[B] "

            FilterTaskData.FilterType type = isWhitelist ?
                    FilterTaskData.FilterType.WHITELIST :
                    FilterTaskData.FilterType.BLACKLIST;

            // 计算在原始列表中的索引
            int originalIndex = isWhitelist ?
                    config.whitelist.stream().collect(Collectors.toList()).indexOf(displayName) :
                    config.blacklist.stream().collect(Collectors.toList()).indexOf(displayName);

            FilterListButton btn = new FilterListButton(
                    Component.literal(displayName),
                    startLeft, yOffset - 2,
                    displayName,
                    type,
                    originalIndex,
                    this
            );
            this.addRenderableWidget(btn);
        }

        int maxPlayerPage = Math.max(0, (allPlayers.size() - 1) / ITEMS_PER_PAGE);
        MutableComponent playerPageText = Component.literal(
                String.format("%d/%d", this.playerPage + 1, maxPlayerPage + 1));
        graphics.drawString(this.font, playerPageText, startLeft + 42, playerListY + ITEMS_PER_PAGE * 10 + 4, 0x666666, false);
    }

// 添加 removeFilterItem 和 switchFilterType 方法
    /**
     * 移除筛选列表项
     */
    public void removeFilterItem(FilterTaskData.@NotNull FilterType filterType, int index) {
        switch (filterType) {
            case TAG:
                if (index >= 0 && index < config.tags.size()) {
                    config.tags.remove(index);
                    this.tagPage = Math.min(this.tagPage, Math.max(0, (config.tags.size() - 1) / ITEMS_PER_PAGE));
                }
                break;
            case TEAM:
                if (index >= 0 && index < config.teams.size()) {
                    config.teams.remove(index);
                    this.teamPage = Math.min(this.teamPage, Math.max(0, (config.teams.size() - 1) / ITEMS_PER_PAGE));
                }
                break;
            case WHITELIST:
                if (index >= 0 && index < config.whitelist.size()) {
                    config.whitelist.remove(index);
                    List<String> allPlayers = new ArrayList<>();
                    allPlayers.addAll(config.whitelist);
                    allPlayers.addAll(config.blacklist);
                    this.playerPage = Math.min(this.playerPage, Math.max(0, (allPlayers.size() - 1) / ITEMS_PER_PAGE));
                }
                break;
            case BLACKLIST:
                if (index >= 0 && index < config.blacklist.size()) {
                    config.blacklist.remove(index);
                    List<String> allPlayers = new ArrayList<>();
                    allPlayers.addAll(config.whitelist);
                    allPlayers.addAll(config.blacklist);
                    this.playerPage = Math.min(this.playerPage, Math.max(0, (allPlayers.size() - 1) / ITEMS_PER_PAGE));
                }
                break;
        }
        this.init();
    }

    /**
     * 切换白名单/黑名单类型
     */
    public void switchFilterType(FilterTaskData.FilterType filterType, int index) {
        String playerUuid = null;

        if (filterType == FilterTaskData.FilterType.WHITELIST && index < config.whitelist.size()) {
            playerUuid = config.whitelist.remove(index);
            if (playerUuid != null) {
                config.blacklist.add(playerUuid);
            }
        } else if (filterType == FilterTaskData.FilterType.BLACKLIST && index < config.blacklist.size()) {
            playerUuid = config.blacklist.remove(index);
            if (playerUuid != null) {
                config.whitelist.add(playerUuid);
            }
        }

        if (playerUuid != null) {
            List<String> allPlayers = new ArrayList<>();
            allPlayers.addAll(config.whitelist);
            allPlayers.addAll(config.blacklist);
            this.playerPage = Math.min(this.playerPage, Math.max(0, (allPlayers.size() - 1) / ITEMS_PER_PAGE));
            this.init();
        }
    }
    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int x, int y) {
        super.renderBg(graphics, partialTicks, x, y);
        RenderSystem.setShaderTexture(0, BG);
        graphics.blit(BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTicks);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.tagInput.tick();
        this.teamInput.tick();
        this.playerInput.tick();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256 && this.getMinecraft().player != null) {
            this.getMinecraft().player.closeContainer();
            return true;
        }
        return this.tagInput.keyPressed(keyCode, scanCode, modifiers) ||
                this.tagInput.canConsumeInput() ||
                this.teamInput.keyPressed(keyCode, scanCode, modifiers) ||
                this.teamInput.canConsumeInput() ||
                this.playerInput.keyPressed(keyCode, scanCode, modifiers) ||
                this.playerInput.canConsumeInput() ||
                super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        // 发送配置到服务端
        var maid = this.menu.getMaid();
        if (maid != null) {
            FilterTaskData data = FilterTaskData.from(this.config);
            EDGNetworkHandler.sendToServer(new SetFilterDataMessage(maid.getId(), data));
        }
        super.onClose();
    }

    // === 辅助方法 ===

    private void toggleFilterMode(Button button) {
        this.config.filterMode = this.config.filterMode == FilterTaskData.FilterMode.WHITELIST
                ? FilterTaskData.FilterMode.BLACKLIST
                : FilterTaskData.FilterMode.WHITELIST;
        updateModeButton();
    }

    private void updateModeButton() {
        if (this.modeBtn != null) {
            this.modeBtn.setMessage(Component.literal(
                    "模式: " + this.config.filterMode.getName()));
        }
    }

    private void toggleGameMode(FilterTaskData.GameMode gm) {
        boolean current = this.gameModeStates.getOrDefault(gm, false);
        this.gameModeStates.put(gm, !current);

        if (!current) {
            this.config.gameModes.add(gm);
        } else {
            this.config.gameModes.remove(gm);
        }
        updateGameModeButtons();
    }

    private void updateGameModeButtons() {
        FilterTaskData.GameMode[] values = FilterTaskData.GameMode.values();
        for (int i = 0; i < values.length && i < gameModeButtons.size(); i++) {
            FilterTaskData.GameMode gm = values[i];
            boolean active = this.gameModeStates.getOrDefault(gm, false);
            Button btn = this.gameModeButtons.get(i);
            if (btn != null) {
                btn.setMessage(Component.literal(
                        (active ? "✓ " : "") + gm.getName()));
                btn.active = !active;
            }
        }
    }

    private void addTag() {
        String value = this.tagInput.getValue().trim();
        if (!StringUtils.isBlank(value)) {
            this.config.tags.add(value);
            this.tagInput.setValue("");
            this.tagPage = Math.max(0, (this.config.tags.size() - 1) / ITEMS_PER_PAGE);
            this.init();
        }
    }

    private void addTeam() {
        String value = this.teamInput.getValue().trim();
        if (!StringUtils.isBlank(value)) {
            this.config.teams.add(value);
            this.teamInput.setValue("");
            this.teamPage = Math.max(0, (this.config.teams.size() - 1) / ITEMS_PER_PAGE);
            this.init();
        }
    }

    private void addPlayer() {
        String value = this.playerInput.getValue().trim();
        if (!StringUtils.isBlank(value)) {
            // 简单的UUID格式验证（可以增强）
            if (value.length() >= 32 || value.matches("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")) {
                this.config.whitelist.add(value);
                this.playerInput.setValue("");
                List<String> allPlayers = new ArrayList<>();
                allPlayers.addAll(config.whitelist);
                allPlayers.addAll(config.blacklist);
                this.playerPage = Math.max(0, (allPlayers.size() - 1) / ITEMS_PER_PAGE);
                this.init();
            }
        }
    }

    private void resetConfig() {
        this.config = new TaskFilterConfig();
        // 重置游戏模式状态
        for (FilterTaskData.GameMode gm : FilterTaskData.GameMode.values()) {
            this.gameModeStates.put(gm, false);
        }
        this.tagPage = 0;
        this.teamPage = 0;
        this.playerPage = 0;
        updateModeButton();
        updateGameModeButtons();
        this.init();
    }

    @Override
    public void resize(@NotNull Minecraft minecraft, int width, int height) {
        String tagValue = this.tagInput.getValue();
        String teamValue = this.teamInput.getValue();
        String playerValue = this.playerInput.getValue();
        super.resize(minecraft, width, height);
        this.tagInput.setValue(tagValue);
        this.teamInput.setValue(teamValue);
        this.playerInput.setValue(playerValue);
    }
}