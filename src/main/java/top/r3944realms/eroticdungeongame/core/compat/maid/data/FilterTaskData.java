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
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.content.item.FilterItem;

import java.util.*;

/** 通过 TaskDataKey 持久化+同步的过滤器数据 */
public record FilterTaskData(
        FilterMode filterMode,
        Set<GameMode> gameModes,
        Set<String> tags,
        Set<String> teams,
        @Nullable BlockPos workPos,
        @Nullable String workDim,
        Set<String> whitelist,
        Set<String> blacklist
) {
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

    public static final Codec<FilterTaskData> CODEC = RecordCodecBuilder.create(i -> i.group(
            FilterMode.CODEC.optionalFieldOf("filterMode", FilterMode.WHITELIST).forGetter(FilterTaskData::filterMode),
            GMS_CODEC.optionalFieldOf("gameModes", Set.of()).forGetter(FilterTaskData::gameModes),
            STR_SET.optionalFieldOf("tags", Set.of()).forGetter(FilterTaskData::tags),
            STR_SET.optionalFieldOf("teams", Set.of()).forGetter(FilterTaskData::teams),
            BP.optionalFieldOf("workPos").forGetter(d -> Optional.ofNullable(d.workPos)),
            Codec.STRING.optionalFieldOf("workDim").forGetter(d -> Optional.ofNullable(d.workDim)),
            STR_SET.optionalFieldOf("whitelist", Set.of()).forGetter(FilterTaskData::whitelist),
            STR_SET.optionalFieldOf("blacklist", Set.of()).forGetter(FilterTaskData::blacklist)
    ).apply(i, FilterTaskData::pack));

    public static FilterTaskData empty() {
        return new FilterTaskData(FilterMode.WHITELIST, Set.of(), Set.of(), Set.of(), null, null, Set.of(), Set.of());
    }

    public boolean hasValidConfig() { return workPos != null; }

    public TaskFilterConfig toMutable() {
        TaskFilterConfig c = new TaskFilterConfig();
        c.filterMode = filterMode; c.gameModes = new HashSet<>(gameModes);
        c.tags = new ArrayList<>(tags); c.teams = new ArrayList<>(teams);
        c.workPos = workPos; c.workDim = workDim;
        c.whitelist = new ArrayList<>(whitelist); c.blacklist = new ArrayList<>(blacklist);
        return c;
    }

    public static FilterTaskData from(TaskFilterConfig c) {
        return new FilterTaskData(c.filterMode, new HashSet<>(c.gameModes),
                new HashSet<>(c.tags), new HashSet<>(c.teams),
                c.workPos, c.workDim,
                new HashSet<>(c.whitelist), new HashSet<>(c.blacklist));
    }

    @SuppressWarnings("OptionalUsedAsFieldOrParameterType")
    private static FilterTaskData pack(FilterMode m, Set<GameMode> gm, Set<String> tags, Set<String> teams,
                                       Optional<BlockPos> wp, Optional<String> wd, Set<String> wl, Set<String> bl) {
        return new FilterTaskData(m, gm, tags, teams, wp.orElse(null), wd.orElse(null), wl, bl);
    }

    public enum FilterMode {
        WHITELIST("whitelist"),  // 白名单模式：只有符合条件的才允许
        BLACKLIST("blacklist");  // 黑名单模式：符合条件的被禁止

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
            return WHITELIST; // 默认白名单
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
    /** 检查玩家是否匹配过滤条件 */
    public boolean matches(@NotNull ServerPlayer player) {
        if (whitelist.contains(player.getUUID().toString())) return true;
        if (blacklist.contains(player.getUUID().toString())) return false;

        return switch (filterMode) {
            case WHITELIST -> {
                for (String tag : tags) if (!player.getTags().contains(tag)) yield false;
                if (!teams.isEmpty() && (player.getTeam() == null || !teams.contains(player.getTeam().getName())))
                    yield false;
                yield gameModes.isEmpty() || gameModes.contains(FilterItem.getPlayerGameMode(player));
            }
            case BLACKLIST -> {
                for (String tag : tags) if (player.getTags().contains(tag)) yield false;
                if (player.getTeam() != null && teams.contains(player.getTeam().getName())) yield false;
                yield !gameModes.contains(FilterItem.getPlayerGameMode(player));
            }
        };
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
