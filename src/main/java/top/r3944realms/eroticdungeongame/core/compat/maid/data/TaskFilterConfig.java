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

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.content.item.FilterItem;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** 任务过滤器配置 */
public final class TaskFilterConfig {
    public FilterTaskData.FilterMode filterMode = FilterTaskData.FilterMode.WHITELIST;
    public Set<FilterTaskData.GameMode> gameModes = new HashSet<>();
    public List<String> tags = new ArrayList<>();
    public List<String> teams = new ArrayList<>();
    @Nullable public BlockPos workPos;
    @Nullable public String workDim;
    public boolean ignoreOwner;

    // UUID 玩家
    public final Map<UUID, Boolean> playerList = new ConcurrentHashMap<>();
    public final Map<UUID, String> playerNames = new ConcurrentHashMap<>();

    // 纯名字玩家（无 UUID）
    public final Map<String, Boolean> nameOnlyList = new ConcurrentHashMap<>();

    // 名字 -> UUID 映射（自动维护）
    public final Map<String, UUID> nameToUuid = new ConcurrentHashMap<>();

    // ========== 查询 ==========

    public boolean hasValidConfig() {
        return workPos != null;
    }

    public int getPlayerCount() {
        return playerList.size() + nameOnlyList.size();
    }

    public Optional<Boolean> getPlayerStatus(@Nullable UUID uuid, @Nullable String name) {
        if (uuid != null) {
            Boolean status = playerList.get(uuid);
            if (status != null) {
                return Optional.of(status);
            }
        }

        if (name != null && !name.isEmpty()) {
            // 检查映射
            UUID mapped = nameToUuid.get(name.toLowerCase());
            if (mapped != null) {
                Boolean status = playerList.get(mapped);
                if (status != null) {
                    return Optional.of(status);
                }
            }

            // 纯名字列表
            for (Map.Entry<String, Boolean> entry : nameOnlyList.entrySet()) {
                if (entry.getKey().equalsIgnoreCase(name)) {
                    return Optional.of(entry.getValue());
                }
            }
        }

        return Optional.empty();
    }

    public Optional<UUID> findPlayerByName(String name) {
        if (name == null || name.isEmpty()) {
            return Optional.empty();
        }

        // 查映射
        UUID cached = nameToUuid.get(name.toLowerCase());
        if (cached != null) {
            return Optional.of(cached);
        }

        // 查 UUID 列表
        for (Map.Entry<UUID, String> entry : playerNames.entrySet()) {
            if (entry.getValue().equalsIgnoreCase(name)) {
                nameToUuid.put(name.toLowerCase(), entry.getKey());
                return Optional.of(entry.getKey());
            }
        }

        return Optional.empty();
    }

    // ========== 修改 ==========

    /**
     * 添加有 UUID 的玩家
     */
    public void addPlayer(UUID uuid, String name, boolean whitelisted) {
        playerList.put(uuid, whitelisted);
        playerNames.put(uuid, name);
        nameToUuid.put(name.toLowerCase(), uuid);
        // 如果有同名的 nameOnly，自动升级移除
        nameOnlyList.remove(name);
        nameOnlyList.entrySet().removeIf(e -> e.getKey().equalsIgnoreCase(name));
    }

    public void addWhitelist(UUID uuid, String name) {
        addPlayer(uuid, name, true);
    }

    public void addBlacklist(UUID uuid, String name) {
        addPlayer(uuid, name, false);
    }

    /**
     * 添加仅有名字的玩家（无 UUID）
     */
    public void addNameOnly(@NotNull String name, boolean whitelisted) {
        // 检查是否已有 UUID 映射
        UUID existing = nameToUuid.get(name.toLowerCase());
        if (existing != null) {
            // 已存在，更新状态
            playerList.put(existing, whitelisted);
            return;
        }

        nameOnlyList.put(name, whitelisted);
    }

    public void addNameOnlyWhitelist(String name) {
        addNameOnly(name, true);
    }

    public void addNameOnlyBlacklist(String name) {
        addNameOnly(name, false);
    }

    public void removePlayer(UUID uuid) {
        String name = playerNames.remove(uuid);
        playerList.remove(uuid);
        if (name != null) {
            nameToUuid.remove(name.toLowerCase());
        }
    }

    public void removeNameOnly(String name) {
        nameOnlyList.remove(name);
    }

