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
import net.minecraft.ChatFormatting;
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

    // 每页显示数量
    private static final int ITEMS_PER_PAGE = 3;

    // 各区域高度常量
    private static final int SECTION_HEIGHT = 54;
    private static final int ITEM_HEIGHT = 10;
    private static final int LIST_TOP_OFFSET = 30;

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



    public BindPlayerToDeviceConfigScreen(BindPlayerToDeviceTaskConfigContainer container,
                                          Inventory inv, Component title) {
        super(container, inv, title);
        this.imageWidth = 256;
        this.imageHeight = 232;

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
        int left = this.leftPos + 8;
        int top = this.topPos + 20;
        int inputWidth = 90;
        int btnWidth = 36;
        int inputEnd = left + inputWidth;

        // === 1. 筛选模式切换按钮 ===
        this.modeBtn = Button.builder(Component.empty(), this::toggleFilterMode)
                .pos(left, top)
                .size(65, 18)
                .build();
        this.addRenderableWidget(this.modeBtn);
        updateModeButton();

        // === 2. 游戏模式选择按钮 ===
        int gmStartX = left + 72;
        int gmIndex = 0;
        for (FilterTaskData.GameMode gm : FilterTaskData.GameMode.values()) {
            Button btn = Button.builder(
                            Component.literal(gm.getName()),
                            b -> toggleGameMode(gm)
                    ).pos(gmStartX + gmIndex * 40, top)
                    .size(36, 18)
                    .build();
            this.gameModeButtons.add(btn);
            this.addRenderableWidget(btn);
            gmIndex++;
        }
        updateGameModeButtons();

        // === 3. Tag 区域 ===
        int tagTop = top + 24;
        this.tagInput = new EditBox(this.font, left, tagTop + 10, inputWidth, 14,
                Component.literal("Tag"));
        this.tagInput.setMaxLength(64);
        this.tagInput.setBordered(true);
        this.addWidget(this.tagInput);

        Button addTagBtn = Button.builder(
                        Component.literal("+"),
                        b -> addTag()
                ).pos(inputEnd, tagTop + 10)
                .size(btnWidth, 14)
                .build();
        this.addRenderableWidget(addTagBtn);

        // Tag 翻页按钮
        int tagListTop = tagTop + LIST_TOP_OFFSET;
        this.addRenderableWidget(Button.builder(
                        Component.literal("<"),
                        b -> { this.tagPage = Math.max(0, this.tagPage - 1); this.init(); }
                ).pos(left, tagListTop + ITEMS_PER_PAGE * ITEM_HEIGHT + 2)
                .size(14, 12)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.literal(">"),
                        b -> {
                            int maxPage = Math.max(0, (config.tags.size() - 1) / ITEMS_PER_PAGE);
                            this.tagPage = Math.min(maxPage, this.tagPage + 1);
                            this.init();
                        }
                ).pos(left + 20, tagListTop + ITEMS_PER_PAGE * ITEM_HEIGHT + 2)
                .size(14, 12)
                .build());

        // === 4. Team 区域 ===
        int teamTop = tagTop + SECTION_HEIGHT;
        this.teamInput = new EditBox(this.font, left, teamTop + 10, inputWidth, 14,
                Component.literal("Team"));
        this.teamInput.setMaxLength(64);
        this.teamInput.setBordered(true);
        this.addWidget(this.teamInput);

        Button addTeamBtn = Button.builder(
                        Component.literal("+"),
                        b -> addTeam()
                ).pos(inputEnd, teamTop + 10)
                .size(btnWidth, 14)
                .build();
        this.addRenderableWidget(addTeamBtn);

        int teamListTop = teamTop + LIST_TOP_OFFSET;
        this.addRenderableWidget(Button.builder(
                        Component.literal("<"),
                        b -> { this.teamPage = Math.max(0, this.teamPage - 1); this.init(); }
                ).pos(left, teamListTop + ITEMS_PER_PAGE * ITEM_HEIGHT + 2)
                .size(14, 12)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.literal(">"),
                        b -> {
                            int maxPage = Math.max(0, (config.teams.size() - 1) / ITEMS_PER_PAGE);
                            this.teamPage = Math.min(maxPage, this.teamPage + 1);
                            this.init();
                        }
                ).pos(left + 20, teamListTop + ITEMS_PER_PAGE * ITEM_HEIGHT + 2)
                .size(14, 12)
                .build());

        // === 5. Player 区域 ===
        int playerTop = teamTop + SECTION_HEIGHT;
        this.playerInput = new EditBox(this.font, left, playerTop + 10, inputWidth, 14,
                Component.literal("UUID"));
        this.playerInput.setMaxLength(36);
        this.playerInput.setBordered(true);
        this.addWidget(this.playerInput);

        Button addPlayerBtn = Button.builder(
                        Component.literal("+"),
                        b -> addPlayer()
                ).pos(inputEnd, playerTop + 10)
                .size(btnWidth, 14)
                .build();
        this.addRenderableWidget(addPlayerBtn);

        int playerListTop = playerTop + LIST_TOP_OFFSET;
        this.addRenderableWidget(Button.builder(
                        Component.literal("<"),
                        b -> { this.playerPage = Math.max(0, this.playerPage - 1); this.init(); }
                ).pos(left, playerListTop + ITEMS_PER_PAGE * ITEM_HEIGHT + 2)
                .size(14, 12)
                .build());
        this.addRenderableWidget(Button.builder(
                        Component.literal(">"),
                        b -> {
                            List<String> allPlayers = getAllPlayers();
                            int maxPage = Math.max(0, (allPlayers.size() - 1) / ITEMS_PER_PAGE);
                            this.playerPage = Math.min(maxPage, this.playerPage + 1);
                            this.init();
                        }
                ).pos(left + 20, playerListTop + ITEMS_PER_PAGE * ITEM_HEIGHT + 2)
                .size(14, 12)
                .build());

        // === 6. 重置按钮 ===
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.eroticdungeongame.filter.reset"),
                        b -> resetConfig()
                ).pos(left + 120, this.topPos + this.imageHeight - 24)
                .size(46, 16)
                .build());
    }

    @Override
    protected void renderAddition(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        // 渲染输入框
        this.tagInput.render(graphics, mouseX, mouseY, partialTicks);
        this.teamInput.render(graphics, mouseX, mouseY, partialTicks);
        this.playerInput.render(graphics, mouseX, mouseY, partialTicks);

        int left = this.leftPos + 8;
        int top = this.topPos + 20;

        // 绘制标题 (使用更紧凑的布局)
        int tagTop = top + 24;
        graphics.drawString(this.font,
                Component.translatable("gui.eroticdungeongame.filter.tags").withStyle(ChatFormatting.GOLD),
                left, tagTop, 0xFFFFFF, false);

        int tagListTop = tagTop + LIST_TOP_OFFSET;
        drawFilterList(graphics, config.tags, tagPage, tagListTop, left,
                FilterTaskData.FilterType.TAG);

        int teamTop = tagTop + SECTION_HEIGHT;
        graphics.drawString(this.font,
                Component.translatable("gui.eroticdungeongame.filter.teams").withStyle(ChatFormatting.GOLD),
                left, teamTop, 0xFFFFFF, false);

        int teamListTop = teamTop + LIST_TOP_OFFSET;
        drawFilterList(graphics, config.teams, teamPage, teamListTop, left,
                FilterTaskData.FilterType.TEAM);

        int playerTop = teamTop + SECTION_HEIGHT;
        graphics.drawString(this.font,
                Component.translatable("gui.eroticdungeongame.filter.players").withStyle(ChatFormatting.GOLD),
                left, playerTop, 0xFFFFFF, false);

        int playerListTop = playerTop + LIST_TOP_OFFSET;
        List<String> allPlayers = getAllPlayers();
        drawPlayerList(graphics, allPlayers, playerPage, playerListTop, left);
    }

    private void drawFilterList(GuiGraphics graphics, List<String> items, int page,
                                int listTop, int left, FilterTaskData.FilterType type) {
        int startIdx = page * ITEMS_PER_PAGE;
        int endIdx = Math.min(startIdx + ITEMS_PER_PAGE, items.size());

        for (int i = startIdx; i < endIdx; i++) {
            String item = items.get(i);
            int yOffset = listTop + (i - startIdx) * ITEM_HEIGHT;

            FilterListButton btn = new FilterListButton(
                    Component.literal(item),
                    left, yOffset - 1,
                    item,
                    type,
                    i,
                    this
            );
            this.addRenderableWidget(btn);
        }

        // 分页信息
        int maxPage = Math.max(0, (items.size() - 1) / ITEMS_PER_PAGE);
        String pageText = String.format("%d/%d", page + 1, maxPage + 1);
        graphics.drawString(this.font, pageText, left + 38, listTop + ITEMS_PER_PAGE * ITEM_HEIGHT + 3,
                0xAAAAAA, false);
    }

    private void drawPlayerList(GuiGraphics graphics, List<String> players, int page,
                                int listTop, int left) {
        int startIdx = page * ITEMS_PER_PAGE;
        int endIdx = Math.min(startIdx + ITEMS_PER_PAGE, players.size());

        for (int i = startIdx; i < endIdx; i++) {
            String entry = players.get(i);
            int yOffset = listTop + (i - startIdx) * ITEM_HEIGHT;

            boolean isWhitelist = entry.startsWith("[W]");
            String displayName = entry.substring(4);

            FilterTaskData.FilterType type = isWhitelist ?
                    FilterTaskData.FilterType.WHITELIST :
                    FilterTaskData.FilterType.BLACKLIST;

            int originalIndex = isWhitelist ?
                    config.whitelist.indexOf(displayName) :
                    config.blacklist.indexOf(displayName);

            Component displayComp = Component.literal(
                    (isWhitelist ? "§a[W] " : "§c[B] ") + displayName);

            FilterListButton btn = new FilterListButton(
                    displayComp,
                    left, yOffset - 1,
                    displayName,
                    type,
                    originalIndex,
                    this
            );
            this.addRenderableWidget(btn);
        }

        int maxPage = Math.max(0, (players.size() - 1) / ITEMS_PER_PAGE);
        String pageText = String.format("%d/%d", page + 1, maxPage + 1);
        graphics.drawString(this.font, pageText, left + 38, listTop + ITEMS_PER_PAGE * ITEM_HEIGHT + 3,
                0xAAAAAA, false);
    }

    private List<String> getAllPlayers() {
        List<String> all = new ArrayList<>();
        all.addAll(config.whitelist.stream().map(s -> "[W] " + s).toList());
        all.addAll(config.blacklist.stream().map(s -> "[B] " + s).toList());
        return all;
    }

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
                    List<String> all = getAllPlayers();
                    this.playerPage = Math.min(this.playerPage, Math.max(0, (all.size() - 1) / ITEMS_PER_PAGE));
                }
                break;
            case BLACKLIST:
                if (index >= 0 && index < config.blacklist.size()) {
                    config.blacklist.remove(index);
                    List<String> all = getAllPlayers();
                    this.playerPage = Math.min(this.playerPage, Math.max(0, (all.size() - 1) / ITEMS_PER_PAGE));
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
            List<String> all = getAllPlayers();
            this.playerPage = Math.min(this.playerPage, Math.max(0, (all.size() - 1) / ITEMS_PER_PAGE));
            this.init();
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int x, int y) {
        super.renderBg(graphics, partialTicks, x, y);
        // 绘制背景
//        RenderSystem.setShaderTexture(0, BG);
//        graphics.blit(BG, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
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
                String prefix = active ? "§a✔ " : "§7";
                btn.setMessage(Component.literal(prefix + gm.getName()));
                btn.active = !active;
            }
        }
    }

    private void addTag() {
        String value = this.tagInput.getValue().trim();
        if (!StringUtils.isBlank(value)) {
            if (!config.tags.contains(value)) {
                config.tags.add(value);
                this.tagInput.setValue("");
                this.tagPage = Math.max(0, (config.tags.size() - 1) / ITEMS_PER_PAGE);
                this.init();
            }
        }
    }

    private void addTeam() {
        String value = this.teamInput.getValue().trim();
        if (!StringUtils.isBlank(value)) {
            if (!config.teams.contains(value)) {
                config.teams.add(value);
                this.teamInput.setValue("");
                this.teamPage = Math.max(0, (config.teams.size() - 1) / ITEMS_PER_PAGE);
                this.init();
            }
        }
    }

    private void addPlayer() {
        String value = this.playerInput.getValue().trim();
        if (!StringUtils.isBlank(value)) {
            // UUID 格式验证
            boolean isValid = value.length() >= 32 ||
                    value.matches("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$") ||
                    value.matches("^[0-9a-fA-F]{32}$");

            if (isValid && !config.whitelist.contains(value) && !config.blacklist.contains(value)) {
                config.whitelist.add(value);
                this.playerInput.setValue("");
                List<String> all = getAllPlayers();
                this.playerPage = Math.max(0, (all.size() - 1) / ITEMS_PER_PAGE);
                this.init();
            }
        }
    }

    private void resetConfig() {
        this.config = new TaskFilterConfig();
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