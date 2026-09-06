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

package top.r3944realms.eroticdungeongame.content.item;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.FilterTaskData;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.TaskFilterConfig;
import top.r3944realms.eroticdungeongame.core.register.EDGItems;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 过滤器物品
 * 支持白名单/黑名单模式、游戏模式过滤、标签过滤、队伍过滤和工作坐标点
 * 数据模型使用 FilterTaskData，兼容 UUID 和纯名字两种存储方式
 */
public class FilterItem extends Item {

    // ==================== NBT 键名常量 ====================
    private static final String TAG_FILTER_MODE = "FilterMode";
    private static final String TAG_GAME_MODES = "GameModes";
    private static final String TAG_IS_IGNORE_OWNER = "isIgnoreOwner";
    private static final String TAG_TAGS = "Tags";
    private static final String TAG_TEAMS = "Teams";
    private static final String TAG_WORK_POS = "WorkPos";
    private static final String TAG_WORK_DIMENSION = "WorkDimension";
    private static final String TAG_PLAYERS = "Players";          // 统一玩家列表
    private static final String TAG_VERSION = "Version";          // 数据版本

    // 玩家条目子标签
    private static final String TAG_PLAYER_UUID = "UUID";
    private static final String TAG_PLAYER_NAME = "Name";
    private static final String TAG_PLAYER_STATUS = "Status";     // true=白名单, false=黑名单
    private static final String TAG_PLAYER_IS_NAME_ONLY = "IsNameOnly"; // 是否纯名字

    private static final int CURRENT_VERSION = 2;

    public FilterItem(Properties properties) {
        super(properties);
    }

    // ==================== 创建方法 ====================

    /**
     * 创建空白过滤器
     */
    public static @NotNull ItemStack createFilter() {
        return createFilter(FilterTaskData.FilterMode.WHITELIST);
    }

    /**
     * 创建过滤器并指定模式
     */
    public static @NotNull ItemStack createFilter(@NotNull FilterTaskData.FilterMode mode) {
        ItemStack stack = new ItemStack(EDGItems.FILTER.get());
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(TAG_VERSION, CURRENT_VERSION);
        tag.putString(TAG_FILTER_MODE, mode.getName());
        tag.put(TAG_GAME_MODES, new ListTag());
        tag.put(TAG_TAGS, new ListTag());
        tag.put(TAG_TEAMS, new ListTag());
        tag.put(TAG_PLAYERS, new ListTag());
        return stack;
    }

    /**
     * 从 FilterTaskData 创建过滤器
     */
    public static @NotNull ItemStack createFilter(@NotNull FilterTaskData data) {
        ItemStack stack = new ItemStack(EDGItems.FILTER.get());
        applyFilterData(stack, data);
        return stack;
    }

    /**
     * 从 TaskFilterConfig 创建过滤器
     */
    public static @NotNull ItemStack createFilter(@NotNull TaskFilterConfig config) {
        return createFilter(config.toImmutable());
    }

    // ==================== 数据转换：FilterTaskData ↔ NBT ====================

    /**
     * 从 ItemStack 的 NBT 构建 FilterTaskData
     */
    @Contract("_ -> new")
    public static @NotNull FilterTaskData toFilterData(@NotNull ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return FilterTaskData.empty();
        }

        // 检查版本，如果版本太旧则进行迁移
        int version = tag.getInt(TAG_VERSION);
        if (version < CURRENT_VERSION) {
            return migrateOldData(stack);
        }

        FilterTaskData.Builder builder = FilterTaskData.builder();

        // 1. 模式
        builder.filterMode(FilterTaskData.FilterMode.fromName(tag.getString(TAG_FILTER_MODE)));

        // 2. 游戏模式
        ListTag gameModeList = tag.getList(TAG_GAME_MODES, 8);
        for (int i = 0; i < gameModeList.size(); i++) {
            builder.addGameMode(FilterTaskData.GameMode.fromName(gameModeList.getString(i)));
        }

        // 3. 标签
        ListTag tagList = tag.getList(TAG_TAGS, 8);
        for (int i = 0; i < tagList.size(); i++) {
            builder.addTag(tagList.getString(i));
        }

