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

package top.r3944realms.eroticdungeongame.core.compat.maid.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.lib39.util.lang.Pair;

import java.util.*;
import java.util.stream.Collectors;

/** 通过 TaskDataKey 持久化+同步的过滤器数据 */
public record FilterTaskData(
        FilterMode filterMode,
        Set<GameMode> gameModes,
        Set<String> tags,
        Set<String> teams,
        @Nullable BlockPos workPos,
        @Nullable String workDim,
        Map<UUID, Boolean> playerList,        // UUID -> 状态 (true=白名单)
        Map<UUID, String> playerNames,        // UUID -> 名字 (缓存)
        Map<String, Boolean> nameOnlyList,    // 名字 -> 状态 (无UUID的fallback)
        Map<String, UUID> nameToUuid,         // 名字 -> UUID (懒加载映射)
        boolean ignoreOwner
) {
    // ========== Codec (支持纯名字配置) ==========

    private static final Codec<List<GameMode>> GML_CODEC =
            GameMode.CODEC.listOf();
    private static final Codec<Set<GameMode>> GMS_CODEC =
            GML_CODEC.xmap(HashSet::new, ArrayList::new);
    private static final Codec<Set<String>> STR_SET =
            Codec.STRING.listOf().xmap(HashSet::new, ArrayList::new);
    private static final Codec<BlockPos> BP =
            RecordCodecBuilder.create(i -> i.group(
                    Codec.INT.fieldOf("x").forGetter(BlockPos::getX),
                    Codec.INT.fieldOf("y").forGetter(BlockPos::getY),
                    Codec.INT.fieldOf("z").forGetter(BlockPos::getZ)
            ).apply(i, BlockPos::new));

    // 玩家条目：支持 UUID 或纯名字
    private static final Codec<Map.Entry<String, Boolean>> NAME_ONLY_ENTRY =
            RecordCodecBuilder.create(i -> i.group(
                    Codec.STRING.fieldOf("name").forGetter(Map.Entry::getKey),
                    Codec.BOOL.fieldOf("whitelisted").forGetter(Map.Entry::getValue)
            ).apply(i, Map::entry));

    private static final Codec<Map<String, Boolean>> NAME_ONLY_MAP =
            Codec.list(NAME_ONLY_ENTRY)
                    .xmap(
                            list -> list.stream().collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)),
                            map -> map.entrySet().stream().toList()
                    );

    // UUID 玩家条目
    private static final Codec<Map.Entry<UUID, Pair<String, Boolean>>> UUID_PLAYER_ENTRY =
            RecordCodecBuilder.create(i -> i.group(
                    Codec.STRING.xmap(UUID::fromString, UUID::toString).fieldOf("uuid").forGetter(Map.Entry::getKey),
                    Codec.STRING.fieldOf("name").forGetter(e -> e.getValue().first),
                    Codec.BOOL.fieldOf("whitelisted").forGetter(e -> e.getValue().second)
            ).apply(i, (uuid, name, whitelisted) ->
                    Map.entry(uuid, Pair.of(name, whitelisted))
            ));

    private static final Codec<Map<UUID, Pair<String, Boolean>>> UUID_PLAYER_MAP =
            Codec.list(UUID_PLAYER_ENTRY)
                    .xmap(
                            list -> list.stream().collect(
                                    Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)
                            ),
                            map -> map.entrySet().stream().toList()
                    );

    public static final Codec<FilterTaskData> CODEC = RecordCodecBuilder.create(i -> i.group(
            FilterMode.CODEC.optionalFieldOf("filterMode", FilterMode.WHITELIST).forGetter(FilterTaskData::filterMode),
            GMS_CODEC.optionalFieldOf("gameModes", Set.of()).forGetter(FilterTaskData::gameModes),
            STR_SET.optionalFieldOf("tags", Set.of()).forGetter(FilterTaskData::tags),
            STR_SET.optionalFieldOf("teams", Set.of()).forGetter(FilterTaskData::teams),
            BP.optionalFieldOf("workPos").forGetter(d -> Optional.ofNullable(d.workPos)),
            Codec.STRING.optionalFieldOf("workDim").forGetter(d -> Optional.ofNullable(d.workDim)),
            UUID_PLAYER_MAP.optionalFieldOf("players", Map.of())
                    .forGetter(d -> {
                        Map<UUID, Pair<String, Boolean>> result = new HashMap<>();
                        for (UUID uuid : d.playerList.keySet()) {
                            result.put(uuid, Pair.of(
                                    d.playerNames.getOrDefault(uuid, "Unknown"),
                                    d.playerList.get(uuid)
                            ));
                        }
                        return result;
                    }),
            NAME_ONLY_MAP.optionalFieldOf("nameOnly", Map.of())
                    .forGetter(FilterTaskData::nameOnlyList),
            Codec.BOOL.fieldOf("ignoreOwner").forGetter(FilterTaskData::ignoreOwner)
    ).apply(i, FilterTaskData::getFilterTaskData));

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    @Contract("_, _, _, _, _, _, _, _, _ -> new")
    private static @NotNull FilterTaskData getFilterTaskData(FilterMode mode, Set<GameMode> gm, Set<String> tags, Set<String> teams, Optional<BlockPos> wp, Optional<String> wd, @NotNull Map<UUID, Pair<String, Boolean>> uuidData, Map<String, Boolean> nameOnlyData, boolean ignoreOwner) {
        // 从 UUID 数据恢复
        Map<UUID, Boolean> list = new HashMap<>();
        Map<UUID, String> names = new HashMap<>();
        for (Map.Entry<UUID, Pair<String, Boolean>> entry : uuidData.entrySet()) {
            list.put(entry.getKey(), entry.getValue().second);
            names.put(entry.getKey(), entry.getValue().first);
        }

        // nameOnlyData 直接使用
        Map<String, Boolean> nameOnly = new HashMap<>(nameOnlyData);
        Map<String, UUID> nameToUuid = new HashMap<>();

        // 自动映射：如果 nameOnly 中有名字，且能在 uuidData 中找到对应 UUID，则建立映射
        for (String name : nameOnly.keySet()) {
            for (Map.Entry<UUID, Pair<String, Boolean>> entry : uuidData.entrySet()) {
                if (entry.getValue().first.equalsIgnoreCase(name)) {
                    nameToUuid.put(name.toLowerCase(), entry.getKey());
                    break;
                }
            }
        }

        return new FilterTaskData(
                mode, gm, tags, teams,
                wp.orElse(null), wd.orElse(null),
                Collections.unmodifiableMap(list),
                Collections.unmodifiableMap(names),
                Collections.unmodifiableMap(nameOnly),
                Collections.unmodifiableMap(nameToUuid),
                ignoreOwner

        );
    }

    // ========== 工厂方法 ==========

    @Contract(" -> new")
    public static @NotNull FilterTaskData empty() {
        return new FilterTaskData(
                FilterMode.WHITELIST,
                Set.of(),
                Set.of(),
                Set.of(),
                null,
                null,
                Map.of(),
                Map.of(),
                Map.of(),
                Map.of(),
                true
        );
    }

    // ========== 查询方法 ==========

    public boolean hasValidConfig() {
        return workPos != null;
    }

    public int getPlayerCount() {
        return playerList.size() + nameOnlyList.size();
    }

    public @NotNull Set<UUID> getPlayerUUIDs() {
        return playerList.keySet();
    }

    public @NotNull Set<String> getNameOnlyPlayers() {
        return nameOnlyList.keySet();
    }

    public @NotNull Map<UUID, Boolean> getPlayerList() {
        return playerList;
    }

    public @NotNull Map<String, Boolean> getNameOnlyList() {
        return nameOnlyList;
    }

    /**
     * 获取玩家状态（优先 UUID，降级到名字）
     */
    public Optional<Boolean> getPlayerStatus(@Nullable UUID uuid, @Nullable String name) {
        if (uuid != null) {
            Boolean status = playerList.get(uuid);
            if (status != null) {
                return Optional.of(status);
            }
        }

        if (name != null && !name.isEmpty()) {
            // 先查 nameToUuid 映射
            UUID mappedUuid = nameToUuid.get(name.toLowerCase());
            if (mappedUuid != null) {
                Boolean status = playerList.get(mappedUuid);
                if (status != null) {
                    return Optional.of(status);
                }
            }

            // 查纯名字列表
            Boolean status = nameOnlyList.get(name);
            if (status != null) {
                return Optional.of(status);
            }

            // 忽略大小写查找
            for (Map.Entry<String, Boolean> entry : nameOnlyList.entrySet()) {
                if (entry.getKey().equalsIgnoreCase(name)) {
                    return Optional.of(entry.getValue());
                }
            }
        }

        return Optional.empty();
    }

    public @NotNull Optional<String> getPlayerName(UUID uuid) {
        return Optional.ofNullable(playerNames.get(uuid));
    }

    public Optional<UUID> findPlayerByName(String name) {
        if (name == null || name.isEmpty()) {
            return Optional.empty();
        }

        // 1. 查映射缓存
        UUID cached = nameToUuid.get(name.toLowerCase());
        if (cached != null) {
            return Optional.of(cached);
        }

        // 2. 查 UUID 列表中的名字
        for (Map.Entry<UUID, String> entry : playerNames.entrySet()) {
            if (entry.getValue().equalsIgnoreCase(name)) {
                UUID uuid = entry.getKey();
                // 缓存映射
                nameToUuid.put(name.toLowerCase(), uuid);
                return Optional.of(uuid);
            }
        }

        // 3. 纯名字列表中查找
        for (String entry : nameOnlyList.keySet()) {
            if (entry.equalsIgnoreCase(name)) {
                // 没有 UUID，返回空
                return Optional.empty();
            }
        }

        return Optional.empty();
    }

    // ========== 升级逻辑：名字 -> UUID ==========

    /**
     * 尝试将名字列表中的玩家升级为 UUID 关联
     *
     * @param uuid 玩家 UUID
     * @param name 玩家名字
     * @return 升级后的新数据，如果无变化则返回 this
     */
    public FilterTaskData upgradeNameToUuid(UUID uuid, String name) {
        if (uuid == null || name == null || name.isEmpty()) {
            return this;
        }

        // 检查是否已经有这个 UUID 或名字
        if (playerList.containsKey(uuid)) {
            return this; // 已有 UUID，无需升级
        }

        // 查找名字是否在 nameOnlyList 中（忽略大小写）
        Boolean status = null;
        String matchedName = null;

        for (Map.Entry<String, Boolean> entry : nameOnlyList.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name)) {
                status = entry.getValue();
                matchedName = entry.getKey();
                break;
            }
        }

        if (status == null) {
            return this; // 名字不在列表中
        }

        // 创建新的可变副本
        Map<UUID, Boolean> newPlayerList = new HashMap<>(playerList);
        Map<UUID, String> newPlayerNames = new HashMap<>(playerNames);
        Map<String, Boolean> newNameOnlyList = new HashMap<>(nameOnlyList);
        Map<String, UUID> newNameToUuid = new HashMap<>(nameToUuid);

        // 1. 移除名字条目
        newNameOnlyList.remove(matchedName);

        // 2. 添加到 UUID 列表
        newPlayerList.put(uuid, status);
        newPlayerNames.put(uuid, name);

        // 3. 更新映射
        newNameToUuid.put(name.toLowerCase(), uuid);

        return new FilterTaskData(
                filterMode,
                gameModes,
                tags,
                teams,
                workPos,
                workDim,
                Collections.unmodifiableMap(newPlayerList),
                Collections.unmodifiableMap(newPlayerNames),
                Collections.unmodifiableMap(newNameOnlyList),
                Collections.unmodifiableMap(newNameToUuid),
                ignoreOwner
        );
    }

    /**
     * 批量升级所有已知名字（玩家上线时调用）
     */
    public FilterTaskData upgradeAllKnownPlayers(Map<String, UUID> knownPlayers) {
        FilterTaskData result = this;

        for (Map.Entry<String, UUID> entry : knownPlayers.entrySet()) {
            String name = entry.getKey();
            UUID uuid = entry.getValue();

            // 尝试升级
            FilterTaskData upgraded = result.upgradeNameToUuid(uuid, name);
            if (upgraded != result) {
                result = upgraded;
            }
        }

        return result;
    }

    // ========== 转换为 Mutable ==========

    public @NotNull TaskFilterConfig toMutable() {
        TaskFilterConfig c = new TaskFilterConfig();
        c.filterMode = filterMode;
        c.gameModes = new HashSet<>(gameModes);
        c.tags = new ArrayList<>(tags);
        c.teams = new ArrayList<>(teams);
        c.workPos = workPos;
        c.workDim = workDim;
        c.playerList.putAll(playerList);
        c.playerNames.putAll(playerNames);
        c.nameOnlyList.putAll(nameOnlyList);
        c.nameToUuid.putAll(nameToUuid);
        c.ignoreOwner = ignoreOwner;
        return c;
    }

    @Contract("_ -> new")
    public static @NotNull FilterTaskData from(@NotNull TaskFilterConfig c) {
        return new FilterTaskData(
                c.filterMode,
                new HashSet<>(c.gameModes),
                new HashSet<>(c.tags),
                new HashSet<>(c.teams),
                c.workPos,
                c.workDim,
                Map.copyOf(c.playerList),
                Map.copyOf(c.playerNames),
                Map.copyOf(c.nameOnlyList),
                Map.copyOf(c.nameToUuid),
                c.ignoreOwner
        );
    }

    // ========== Builder ==========

    public static class Builder {
        private FilterMode filterMode = FilterMode.WHITELIST;
        private final Set<GameMode> gameModes = new HashSet<>();
        private final Set<String> tags = new HashSet<>();
        private final Set<String> teams = new HashSet<>();
        private BlockPos workPos;
        private String workDim;
        private final Map<UUID, Boolean> playerList = new HashMap<>();
        private final Map<UUID, String> playerNames = new HashMap<>();
        private final Map<String, Boolean> nameOnlyList = new HashMap<>();
        private final Map<String, UUID> nameToUuid = new HashMap<>();
        private boolean ignoreOwner;

        public Builder filterMode(FilterMode mode) {
            this.filterMode = mode;
            return this;
        }

        public Builder addGameMode(GameMode mode) {
            this.gameModes.add(mode);
            return this;
        }

        public Builder addTag(String tag) {
            this.tags.add(tag);
            return this;
        }

        public Builder addTeam(String team) {
            this.teams.add(team);
            return this;
        }

        public Builder workPos(BlockPos pos) {
            this.workPos = pos;
            return this;
        }

        public Builder workDim(String dim) {
            this.workDim = dim;
            return this;
        }

        public Builder ignoreOwner(boolean ignore) {
            this.ignoreOwner = ignore;
            return this;
        }

        /**
         * 添加有 UUID 的玩家
         */
        public Builder addPlayer(UUID uuid, String name, boolean whitelisted) {
            this.playerList.put(uuid, whitelisted);
            this.playerNames.put(uuid, name);
            this.nameToUuid.put(name.toLowerCase(), uuid);
            return this;
        }

        public Builder addWhitelist(UUID uuid, String name) {
            return addPlayer(uuid, name, true);
        }

        public Builder addBlacklist(UUID uuid, String name) {
            return addPlayer(uuid, name, false);
        }

        /**
         * 添加仅有名字的玩家（无 UUID）
         */
        public Builder addNameOnly(String name, boolean whitelisted) {
            this.nameOnlyList.put(name, whitelisted);
            return this;
        }

        public Builder addNameOnlyWhitelist(String name) {
            return addNameOnly(name, true);
        }

        public Builder addNameOnlyBlacklist(String name) {
            return addNameOnly(name, false);
        }

        public Builder removePlayer(UUID uuid) {
            this.playerList.remove(uuid);
            String name = this.playerNames.remove(uuid);
            if (name != null) {
                this.nameToUuid.remove(name.toLowerCase());
            }
            return this;
        }

        public Builder removeNameOnly(String name) {
            this.nameOnlyList.remove(name);
            return this;
        }

        public FilterTaskData build() {
            // 自动建立 nameToUuid 映射
            for (Map.Entry<UUID, String> entry : playerNames.entrySet()) {
                nameToUuid.put(entry.getValue().toLowerCase(), entry.getKey());
            }

            return new FilterTaskData(
                    filterMode,
                    Collections.unmodifiableSet(gameModes),
                    Collections.unmodifiableSet(tags),
                    Collections.unmodifiableSet(teams),
                    workPos,
                    workDim,
                    Collections.unmodifiableMap(playerList),
                    Collections.unmodifiableMap(playerNames),
                    Collections.unmodifiableMap(nameOnlyList),
                    Collections.unmodifiableMap(nameToUuid),
                    ignoreOwner

            );
        }
    }

    @Contract(" -> new")
    public static @NotNull Builder builder() {
        return new Builder();
    }

    public enum FilterMode {
        WHITELIST("whitelist"),  // 白名单模式：只有符合条件的才允许
        BLACKLIST("blacklist"),  // 黑名单模式：符合条件的被禁止
        IDLE("idle"),            // 待机模式：不进行任务
        ;

        public static final Codec<FilterMode> CODEC =
                Codec.STRING.xmap(FilterMode::fromName, FilterMode::getName);

        private final String name;

        FilterMode(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public static FilterMode fromName(String name) {
            for (FilterMode mode : values()) {
                if (mode.name.equals(name)) {
                    return mode;
                }
            }
            return IDLE; // 默认待机模式
        }
    }

    public enum GameMode {
        SURVIVAL("survival"),
        CREATIVE("creative"),
        ADVENTURE("adventure"),
        SPECTATOR("spectator");

        public static final Codec<GameMode> CODEC =
                Codec.STRING.xmap(GameMode::fromName, GameMode::getName);

        private final String name;

        GameMode(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public static GameMode fromName(String name) {
            for (GameMode gm : values()) {
                if (gm.name.equals(name)) return gm;
            }
            return SURVIVAL;
        }
    }
    public enum FilterType {
        TAG("tag"),
        TEAM("team"),
        WHITELIST("whitelist"),
        BLACKLIST("blacklist");

        private final String name;

        FilterType(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public static FilterType fromName(String name) {
            for (FilterType type : values()) {
                if (type.name.equals(name)) {
                    return type;
                }
            }
            return TAG;
        }
    }
}
