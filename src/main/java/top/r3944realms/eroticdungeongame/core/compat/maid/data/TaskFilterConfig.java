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

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.content.item.FilterItem;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 任务过滤器配置 */
public final class TaskFilterConfig {
    private static final String NBT_KEY = "EDG_TaskFilter";

    public FilterTaskData.FilterMode filterMode = FilterTaskData.FilterMode.WHITELIST;
    public Set<FilterTaskData.GameMode> gameModes = new HashSet<>();
    public List<String> tags = new ArrayList<>();
    public List<String> teams = new ArrayList<>();
    @Nullable
    public BlockPos workPos;
    @Nullable public String workDim;
    public List<String> whitelist = new ArrayList<>();
    public List<String> blacklist = new ArrayList<>();

    public boolean hasValidConfig() {
        return workPos != null;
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
}