        // 4. 队伍
        ListTag teamList = tag.getList(TAG_TEAMS, 8);
        for (int i = 0; i < teamList.size(); i++) {
            builder.addTeam(teamList.getString(i));
        }

        // 5. 工作坐标
        if (tag.contains(TAG_WORK_POS)) {
            CompoundTag posTag = tag.getCompound(TAG_WORK_POS);
            BlockPos pos = new BlockPos(posTag.getInt("x"), posTag.getInt("y"), posTag.getInt("z"));
            builder.workPos(pos);
            if (tag.contains(TAG_WORK_DIMENSION)) {
                builder.workDim(tag.getString(TAG_WORK_DIMENSION));
            }
        }

        // 6. 玩家列表（新格式）
        ListTag playerList = tag.getList(TAG_PLAYERS, 10); // 10 = CompoundTag
        for (int i = 0; i < playerList.size(); i++) {
            CompoundTag playerEntry = playerList.getCompound(i);
            boolean isNameOnly = playerEntry.getBoolean(TAG_PLAYER_IS_NAME_ONLY);
            boolean status = playerEntry.getBoolean(TAG_PLAYER_STATUS);

            if (isNameOnly) {
                // 纯名字
                String name = playerEntry.getString(TAG_PLAYER_NAME);
                if (!name.isEmpty()) {
                    builder.addNameOnly(name, status);
                }
            } else {
                // UUID + 名字
                String uuidStr = playerEntry.getString(TAG_PLAYER_UUID);
                String name = playerEntry.getString(TAG_PLAYER_NAME);
                if (!uuidStr.isEmpty()) {
                    try {
                        UUID uuid = UUID.fromString(uuidStr);
                        builder.addPlayer(uuid, name.isEmpty() ? "Unknown" : name, status);
                    } catch (IllegalArgumentException e) {
                        // UUID 无效，降级为纯名字
                        if (!name.isEmpty()) {
                            builder.addNameOnly(name, status);
                        }
                    }
                } else if (!name.isEmpty()) {
                    // 没有 UUID，但有名字 -> 纯名字
                    builder.addNameOnly(name, status);
                }
            }
        }
        builder.ignoreOwner(tag.getBoolean(TAG_IS_IGNORE_OWNER));
        return builder.build();
    }

    /**
     * 将 FilterTaskData 写入 ItemStack 的 NBT
     */
    public static void applyFilterData(@NotNull ItemStack stack, @NotNull FilterTaskData data) {
        CompoundTag tag = stack.getOrCreateTag();

        // 清空旧数据
        tag.remove(TAG_PLAYERS);

        // 版本
        tag.putInt(TAG_VERSION, CURRENT_VERSION);

        // 1. 模式
        tag.putString(TAG_FILTER_MODE, data.filterMode().getName());

        // 2. 游戏模式
        ListTag gameModeList = new ListTag();
        data.gameModes().forEach(gm -> gameModeList.add(StringTag.valueOf(gm.getName())));
        tag.put(TAG_GAME_MODES, gameModeList);

        // 3. 标签
        ListTag tagList = new ListTag();
        for (String t : data.tags()) {
            tagList.add(StringTag.valueOf(t));
        }
        tag.put(TAG_TAGS, tagList);

        // 4. 队伍
        ListTag teamList = new ListTag();
        for (String team : data.teams()) {
            teamList.add(StringTag.valueOf(team));
        }
        tag.put(TAG_TEAMS, teamList);

        // 5. 工作坐标
        if (data.workPos() != null) {
            CompoundTag posTag = new CompoundTag();
            posTag.putInt("x", data.workPos().getX());
            posTag.putInt("y", data.workPos().getY());
            posTag.putInt("z", data.workPos().getZ());
            tag.put(TAG_WORK_POS, posTag);
            if (data.workDim() != null) {
                tag.putString(TAG_WORK_DIMENSION, data.workDim());
            }
        } else {
            tag.remove(TAG_WORK_POS);
            tag.remove(TAG_WORK_DIMENSION);
        }

        // 6. 玩家列表
        ListTag playerList = new ListTag();

        // 6a. UUID 玩家
        for (Map.Entry<UUID, Boolean> entry : data.playerList().entrySet()) {
            CompoundTag playerEntry = new CompoundTag();
            playerEntry.putString(TAG_PLAYER_UUID, entry.getKey().toString());
            playerEntry.putString(TAG_PLAYER_NAME, data.playerNames().getOrDefault(entry.getKey(), "Unknown"));
            playerEntry.putBoolean(TAG_PLAYER_STATUS, entry.getValue());
            playerEntry.putBoolean(TAG_PLAYER_IS_NAME_ONLY, false);
            playerList.add(playerEntry);
        }

        // 6b. 纯名字玩家
        for (Map.Entry<String, Boolean> entry : data.nameOnlyList().entrySet()) {
            CompoundTag playerEntry = new CompoundTag();
            playerEntry.putString(TAG_PLAYER_NAME, entry.getKey());
            playerEntry.putBoolean(TAG_PLAYER_STATUS, entry.getValue());
            playerEntry.putBoolean(TAG_PLAYER_IS_NAME_ONLY, true);
            playerList.add(playerEntry);
        }

        tag.put(TAG_PLAYERS, playerList);
        tag.putBoolean(TAG_IS_IGNORE_OWNER, data.ignoreOwner());
    }

    /**
     * 从 TaskFilterConfig 写入（便捷方法）
     */
    public static void applyFilterConfig(@NotNull ItemStack stack, @NotNull TaskFilterConfig config) {
        applyFilterData(stack, config.toImmutable());
    }

    /**
     * 从 ItemStack 读取为 TaskFilterConfig（便捷方法）
     */
    @Contract("_ -> new")
    public static @NotNull TaskFilterConfig toFilterConfig(@NotNull ItemStack stack) {
        return toFilterData(stack).toMutable();
    }

    // ==================== 迁移旧数据 ====================

    /**
     * 迁移旧版本 NBT 数据到新格式
     */
    private static FilterTaskData migrateOldData(@NotNull ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null) {
            return FilterTaskData.empty();
        }

        FilterTaskData.Builder builder = FilterTaskData.builder();

        // 模式
        builder.filterMode(FilterTaskData.FilterMode.fromName(tag.getString(TAG_FILTER_MODE)));

        // 游戏模式
        ListTag gameModeList = tag.getList(TAG_GAME_MODES, 8);
        for (int i = 0; i < gameModeList.size(); i++) {
            builder.addGameMode(FilterTaskData.GameMode.fromName(gameModeList.getString(i)));
        }

        // 标签
        ListTag tagList = tag.getList(TAG_TAGS, 8);
        for (int i = 0; i < tagList.size(); i++) {
            builder.addTag(tagList.getString(i));
        }

        // 队伍
        ListTag teamList = tag.getList(TAG_TEAMS, 8);
        for (int i = 0; i < teamList.size(); i++) {
            builder.addTeam(teamList.getString(i));
        }

        // 工作坐标
        if (tag.contains(TAG_WORK_POS)) {
            CompoundTag posTag = tag.getCompound(TAG_WORK_POS);
            builder.workPos(new BlockPos(posTag.getInt("x"), posTag.getInt("y"), posTag.getInt("z")));
            if (tag.contains(TAG_WORK_DIMENSION)) {
                builder.workDim(tag.getString(TAG_WORK_DIMENSION));
            }
        }

        // 迁移旧格式的白名单/黑名单 (TAG_WHITELIST_PLAYERS / TAG_BLACKLIST_PLAYERS)
        migratePlayerList(tag, "WhitelistPlayers", true, builder);
        migratePlayerList(tag, "BlacklistPlayers", false, builder);

        return builder.build();
    }

    @SuppressWarnings("SameParameterValue")
    private static void migratePlayerList(CompoundTag tag, String key, boolean status, FilterTaskData.Builder builder) {
        if (!tag.contains(key)) return;

        ListTag list = tag.getList(key, 8);
        for (int i = 0; i < list.size(); i++) {
            String value = list.getString(i);
            try {
                UUID uuid = UUID.fromString(value);
                builder.addPlayer(uuid, "Unknown", status);
            } catch (IllegalArgumentException e) {
                builder.addNameOnly(value, status);
            }
        }
    }

    // ==================== 设置方法（直接操作 NBT） ====================

    /**
     * 设置过滤器模式
     */
    public static void setFilterMode(@NotNull ItemStack stack, @NotNull FilterTaskData.FilterMode mode) {
        FilterTaskData data = toFilterData(stack);
        FilterTaskData newData = new FilterTaskData(
                mode,
                data.gameModes(),
                data.tags(),
                data.teams(),
                data.workPos(),
                data.workDim(),
                data.playerList(),
                data.playerNames(),
                data.nameOnlyList(),
                data.nameToUuid(),
                data.ignoreOwner()
        );
        applyFilterData(stack, newData);
    }

    /**
     * 添加游戏模式
     */
    public static void addGameMode(@NotNull ItemStack stack, @NotNull FilterTaskData.GameMode mode) {
        FilterTaskData data = toFilterData(stack);
        Set<FilterTaskData.GameMode> newModes = new HashSet<>(data.gameModes());
        newModes.add(mode);
        applyFilterData(stack, new FilterTaskData(
                data.filterMode(),
                Collections.unmodifiableSet(newModes),
                data.tags(),
                data.teams(),
                data.workPos(),
                data.workDim(),
                data.playerList(),
                data.playerNames(),
                data.nameOnlyList(),
                data.nameToUuid(),
                data.ignoreOwner()
        ));
    }

    /**
     * 移除游戏模式
     */
    public static void removeGameMode(@NotNull ItemStack stack, FilterTaskData.GameMode mode) {
        FilterTaskData data = toFilterData(stack);
        Set<FilterTaskData.GameMode> newModes = new HashSet<>(data.gameModes());
        newModes.remove(mode);
        applyFilterData(stack, new FilterTaskData(
                data.filterMode(),
                Collections.unmodifiableSet(newModes),
                data.tags(),
                data.teams(),
                data.workPos(),
                data.workDim(),
                data.playerList(),
                data.playerNames(),
                data.nameOnlyList(),
                data.nameToUuid(),
                data.ignoreOwner()
        ));
    }

    /**
     * 添加标签
     */
    public static void addTag(@NotNull ItemStack stack, String tag) {
        FilterTaskData data = toFilterData(stack);
        Set<String> newTags = new HashSet<>(data.tags());
        newTags.add(tag);
        applyFilterData(stack, new FilterTaskData(
                data.filterMode(),
                data.gameModes(),
                Collections.unmodifiableSet(newTags),
                data.teams(),
                data.workPos(),
                data.workDim(),
                data.playerList(),
                data.playerNames(),
                data.nameOnlyList(),
                data.nameToUuid(),
                data.ignoreOwner()
        ));
    }

    /**
     * 添加队伍
     */
    public static void addTeam(@NotNull ItemStack stack, String team) {
        FilterTaskData data = toFilterData(stack);
        Set<String> newTeams = new HashSet<>(data.teams());
        newTeams.add(team);
        applyFilterData(stack, new FilterTaskData(
                data.filterMode(),
                data.gameModes(),
                data.tags(),
                Collections.unmodifiableSet(newTeams),
                data.workPos(),
                data.workDim(),
                data.playerList(),
                data.playerNames(),
                data.nameOnlyList(),
                data.nameToUuid(),
                data.ignoreOwner()
        ));
    }

    /**
     * 设置工作坐标
     */
    public static void setWorkPosition(@NotNull ItemStack stack, @NotNull BlockPos pos, String dimension) {
        FilterTaskData data = toFilterData(stack);
        applyFilterData(stack, new FilterTaskData(
                data.filterMode(),
                data.gameModes(),
                data.tags(),
                data.teams(),
                pos,
                dimension,
                data.playerList(),
                data.playerNames(),
                data.nameOnlyList(),
                data.nameToUuid(),
                data.ignoreOwner()
        ));
    }

    /**
     * 移除工作坐标
     */
    public static void removeWorkPosition(@NotNull ItemStack stack) {
        FilterTaskData data = toFilterData(stack);
        applyFilterData(stack, new FilterTaskData(
                data.filterMode(),
                data.gameModes(),
                data.tags(),
                data.teams(),
                null,
                null,
                data.playerList(),
                data.playerNames(),
                data.nameOnlyList(),
                data.nameToUuid(),
                data.ignoreOwner()
        ));
    }

    /**
     * 添加白名单玩家（支持 UUID 或名字）
     */
    public static void addWhitelistPlayer(@NotNull ItemStack stack, String uuidOrName) {
        addPlayer(stack, uuidOrName, true);
    }

    /**
     * 添加黑名单玩家（支持 UUID 或名字）
     */
    public static void addBlacklistPlayer(@NotNull ItemStack stack, String uuidOrName) {
        addPlayer(stack, uuidOrName, false);
    }

    /**
     * 添加玩家（支持 UUID 或名字）
     */
    public static void addPlayer(@NotNull ItemStack stack, String uuidOrName, boolean whitelisted) {
        try {
            UUID uuid = UUID.fromString(uuidOrName);
            addPlayer(stack, uuid, "Unknown", whitelisted);
        } catch (IllegalArgumentException e) {
            addNameOnlyPlayer(stack, uuidOrName, whitelisted);
        }
    }

    /**
     * 添加 UUID 玩家
     */
    public static void addPlayer(@NotNull ItemStack stack, UUID uuid, String name, boolean whitelisted) {
        TaskFilterConfig config = toFilterConfig(stack);
        config.addPlayer(uuid, name, whitelisted);
        applyFilterConfig(stack, config);
    }

    /**
     * 添加纯名字玩家
     */
    public static void addNameOnlyPlayer(@NotNull ItemStack stack, String name, boolean whitelisted) {
        TaskFilterConfig config = toFilterConfig(stack);
        config.addNameOnly(name, whitelisted);
        applyFilterConfig(stack, config);
    }

    /**
     * 移除玩家
     */
    public static void removePlayer(@NotNull ItemStack stack, String uuidOrName) {
        try {
            UUID uuid = UUID.fromString(uuidOrName);
            removePlayer(stack, uuid);
        } catch (IllegalArgumentException e) {
            removeNameOnlyPlayer(stack, uuidOrName);
        }
    }

    /**
     * 移除 UUID 玩家
     */
    public static void removePlayer(@NotNull ItemStack stack, UUID uuid) {
        TaskFilterConfig config = toFilterConfig(stack);
        config.removePlayer(uuid);
        applyFilterConfig(stack, config);
    }

    /**
     * 移除纯名字玩家
     */
    public static void removeNameOnlyPlayer(@NotNull ItemStack stack, String name) {
        TaskFilterConfig config = toFilterConfig(stack);
        config.removeNameOnly(name);
        applyFilterConfig(stack, config);
    }

    /**
     * 切换玩家状态（白 ↔ 黑）
     */
    public static void togglePlayerStatus(@NotNull ItemStack stack, UUID uuid) {
        TaskFilterConfig config = toFilterConfig(stack);
        config.togglePlayerStatus(uuid);
        applyFilterConfig(stack, config);
    }

    /**
     * 升级纯名字玩家到 UUID
     */
    public static boolean upgradeNameToUuid(@NotNull ItemStack stack, UUID uuid, String name) {
        TaskFilterConfig config = toFilterConfig(stack);
        boolean upgraded = config.upgradeNameToUuid(uuid, name);
        if (upgraded) {
            applyFilterConfig(stack, config);
        }
        return upgraded;
    }

    // ==================== 读取方法 ====================

    /**
     * 获取过滤器模式
     */
    public static FilterTaskData.FilterMode getFilterMode(@NotNull ItemStack stack) {
        return toFilterData(stack).filterMode();
    }

    /**
     * 获取游戏模式列表
     */
    public static @NotNull Set<FilterTaskData.GameMode> getGameModes(@NotNull ItemStack stack) {
        return toFilterData(stack).gameModes();
    }

    /**
     * 获取标签列表
     */
    public static @NotNull Set<String> getTags(@NotNull ItemStack stack) {
        return toFilterData(stack).tags();
    }

    /**
     * 获取队伍列表
     */
    public static @NotNull Set<String> getTeams(@NotNull ItemStack stack) {
        return toFilterData(stack).teams();
    }

    /**
     * 获取工作坐标
     */
    @Nullable
    public static BlockPos getWorkPosition(@NotNull ItemStack stack) {
        return toFilterData(stack).workPos();
    }

    /**
     * 获取工作维度
     */
    @Nullable
    public static String getWorkDimension(@NotNull ItemStack stack) {
        return toFilterData(stack).workDim();
    }

    /**
     * 获取白名单玩家列表（包含 UUID 和名字）
     */
    public static @NotNull Set<String> getWhitelistPlayers(@NotNull ItemStack stack) {
        FilterTaskData data = toFilterData(stack);
        Set<String> result = new HashSet<>();
        for (Map.Entry<UUID, Boolean> entry : data.playerList().entrySet()) {
            if (entry.getValue()) {
                result.add(entry.getKey().toString());
            }
        }
        for (Map.Entry<String, Boolean> entry : data.nameOnlyList().entrySet()) {
            if (entry.getValue()) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    /**
     * 获取黑名单玩家列表（包含 UUID 和名字）
     */
    public static @NotNull Set<String> getBlacklistPlayers(@NotNull ItemStack stack) {
        FilterTaskData data = toFilterData(stack);
        Set<String> result = new HashSet<>();
        for (Map.Entry<UUID, Boolean> entry : data.playerList().entrySet()) {
            if (!entry.getValue()) {
                result.add(entry.getKey().toString());
            }
        }
        for (Map.Entry<String, Boolean> entry : data.nameOnlyList().entrySet()) {
            if (!entry.getValue()) {
                result.add(entry.getKey());
            }
        }
        return result;
    }

    /**
     * 获取所有玩家
     */
    public static @NotNull Set<String> getAllPlayers(@NotNull ItemStack stack) {
        FilterTaskData data = toFilterData(stack);
        Set<String> result = new HashSet<>();
        data.playerList().keySet().forEach(uuid -> result.add(uuid.toString()));
        result.addAll(data.nameOnlyList().keySet());
        return result;
    }

    /**
     * 获取玩家状态
     * @return true=白名单, false=黑名单, null=不在名单中
     */
    @Nullable
    public static Boolean getPlayerStatus(@NotNull ItemStack stack, @NotNull ServerPlayer player) {
        return toFilterConfig(stack).getPlayerStatus(player.getUUID(), player.getName().getString()).orElse(null);
    }

    /**
     * 检查玩家是否在名单中
     */
    public static boolean isInList(@NotNull ItemStack stack, @NotNull ServerPlayer player) {
        return getPlayerStatus(stack, player) != null;
    }

    /**
     * 检查玩家是否匹配过滤器条件
     */
    public static boolean matches(@NotNull ItemStack stack, @NotNull ServerPlayer player) {
        return toFilterConfig(stack).matches(player);
    }

    /**
     * 检查坐标是否在工作点附近
     */
    public static boolean isNearWorkPosition(@NotNull ItemStack stack, BlockPos pos, int radius) {
        BlockPos workPos = getWorkPosition(stack);
        if (workPos == null) return true;
        return workPos.distSqr(pos) <= radius * radius;
    }

    public static boolean isIgnoreOwner(@NotNull ItemStack stack) {
        return toFilterData(stack).ignoreOwner();
    }


    // ==================== 游戏模式工具 ====================

    public static FilterTaskData.GameMode getPlayerGameMode(@NotNull ServerPlayer player) {
        return switch (player.gameMode.getGameModeForPlayer()) {
            case SURVIVAL -> FilterTaskData.GameMode.SURVIVAL;
            case CREATIVE -> FilterTaskData.GameMode.CREATIVE;
            case ADVENTURE -> FilterTaskData.GameMode.ADVENTURE;
            case SPECTATOR -> FilterTaskData.GameMode.SPECTATOR;
        };
    }

    // ==================== Tooltip ====================

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);

        FilterTaskData data = toFilterData(stack);
        FilterTaskData.FilterMode mode = data.filterMode();

        // 模式
        String modeKey = switch (mode) {
            case WHITELIST -> "whitelist";
            case BLACKLIST -> "blacklist";
            case IDLE -> "idle";
        };
        if (isIgnoreOwner(stack)) {
            tooltip.add(Component.translatable("tooltip.eroticdungeongame.filter.ignoreowner"));
        }
        if (mode == FilterTaskData.FilterMode.IDLE) {
            tooltip.add(Component.translatable("tooltip.eroticdungeongame.filter.mode",
                    Component.translatable("filter.eroticdungeongame.mode.idle").withStyle(net.minecraft.ChatFormatting.GRAY)));
        } else {
            tooltip.add(Component.translatable("tooltip.eroticdungeongame.filter.mode",
                    Component.translatable("filter.eroticdungeongame.mode." + modeKey)));
        }

        // 游戏模式
        if (!data.gameModes().isEmpty()) {
            String modes = data.gameModes().stream()
                    .map(gm -> Component.translatable("gameMode." + gm.getName()).getString())
                    .collect(Collectors.joining(", "));
            tooltip.add(Component.translatable("tooltip.eroticdungeongame.filter.gamemodes", Component.literal(modes)));
        }

        // 标签
        if (!data.tags().isEmpty()) {
            tooltip.add(Component.translatable("tooltip.eroticdungeongame.filter.tags",
                    Component.literal(String.join(", ", data.tags()))));
        }

        // 队伍
        if (!data.teams().isEmpty()) {
            tooltip.add(Component.translatable("tooltip.eroticdungeongame.filter.teams",
                    Component.literal(String.join(", ", data.teams()))));
        }

        // 工作坐标
        if (data.workPos() != null) {
            BlockPos pos = data.workPos();
            String dim = data.workDim() != null ? data.workDim() : "unknown";
            tooltip.add(Component.translatable("tooltip.eroticdungeongame.filter.workpos",
                    pos.getX(), pos.getY(), pos.getZ(),
                    Component.translatable("dimension." + dim.replace(":", "."))));
        }

        // 玩家统计
        int whitelistCount = 0;
        int blacklistCount = 0;

        for (Boolean status : data.playerList().values()) {
            if (status) whitelistCount++;
            else blacklistCount++;
        }
        for (Boolean status : data.nameOnlyList().values()) {
            if (status) whitelistCount++;
            else blacklistCount++;
        }

        if (whitelistCount > 0) {
            tooltip.add(Component.translatable("tooltip.eroticdungeongame.filter.whitelist", whitelistCount));
            if (flag.isAdvanced()) {
                // 显示详细白名单
                data.playerList().entrySet().stream()
                        .filter(Map.Entry::getValue)
                        .forEach(e -> tooltip.add(Component.literal("  §7- §f" +
                                data.playerNames().getOrDefault(e.getKey(), "Unknown") +
                                " (" + e.getKey() + ")")));
                data.nameOnlyList().entrySet().stream()
                        .filter(Map.Entry::getValue)
                        .forEach(e -> tooltip.add(Component.literal("  §7- §f" + e.getKey() + " (name only)")));
            }
        }

        if (blacklistCount > 0) {
            tooltip.add(Component.translatable("tooltip.eroticdungeongame.filter.blacklist", blacklistCount));
            if (flag.isAdvanced()) {
                // 显示详细黑名单
                data.playerList().entrySet().stream()
                        .filter(e -> !e.getValue())
                        .forEach(e -> tooltip.add(Component.literal("  §7- §c" +
                                data.playerNames().getOrDefault(e.getKey(), "Unknown") +
                                " (" + e.getKey() + ")")));
                data.nameOnlyList().entrySet().stream()
                        .filter(e -> !e.getValue())
                        .forEach(e -> tooltip.add(Component.literal("  §7- §c" + e.getKey() + " (name only)")));
            }
        }

        // 显示数据版本（调试用）
        if (flag.isAdvanced()) {
            CompoundTag tag = stack.getTag();
            int version = tag != null ? tag.getInt(TAG_VERSION) : 0;
            tooltip.add(Component.literal("§8Version: " + version));
            tooltip.add(Component.literal("§8Players: " + (data.playerList().size() + data.nameOnlyList().size())));
        }
    }
}