    public void updatePlayerName(UUID uuid, String newName) {
        if (playerNames.containsKey(uuid)) {
            String oldName = playerNames.get(uuid);
            if (oldName != null) {
                nameToUuid.remove(oldName.toLowerCase());
            }
            playerNames.put(uuid, newName);
            nameToUuid.put(newName.toLowerCase(), uuid);
        }
    }

    public void togglePlayerStatus(UUID uuid) {
        playerList.computeIfPresent(uuid, (k, v) -> !v);
    }

    public void toggleNameOnlyStatus(String name) {
        nameOnlyList.computeIfPresent(name, (k, v) -> !v);
    }

    /**
     * 尝试将纯名字玩家升级为有 UUID 的玩家
     * @return true 如果成功升级
     */
    public boolean upgradeNameToUuid(UUID uuid, String name) {
        if (uuid == null || name == null || name.isEmpty()) {
            return false;
        }

        if (playerList.containsKey(uuid)) {
            return false; // 已有 UUID
        }

        // 查找名字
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
            return false;
        }

        // 执行升级
        nameOnlyList.remove(matchedName);
        playerList.put(uuid, status);
        playerNames.put(uuid, name);
        nameToUuid.put(name.toLowerCase(), uuid);

        return true;
    }

    /**
     * 批量升级所有已知玩家
     */
    public void upgradeAllKnownPlayers(@NotNull Map<String, UUID> knownPlayers) {
        for (Map.Entry<String, UUID> entry : knownPlayers.entrySet()) {
            upgradeNameToUuid(entry.getValue(), entry.getKey());
        }
    }

    // ========== 匹配逻辑 ==========
    public boolean matches(@Nullable EntityMaid maid, @NotNull ServerPlayer player) {
        UUID uuid = player.getUUID();
        String name = player.getName().getString();
        // 检查是否忽略主人
        if (maid != null && ignoreOwner && Objects.equals(maid.getOwnerUUID(), uuid)) {
            return false;
        }

        // 1. 优先检查 UUID 列表
        Boolean status = playerList.get(uuid);
        if (status != null) {
            return status;
        }

        // 2. 检查名字映射
        UUID mapped = nameToUuid.get(name.toLowerCase());
        if (mapped != null) {
            status = playerList.get(mapped);
            if (status != null) {
                return status;
            }
        }

        // 3. 检查纯名字列表
        for (Map.Entry<String, Boolean> entry : nameOnlyList.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name)) {
                status = entry.getValue();
                // 自动升级！
                upgradeNameToUuid(uuid, name);
                return status;
            }
        }

        // 4. 不在名单中，走 filterMode 规则
        return switch (filterMode) {
            case WHITELIST -> {
                for (String tag : tags) {
                    if (!player.getTags().contains(tag)) yield false;
                }
                if (!teams.isEmpty() && (player.getTeam() == null || !teams.contains(player.getTeam().getName()))) {
                    yield false;
                }
                yield gameModes.isEmpty() || gameModes.contains(FilterItem.getPlayerGameMode(player));
            }
            case BLACKLIST -> {
                for (String tag : tags) {
                    if (player.getTags().contains(tag)) yield false;
                }
                if (player.getTeam() != null && teams.contains(player.getTeam().getName())) yield false;
                yield !gameModes.contains(FilterItem.getPlayerGameMode(player));
            }
            default -> false;
        };
    }

    public boolean matches(@NotNull ServerPlayer player) {
        return matches(null, player);
    }

    // ========== 转换 ==========

    @Contract(" -> new")
    public @NotNull FilterTaskData toImmutable() {
        return FilterTaskData.from(this);
    }

    public static @NotNull TaskFilterConfig from(@NotNull FilterTaskData data) {
        return data.toMutable();
    }

    public static @NotNull TaskFilterConfig from(@NotNull TaskFilterConfig data) {
        TaskFilterConfig ret = new TaskFilterConfig();
        ret.filterMode = data.filterMode;
        ret.gameModes.addAll(data.gameModes);
        ret.tags.addAll(data.tags);
        ret.teams.addAll(data.teams);
        ret.workPos = data.workPos;
        ret.workDim = data.workDim;
        ret.playerList.putAll(data.playerList);
        ret.playerNames.putAll(data.playerNames);
        ret.nameOnlyList.putAll(data.nameOnlyList);
        ret.nameToUuid.putAll(data.nameToUuid);
        ret.ignoreOwner = data.ignoreOwner;
        return ret;
    }
}