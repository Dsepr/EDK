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
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.item.FilterItem;
import top.r3944realms.eroticdungeongame.core.compat.maid.LittleMaid;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.FilterTaskData;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.TaskFilterConfig;
import top.r3944realms.eroticdungeongame.core.compat.maid.gui.container.BindPlayerToDeviceTaskConfigContainer;
import top.r3944realms.eroticdungeongame.core.compat.maid.gui.container.ItemHandlerContainer;
import top.r3944realms.eroticdungeongame.core.compat.maid.gui.widget.FilterListButton;
import top.r3944realms.eroticdungeongame.core.compat.maid.network.SetFilterDataMessage;
import top.r3944realms.eroticdungeongame.core.compat.maid.network.UpdateFilterItem;
import top.r3944realms.eroticdungeongame.core.network.EDGNetworkHandler;
import top.r3944realms.eroticdungeongame.core.register.EDGItems;

import java.util.*;

@OnlyIn(Dist.CLIENT)
public class BindPlayerToDeviceConfigScreen extends MaidTaskConfigGui<BindPlayerToDeviceTaskConfigContainer> {

    public static final Button.OnPress NOTHING = b -> {};
    private static final ResourceLocation BG =
            EroticDungeon.rl("textures/gui/container/maid/dungeon_task.png");

    // ==================== 5种编辑模式 ====================
    public enum EditMode {
        IDLE(0, "idle"),
        PLAYER_LIST(1, "player_list"),
        TEAM_LIST(2, "team_list"),
        TAG_LIST(3, "tag_list"),
        WORK_POS(4, "work_pos"),
        GAME_MODE(5, "game_mode"),
        IMPORT_EXPORT(6, "import_export");

        private final int id;
        private final String translationKey;

        EditMode(int id, String translationKey) {
            this.id = id;
            this.translationKey = translationKey;
        }

        public int getId() { return id; }
        public String getTranslationKey() { return "gui.eroticdungeongame.filter.mode." + translationKey; }

        public static EditMode fromId(int id) {
            for (EditMode mode : values()) {
                if (mode.id == id) return mode;
            }
            return IDLE;
        }
    }

    // ==================== 字段 ====================
    private TaskFilterConfig config;
    private final TaskFilterConfig originalConfig;
    private EditMode currentMode = EditMode.IDLE;

    private int playerPage, tagPage, teamPage;
    private boolean handleFilterItem;

    // 输入框
    private EditBox xPosEditBox, yPosEditBox, zPosEditBox, nameEditBox;

    // 操作按钮
    private Button addPlayerListButton, addTeamButton, addTagButton, switchWorkModeButton;
    private Button editWorkPosButton, setCurrentPosIntoWorkPosButton;
    private Button resetButton, clearButton;
    private Button survivalModeButton, creativeModeButton, adventureModeButton, spectatorModeButton;
    private Button importFromFilterButton, exportIntoFilterButton;

    // 模式切换按钮
    private Button idleModeBtn, playerListModeBtn, teamListModeBtn, tagListModeBtn;
    private Button workPosModeBtn, gameModeBtn, importExportModeBtn;

    private Checkbox ignoreOwnerCheckBox;
    private ImageButton infoButton, pageUpButton, pageDownButton;

    private int START_TOP, START_LEFT;

    private String errorTip;
    private int tick;
    private final List<FilterListButton> listButtons = new ArrayList<>();

    public BindPlayerToDeviceConfigScreen(BindPlayerToDeviceTaskConfigContainer container,
                                          Inventory inv, Component title) {
        super(container, inv, title);

        var maid = container.getMaid();
        if (maid != null) {
            FilterTaskData saved = maid.getData(LittleMaid.FILTER_DATA_KEY);
            if (saved != null) {
                this.config = saved.toMutable();
            } else {
                this.config = new TaskFilterConfig();
            }
        } else {
            this.config = new TaskFilterConfig();
        }
        this.originalConfig = TaskFilterConfig.from(this.config.toImmutable());
    }

    // ==================== 初始化 ====================

    @Override
    protected void initAdditionWidgets() {
        this.START_LEFT = this.leftPos + 80;
        this.START_TOP = this.topPos + 28;

        initModeButtons();
        initPaginationButtons();
        initEditBoxes();
        initActionButtons();
        initGameModeButtons();

        // ✅ 复选框 - 使用翻译键
        this.ignoreOwnerCheckBox = new Checkbox(
                START_LEFT + 80, START_TOP + 110,
                20, 20,
                Component.translatable("gui.eroticdungeongame.filter.ignoreowner"),
                this.config.ignoreOwner
        );
        this.addRenderableWidget(ignoreOwnerCheckBox);

        refreshList();
        updateVisibility();
    }

    // ==================== 模式切换按钮 ====================

    private void initModeButtons() {
        int btnX = START_LEFT + 8;
        int btnY = START_TOP + 7;
        int btnWidth = 65;
        int btnHeight = 16;
        int spacing = 2;

        // ✅ 使用翻译键
        idleModeBtn = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.mode.idle"),
                b -> switchMode(EditMode.IDLE)
        ).pos(btnX, btnY).size(btnWidth, btnHeight).build();

        playerListModeBtn = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.mode.player_list"),
                b -> switchMode(EditMode.PLAYER_LIST)
        ).pos(btnX, btnY + (btnHeight + spacing)).size(btnWidth, btnHeight).build();

        teamListModeBtn = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.mode.team_list"),
                b -> switchMode(EditMode.TEAM_LIST)
        ).pos(btnX, btnY + 2 * (btnHeight + spacing)).size(btnWidth, btnHeight).build();

        tagListModeBtn = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.mode.tag_list"),
                b -> switchMode(EditMode.TAG_LIST)
        ).pos(btnX, btnY + 3 * (btnHeight + spacing)).size(btnWidth, btnHeight).build();

        workPosModeBtn = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.mode.work_pos"),
                b -> switchMode(EditMode.WORK_POS)
        ).pos(btnX, btnY + 4 * (btnHeight + spacing)).size(btnWidth, btnHeight).build();

        gameModeBtn = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.mode.game_mode"),
                b -> switchMode(EditMode.GAME_MODE)
        ).pos(btnX, btnY + 5 * (btnHeight + spacing)).size(btnWidth, btnHeight).build();

        importExportModeBtn = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.mode.import_export"),
                b -> switchMode(EditMode.IMPORT_EXPORT)
        ).pos(btnX, btnY + 6 * (btnHeight + spacing)).size(btnWidth, btnHeight).build();

        this.addRenderableWidget(idleModeBtn);
        this.addRenderableWidget(playerListModeBtn);
        this.addRenderableWidget(teamListModeBtn);
        this.addRenderableWidget(tagListModeBtn);
        this.addRenderableWidget(workPosModeBtn);
        this.addRenderableWidget(gameModeBtn);
        this.addRenderableWidget(importExportModeBtn);

        updateModeButtonHighlights();
    }

    private void switchMode(EditMode mode) {
        if (this.currentMode == mode) {
            this.currentMode = EditMode.IDLE;
        } else {
            this.currentMode = mode;
        }
        updateVisibility();
        refreshList();
        updateModeButtonHighlights();
    }

    private void updateModeButtonHighlights() {
        // ✅ 重置所有按钮 - 使用翻译键
        idleModeBtn.setMessage(Component.translatable("gui.eroticdungeongame.filter.mode.idle"));
        playerListModeBtn.setMessage(Component.translatable("gui.eroticdungeongame.filter.mode.player_list"));
        teamListModeBtn.setMessage(Component.translatable("gui.eroticdungeongame.filter.mode.team_list"));
        tagListModeBtn.setMessage(Component.translatable("gui.eroticdungeongame.filter.mode.tag_list"));
        workPosModeBtn.setMessage(Component.translatable("gui.eroticdungeongame.filter.mode.work_pos"));
        gameModeBtn.setMessage(Component.translatable("gui.eroticdungeongame.filter.mode.game_mode"));
        importExportModeBtn.setMessage(Component.translatable("gui.eroticdungeongame.filter.mode.import_export"));

        // 高亮当前模式
        String prefix = "§a▶ ";
        switch (currentMode) {
            case IDLE -> idleModeBtn.setMessage(
                    Component.literal(prefix).append(Component.translatable("gui.eroticdungeongame.filter.mode.idle")));
            case PLAYER_LIST -> playerListModeBtn.setMessage(
                    Component.literal(prefix).append(Component.translatable("gui.eroticdungeongame.filter.mode.player_list")));
            case TEAM_LIST -> teamListModeBtn.setMessage(
                    Component.literal(prefix).append(Component.translatable("gui.eroticdungeongame.filter.mode.team_list")));
            case TAG_LIST -> tagListModeBtn.setMessage(
                    Component.literal(prefix).append(Component.translatable("gui.eroticdungeongame.filter.mode.tag_list")));
            case WORK_POS -> workPosModeBtn.setMessage(
                    Component.literal(prefix).append(Component.translatable("gui.eroticdungeongame.filter.mode.work_pos")));
            case GAME_MODE -> gameModeBtn.setMessage(
                    Component.literal(prefix).append(Component.translatable("gui.eroticdungeongame.filter.mode.game_mode")));
            case IMPORT_EXPORT -> importExportModeBtn.setMessage(
                    Component.literal(prefix).append(Component.translatable("gui.eroticdungeongame.filter.mode.import_export")));
        }
    }

    // ==================== 分页按钮 ====================

    private void initPaginationButtons() {
        pageDownButton = new ImageButton(START_LEFT + 85, START_TOP + 43, 5, 9, 0, 176, 9, BG, (b) -> {
            if (currentMode == EditMode.PLAYER_LIST) {
                --this.playerPage;
                this.playerPage = Mth.clamp(this.playerPage, 0, Math.max(0, (this.config.getPlayerCount() - 1) / 4));
            } else if (currentMode == EditMode.TEAM_LIST) {
                --this.teamPage;
                this.teamPage = Mth.clamp(this.teamPage, 0, Math.max(0, (this.config.teams.size() - 1) / 4));
            } else if (currentMode == EditMode.TAG_LIST) {
                --this.tagPage;
                this.tagPage = Mth.clamp(this.tagPage, 0, Math.max(0, (this.config.tags.size() - 1) / 4));
            }
            this.refreshList();
        });
        this.addRenderableWidget(pageDownButton);

        pageUpButton = new ImageButton(START_LEFT + 134, START_TOP + 43, 5, 9, 5, 176, 9, BG, (b) -> {
            if (currentMode == EditMode.PLAYER_LIST) {
                ++this.playerPage;
                this.playerPage = Mth.clamp(this.playerPage, 0, Math.max(0, (this.config.getPlayerCount() - 1) / 4));
            } else if (currentMode == EditMode.TEAM_LIST) {
                ++this.teamPage;
                this.teamPage = Mth.clamp(this.teamPage, 0, Math.max(0, (this.config.teams.size() - 1) / 4));
            } else if (currentMode == EditMode.TAG_LIST) {
                ++this.tagPage;
                this.tagPage = Mth.clamp(this.tagPage, 0, Math.max(0, (this.config.tags.size() - 1) / 4));
            }
            this.refreshList();
        });
        this.addRenderableWidget(pageUpButton);

        this.infoButton = new ImageButton(START_LEFT + 80, START_TOP + 4, 9, 9, 93, 137, 10, BG, NOTHING);
        this.addRenderableWidget(infoButton);
    }

    // ==================== 输入框 ====================

    private void initEditBoxes() {
        nameEditBox = new EditBox(this.font, START_LEFT + 81, START_TOP + 23, 90, 15, Component.empty());
        nameEditBox.setMaxLength(64);
        this.addRenderableWidget(nameEditBox);

        xPosEditBox = new EditBox(this.font, START_LEFT + 103, START_TOP + 25, 35, 15, Component.empty());
        yPosEditBox = new EditBox(this.font, START_LEFT + 103, START_TOP + 50, 35, 15, Component.empty());
        zPosEditBox = new EditBox(this.font, START_LEFT + 103, START_TOP + 75, 35, 15, Component.empty());

        xPosEditBox.setFilter(s -> s.matches("-?\\d*"));
        yPosEditBox.setFilter(s -> s.matches("-?\\d*"));
        zPosEditBox.setFilter(s -> s.matches("-?\\d*"));

        if (this.config.workPos != null) {
            xPosEditBox.setValue(String.valueOf(this.config.workPos.getX()));
            yPosEditBox.setValue(String.valueOf(this.config.workPos.getY()));
            zPosEditBox.setValue(String.valueOf(this.config.workPos.getZ()));
        }

        this.addRenderableWidget(xPosEditBox);
        this.addRenderableWidget(yPosEditBox);
        this.addRenderableWidget(zPosEditBox);
    }

    // ==================== 操作按钮 ====================

    private void initActionButtons() {
        // 使用翻译键
        this.switchWorkModeButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.switch_mode"),
                button -> switchWorkMode()
        ).pos(START_LEFT + 81, START_TOP + 30).size(90, 20).build();
        updateWorkModeButton(config.filterMode);

        this.addPlayerListButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.add"),
                button -> {
                    String value = nameEditBox.getValue();
                    if (value.isEmpty()) return;

                    boolean findOnlinePlayer = false;
                    if (minecraft != null && minecraft.level != null) {
                        for (AbstractClientPlayer player : minecraft.level.players()) {
                            String name = player.getName().getString();
                            if (value.equalsIgnoreCase(name)) {
                                this.config.addPlayer(player.getUUID(), name, true);
                                findOnlinePlayer = true;
                                break;
                            }
                        }
                        if (!findOnlinePlayer) {
                            this.config.addNameOnly(value, true);
                        }
                        nameEditBox.setValue("");
                        refreshList();
                    }
                }
        ).pos(START_LEFT + 142, START_TOP + 40).size(30, 15).build();

        this.addTeamButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.add"),
                button -> {
                    String value = nameEditBox.getValue();
                    if (!value.isEmpty()) {
                        this.config.teams.add(value);
                        nameEditBox.setValue("");
                        refreshList();
                    }
                }
        ).pos(START_LEFT + 142, START_TOP + 40).size(30, 15).build();

        this.addTagButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.add"),
                button -> {
                    String value = nameEditBox.getValue();
                    if (!value.isEmpty()) {
                        this.config.tags.add(value);
                        nameEditBox.setValue("");
                        refreshList();
                    }
                }
        ).pos(START_LEFT + 142, START_TOP + 40).size(30, 15).build();

        this.resetButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.reset"),
                button -> reloadConfigUI()
        ).pos(START_LEFT + 81, START_TOP + 60).size(40, 20).build();

        this.clearButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.clear"),
                button -> clearConfigUI()
        ).pos(START_LEFT + 131, START_TOP + 60).size(40, 20).build();

        this.editWorkPosButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.apply_pos"),
                button -> {
                    try {
                        int x = Integer.parseInt(xPosEditBox.getValue().trim());
                        int y = Integer.parseInt(yPosEditBox.getValue().trim());
                        int z = Integer.parseInt(zPosEditBox.getValue().trim());
                        if (isVaildPos(x, y, z)) {
                            this.config.workPos = new BlockPos(x, y, z);
                            if (this.menu.getMaid() != null) {
                                this.config.workDim = this.menu.getMaid().level().dimension().toString();
                            }
                        } else {
                            throw new IllegalArgumentException("filter.error.invalid_pos");
                        }
                    } catch (IllegalArgumentException e) {
                        errorTip = e.getMessage();
                    }
                }
        ).pos(START_LEFT + 112, START_TOP + 116).size(60, 15).build();

        this.setCurrentPosIntoWorkPosButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.set_current"),
                button -> {
                    var maid = this.menu.getMaid();
                    if (maid != null) {
                        this.config.workPos = maid.getOnPos();
                        this.config.workDim = maid.level().dimension().toString();
                        xPosEditBox.setValue(String.valueOf(this.config.workPos.getX()));
                        yPosEditBox.setValue(String.valueOf(this.config.workPos.getY()));
                        zPosEditBox.setValue(String.valueOf(this.config.workPos.getZ()));
                    }
                }
        ).pos(START_LEFT + 112, START_TOP + 98).size(60, 15).build();

        this.importFromFilterButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.import"),
                button -> {
                    var maid = this.menu.getMaid();
                    if (maid != null) {
                        ItemStack stackInSlot = maid.getTaskInv().getStackInSlot(0);
                        if (stackInSlot.is(EDGItems.FILTER.get())) {
                            FilterTaskData filterData = FilterItem.toFilterData(stackInSlot);
                            EDGNetworkHandler.sendToServer(
                                    new SetFilterDataMessage(maid.getId(), filterData)
                            );
                            config = TaskFilterConfig.from(filterData);
                            refreshConfigUI();
                        }
                    }
                }
        ).pos(START_LEFT + 81, START_TOP + 25).size(40, 30).build();

        this.exportIntoFilterButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.export"),
                button -> {
                    var maid = this.menu.getMaid();
                    if (maid != null) {
                        updateCurrentConfig();
                        EDGNetworkHandler.sendToServer(
                                new UpdateFilterItem(maid.getId(), this.config.toImmutable())
                        );
                    }
                }
        ).pos(START_LEFT + 131, START_TOP + 25).size(40, 30).build();

        this.addRenderableWidget(switchWorkModeButton);
        this.addRenderableWidget(addPlayerListButton);
        this.addRenderableWidget(addTeamButton);
        this.addRenderableWidget(addTagButton);
        this.addRenderableWidget(resetButton);
        this.addRenderableWidget(clearButton);
        this.addRenderableWidget(editWorkPosButton);
        this.addRenderableWidget(setCurrentPosIntoWorkPosButton);
        this.addRenderableWidget(exportIntoFilterButton);
        this.addRenderableWidget(importFromFilterButton);
    }

    // ==================== 游戏模式按钮 ====================

    private void initGameModeButtons() {
        // 使用翻译键
        this.survivalModeButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.gamemode.survival"),
                button -> toggleGameMode(FilterTaskData.GameMode.SURVIVAL, button)
        ).pos(START_LEFT + 90, START_TOP + 24).size(65, 20).build();

        this.creativeModeButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.gamemode.creative"),
                button -> toggleGameMode(FilterTaskData.GameMode.CREATIVE, button)
        ).pos(START_LEFT + 90, START_TOP + 44).size(65, 20).build();

        this.adventureModeButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.gamemode.adventure"),
                button -> toggleGameMode(FilterTaskData.GameMode.ADVENTURE, button)
        ).pos(START_LEFT + 90, START_TOP + 64).size(65, 20).build();

        this.spectatorModeButton = Button.builder(
                Component.translatable("gui.eroticdungeongame.filter.gamemode.spectator"),
                button -> toggleGameMode(FilterTaskData.GameMode.SPECTATOR, button)
        ).pos(START_LEFT + 90, START_TOP + 84).size(65, 20).build();

        this.addRenderableWidget(survivalModeButton);
        this.addRenderableWidget(creativeModeButton);
        this.addRenderableWidget(adventureModeButton);
        this.addRenderableWidget(spectatorModeButton);

        updateGameModeButtons();
    }

    private void toggleGameMode(FilterTaskData.GameMode mode, Button button) {
        if (this.config.gameModes.contains(mode)) {
            this.config.gameModes.remove(mode);
        } else {
            this.config.gameModes.add(mode);
        }
        updateGameModeButtons();
    }

    private void updateGameModeButtons() {
        updateGameModeButton(survivalModeButton, FilterTaskData.GameMode.SURVIVAL);
        updateGameModeButton(creativeModeButton, FilterTaskData.GameMode.CREATIVE);
        updateGameModeButton(adventureModeButton, FilterTaskData.GameMode.ADVENTURE);
        updateGameModeButton(spectatorModeButton, FilterTaskData.GameMode.SPECTATOR);
    }

    private void updateGameModeButton(Button button, FilterTaskData.GameMode mode) {
        boolean contains = this.config.gameModes.contains(mode);
        String prefix = contains ? "§a✓ " : "§7";
        String key = switch (mode) {
            case SURVIVAL -> "gui.eroticdungeongame.filter.gamemode.survival";
            case CREATIVE -> "gui.eroticdungeongame.filter.gamemode.creative";
            case ADVENTURE -> "gui.eroticdungeongame.filter.gamemode.adventure";
            case SPECTATOR -> "gui.eroticdungeongame.filter.gamemode.spectator";
        };
        button.setMessage(Component.literal(prefix).append(Component.translatable(key)));
    }

    private void clearConfigUI() {
        loadConfigUI(new TaskFilterConfig());
    }

    private void reloadConfigUI() {
        loadConfigUI(this.originalConfig);
    }

    private void refreshConfigUI() {
        loadConfigUI(this.config);
    }

    private void loadConfigUI(@NotNull TaskFilterConfig taskFilterConfig) {
        this.config = taskFilterConfig;
        this.playerPage = 0;
        this.teamPage = 0;
        this.tagPage = 0;
        if (taskFilterConfig.ignoreOwner && !ignoreOwnerCheckBox.selected()) {
            ignoreOwnerCheckBox.onPress();
        }
        if (this.config.workPos != null) {
            xPosEditBox.setValue(String.valueOf(this.config.workPos.getX()));
            yPosEditBox.setValue(String.valueOf(this.config.workPos.getY()));
            zPosEditBox.setValue(String.valueOf(this.config.workPos.getZ()));
        } else {
            xPosEditBox.setValue("");
            yPosEditBox.setValue("");
            zPosEditBox.setValue("");
        }
        nameEditBox.setValue("");
        if (taskFilterConfig.filterMode != null) {
            updateWorkModeButton(taskFilterConfig.filterMode);
        }
        updateGameModeButtons();
        refreshList();
        updateVisibility();
        switchMode(EditMode.IDLE);
    }

    // ==================== 可见性控制 ====================

    private void updateVisibility() {
        hideAllControls();

        switch (currentMode) {
            case IDLE -> {
                resetButton.visible = true;
                ignoreOwnerCheckBox.visible = true;
                switchWorkModeButton.visible = true;
                clearButton.visible = true;
            }
            case PLAYER_LIST -> {
                nameEditBox.setVisible(true);
                addPlayerListButton.visible = true;
                pageDownButton.visible = true;
                pageUpButton.visible = true;
            }
            case TEAM_LIST -> {
                nameEditBox.setVisible(true);
                addTeamButton.visible = true;
                pageDownButton.visible = true;
                pageUpButton.visible = true;
            }
            case TAG_LIST -> {
                nameEditBox.setVisible(true);
                addTagButton.visible = true;
                pageDownButton.visible = true;
                pageUpButton.visible = true;
            }
            case WORK_POS -> {
                xPosEditBox.setVisible(true);
                yPosEditBox.setVisible(true);
                zPosEditBox.setVisible(true);
                editWorkPosButton.visible = true;
                setCurrentPosIntoWorkPosButton.visible = true;
            }
            case GAME_MODE -> {
                survivalModeButton.visible = true;
                creativeModeButton.visible = true;
                adventureModeButton.visible = true;
                spectatorModeButton.visible = true;
            }
            case IMPORT_EXPORT -> {
                if (handleFilterItem) {
                    importFromFilterButton.visible = true;
                    exportIntoFilterButton.visible = true;
                }
                resetButton.visible = true;
                clearButton.visible = true;
            }
        }
    }

    private void hideAllControls() {
        errorTip = null;

        nameEditBox.setVisible(false);
        xPosEditBox.setVisible(false);
        yPosEditBox.setVisible(false);
        zPosEditBox.setVisible(false);

        clearButton.visible = false;
        addPlayerListButton.visible = false;
        addTeamButton.visible = false;
        addTagButton.visible = false;
        switchWorkModeButton.visible = false;

        editWorkPosButton.visible = false;
        setCurrentPosIntoWorkPosButton.visible = false;

        survivalModeButton.visible = false;
        creativeModeButton.visible = false;
        adventureModeButton.visible = false;
        spectatorModeButton.visible = false;

        importFromFilterButton.visible = false;
        exportIntoFilterButton.visible = false;

        resetButton.visible = false;

        pageDownButton.visible = false;
        pageUpButton.visible = false;
        ignoreOwnerCheckBox.visible = false;
    }

    // ==================== 列表刷新 ====================

    private void refreshList() {
        listButtons.forEach(this::removeWidget);
        listButtons.clear();

        List<PlayerEntry> allPlayers = getAllPlayerEntries();

        boolean showPlayers = currentMode == EditMode.PLAYER_LIST;
        boolean showTeams = currentMode == EditMode.TEAM_LIST;
        boolean showTags = currentMode == EditMode.TAG_LIST;

        final int ITEM = 6;
        for (int i = 0; i < ITEM; i++) {
            if (showPlayers) {
                int playerIndex = this.playerPage * ITEM + i;
                if (playerIndex < allPlayers.size()) {
                    int yOffset = START_TOP + 55 + 13 * i;
                    PlayerEntry entry = allPlayers.get(playerIndex);

                    String displayName = entry.name;
                    if (entry.uuid != null && this.minecraft != null && this.minecraft.level != null) {
                        Player player = this.minecraft.level.getPlayerByUUID(entry.uuid);
                        if (player != null) {
                            displayName = player.getName().getString();
                        }
                    }

                    FilterListButton button = new FilterListButton(
                            START_LEFT + 85,
                            yOffset,
                            displayName,
                            entry.whitelisted ? FilterTaskData.FilterType.WHITELIST : FilterTaskData.FilterType.BLACKLIST,
                            playerIndex,
                            this
                    );
                    this.addRenderableWidget(button);
                    listButtons.add(button);
                }
            }

            if (showTeams) {
                int teamIndex = this.teamPage * ITEM + i;
                if (teamIndex < this.config.teams.size()) {
                    int yOffset = START_TOP + 55 + 13 * i;
                    String name = this.config.teams.get(teamIndex);
                    FilterListButton button = new FilterListButton(
                            START_LEFT + 85,
                            yOffset,
                            name,
                            FilterTaskData.FilterType.TEAM,
                            teamIndex,
                            this
                    );
                    this.addRenderableWidget(button);
                    listButtons.add(button);
                }
            }

            if (showTags) {
                int tagIndex = this.tagPage * ITEM + i;
                if (tagIndex < this.config.tags.size()) {
                    int yOffset = START_TOP + 55 + 13 * i;
                    String name = this.config.tags.get(tagIndex);
                    FilterListButton button = new FilterListButton(
                            START_LEFT + 85,
                            yOffset,
                            name,
                            FilterTaskData.FilterType.TAG,
                            tagIndex,
                            this
                    );
                    this.addRenderableWidget(button);
                    listButtons.add(button);
                }
            }
        }
    }

    private @NotNull List<PlayerEntry> getAllPlayerEntries() {
        List<PlayerEntry> entries = new ArrayList<>();

        for (Map.Entry<UUID, Boolean> entry : this.config.playerList.entrySet()) {
            UUID uuid = entry.getKey();
            boolean whitelisted = entry.getValue();
            String name = this.config.playerNames.getOrDefault(uuid, "Unknown");
            entries.add(new PlayerEntry(uuid, name, whitelisted));
        }

        for (Map.Entry<String, Boolean> entry : this.config.nameOnlyList.entrySet()) {
            String name = entry.getKey();
            boolean whitelisted = entry.getValue();
            entries.add(new PlayerEntry(null, name, whitelisted));
        }

        return entries;
    }

    private record PlayerEntry(@Nullable UUID uuid, String name, boolean whitelisted) {}

    // ==================== 回调方法 ====================

    public void removeFilterItem(FilterTaskData.@NotNull FilterType type, int index) {
        switch (type) {
            case WHITELIST, BLACKLIST -> {
                List<PlayerEntry> allPlayers = getAllPlayerEntries();
                if (index < 0 || index >= allPlayers.size()) return;

                PlayerEntry entry = allPlayers.get(index);
                if (entry.uuid != null) {
                    this.config.removePlayer(entry.uuid);
                } else {
                    this.config.removeNameOnly(entry.name);
                }
            }
            case TEAM -> {
                if (index < 0 || index >= this.config.teams.size()) return;
                this.config.teams.remove(index);
            }
            case TAG -> {
                if (index < 0 || index >= this.config.tags.size()) return;
                this.config.tags.remove(index);
            }
            default -> { /* ignore */ }
        }

        this.playerPage = Mth.clamp(this.playerPage, 0, Math.max(0, (this.config.getPlayerCount() - 1) / 4));
        this.teamPage = Mth.clamp(this.teamPage, 0, Math.max(0, (this.config.teams.size() - 1) / 4));
        this.tagPage = Mth.clamp(this.tagPage, 0, Math.max(0, (this.config.tags.size() - 1) / 4));

        refreshList();
        updateVisibility();
    }

    public void switchFilterType(FilterTaskData.FilterType type, int index) {
        if (type != FilterTaskData.FilterType.WHITELIST && type != FilterTaskData.FilterType.BLACKLIST) {
            return;
        }

        List<PlayerEntry> allPlayers = getAllPlayerEntries();
        if (index < 0 || index >= allPlayers.size()) return;

        PlayerEntry entry = allPlayers.get(index);
        boolean newStatus = !entry.whitelisted;

        if (entry.uuid != null) {
            this.config.removePlayer(entry.uuid);
            this.config.addPlayer(entry.uuid, entry.name, newStatus);
        } else {
            this.config.removeNameOnly(entry.name);
            this.config.addNameOnly(entry.name, newStatus);
        }

        refreshList();
    }

    public void switchWorkMode() {
        FilterTaskData.FilterMode[] values = FilterTaskData.FilterMode.values();
        this.config.filterMode = values[(this.config.filterMode.ordinal() + 1) % values.length];
        updateWorkModeButton(this.config.filterMode);
    }

    public void updateWorkModeButton(FilterTaskData.@NotNull FilterMode mode) {
        String key = switch (mode) {
            case WHITELIST -> "gui.eroticdungeongame.filter.mode.whitelist";
            case BLACKLIST -> "gui.eroticdungeongame.filter.mode.blacklist";
            case IDLE -> "gui.eroticdungeongame.filter.mode.idle";
        };
        this.switchWorkModeButton.setMessage(
                Component.translatable("gui.eroticdungeongame.filter.current_mode")
                        .append(" ")
                        .append(Component.translatable(key))
        );
    }

    public boolean isVaildPos(int x, int y, int z) {
        EntityMaid maid = getMaid();
        return -256 <= y && y <= 3000;
    }

    // ==================== 渲染 ====================

    @Override
    protected void renderAddition(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        START_LEFT = this.leftPos + 80;
        START_TOP = this.topPos + 28;
        int max = -1, page = -1;
        switch (currentMode) {
            case IDLE, GAME_MODE, IMPORT_EXPORT -> {}
            case PLAYER_LIST -> {
                max = Math.max(0, (this.config.getPlayerCount() - 1) / 4);
                page = this.playerPage;
            }
            case TEAM_LIST -> {
                max = Math.max(0, (this.config.teams.size() - 1) / 4);
                page = this.teamPage;
            }
            case TAG_LIST -> {
                max = Math.max(0, (this.config.tags.size() - 1) / 4);
                page = this.tagPage;
            }
            case WORK_POS -> {
                graphics.drawCenteredString(this.font, "X", START_LEFT + 94, START_TOP + 28, 0xFF5555);
                graphics.drawCenteredString(this.font, "Y", START_LEFT + 94, START_TOP + 53, 0x55FF55);
                graphics.drawCenteredString(this.font, "Z", START_LEFT + 94, START_TOP + 78, 0x5555FF);
            }
        }

        if (max >= 0 && page >= 0) {
            graphics.drawCenteredString(this.font,
                    Component.literal(String.format("%d/%d", Math.min(page + 1, max + 1), max + 1)),
                    START_LEFT + 112, START_TOP + 44, 16777215);
        }
    }

    private void renderTransTooltip(@NotNull Button button, GuiGraphics graphics, int x, int y, String key) {
        if (button.isHovered()) {
            graphics.renderComponentTooltip(
                    this.font,
                    Collections.singletonList(Component.translatable(key)),
                    x, y
            );
        }
    }

    // Tooltip 渲染 - 使用翻译键
    private void renderTooltipWithDescription(GuiGraphics graphics, int x, int y, String titleKey, String descKey) {
        if (infoButton.isHovered()) {
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(Component.translatable(titleKey).withStyle(style -> style.withBold(true)));
            tooltip.add(Component.translatable(descKey).withStyle(style -> style.withColor(0xAAAAAA)));
            graphics.renderComponentTooltip(this.font, tooltip, x, y);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int x, int y) {
        super.renderBg(graphics, partialTicks, x, y);
        graphics.blit(BG, this.leftPos + 80, this.topPos + 28, 0, 0, 176, 136);
        if (currentMode == EditMode.PLAYER_LIST || currentMode == EditMode.TEAM_LIST || currentMode == EditMode.TAG_LIST) {
            graphics.blit(BG, START_LEFT + 85, START_TOP + 55, 102, 137, 80, 78);
        }
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int x, int y) {
        super.renderTooltip(graphics, x, y);

        // 使用翻译键 + 描述
        String titleKey = "gui.eroticdungeongame.filter.mode." + currentMode.getTranslationKey();
        String descKey = "gui.eroticdungeongame.filter.mode." + currentMode.getTranslationKey() + ".desc";
        renderTooltipWithDescription(graphics, x, y, titleKey, descKey);

        // Ignore Owner Tooltip
        if (ignoreOwnerCheckBox.isHovered()) {
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(Component.translatable("gui.eroticdungeongame.filter.ignoreowner"));
            tooltip.add(Component.translatable("gui.eroticdungeongame.filter.ignoreowner.desc")
                    .withStyle(style -> style.withColor(0xAAAAAA)));
            graphics.renderComponentTooltip(this.font, tooltip, x, y);
        }

        if (errorTip != null && START_LEFT + 78 <= x && x <= START_LEFT + 175 && START_TOP + 20 <= y && y <= START_TOP + 136) {
            graphics.renderComponentTooltip(
                    this.font,
                    Collections.singletonList(Component.translatable(errorTip)),
                    x, y
            );
        }
    }

    // ==================== 生命周期 ====================

    @Override
    protected void containerTick() {
        super.containerTick();
        ItemHandlerContainer itemHandlerContainer = new ItemHandlerContainer(maid.getTaskInv());
        ItemStack item = itemHandlerContainer.getItem(0);
        boolean flag = !item.isEmpty() && item.is(EDGItems.FILTER.get());
        if (flag != handleFilterItem) {
            handleFilterItem = flag;
            updateVisibility();
        }
        if (++tick >= 100) {
            errorTip = null;
            tick = 0;
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && this.getMinecraft().player != null) {
            this.getMinecraft().player.closeContainer();
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        return switch (currentMode) {
            case PLAYER_LIST, TEAM_LIST, TAG_LIST ->
                    this.nameEditBox.keyPressed(keyCode, scanCode, modifiers) ||
                            this.nameEditBox.canConsumeInput() ||
                            super.keyPressed(keyCode, scanCode, modifiers);
            default -> super.keyPressed(keyCode, scanCode, modifiers);
        };
    }

    public void updateCurrentConfig() {
        this.config.ignoreOwner = ignoreOwnerCheckBox.selected();
    }

    @Override
    public void onClose() {
        updateCurrentConfig();
        var maid = this.menu.getMaid();
        if (maid != null) {
            FilterTaskData data = FilterTaskData.from(this.config);
            EDGNetworkHandler.sendToServer(new SetFilterDataMessage(maid.getId(), data));
        }
        super.onClose();
    }
}