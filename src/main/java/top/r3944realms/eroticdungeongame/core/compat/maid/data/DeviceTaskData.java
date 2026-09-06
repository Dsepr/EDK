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

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * 设备任务辅助数据 - 独立于 FilterTaskData
 * 包含设备列表和玩家列表，供任务间传递
 */
public record DeviceTaskData(
        @Nullable List<BlockPos> devicePositions,
        @Nullable List<UUID> playerUUIDs,
        boolean isLocked,
        int bindAttempts,
        long deviceFindTime,
        int currentDeviceIndex,
        int currentPlayerIndex
) {

    public static final Codec<DeviceTaskData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BlockPos.CODEC.listOf().optionalFieldOf("devicePositions").forGetter(d ->
                            Optional.ofNullable(d.devicePositions)),
                    Codec.STRING.listOf().optionalFieldOf("playerUUIDs").forGetter(d ->
                            Optional.ofNullable(d.playerUUIDs).map(list -> list.stream().map(UUID::toString).toList())),
                    Codec.BOOL.optionalFieldOf("isLocked", false).forGetter(d -> d.isLocked),
                    Codec.INT.optionalFieldOf("bindAttempts", 0).forGetter(d -> d.bindAttempts),
                    Codec.LONG.optionalFieldOf("deviceFindTime", 0L).forGetter(d -> d.deviceFindTime),
                    Codec.INT.optionalFieldOf("currentDeviceIndex", 0).forGetter(d -> d.currentDeviceIndex),
                    Codec.INT.optionalFieldOf("currentPlayerIndex", 0).forGetter(d -> d.currentPlayerIndex)
            ).apply(instance, (devicePosOpt, playerUUIDsOpt, isLocked, bindAttempts, deviceFindTime,
                               currentDeviceIndex, currentPlayerIndex) ->
                    new DeviceTaskData(
                            devicePosOpt.orElse(null),
                            playerUUIDsOpt.map(list -> list.stream().map(UUID::fromString).toList()).orElse(null),
                            isLocked,
                            bindAttempts,
                            deviceFindTime,
                            currentDeviceIndex,
                            currentPlayerIndex
                    )
            )
    );

    public DeviceTaskData() {
        this(null, null, false, 0, 0, 0, 0);
    }

    public DeviceTaskData(@Nullable List<BlockPos> devicePositions, @Nullable List<UUID> playerUUIDs) {
        this(devicePositions, playerUUIDs, false, 0, System.currentTimeMillis(), 0, 0);
    }

    // ===== With 方法 =====

    @Contract("_ -> new")
    public @NotNull DeviceTaskData withDevicePositions(@Nullable List<BlockPos> positions) {
        return new DeviceTaskData(positions, this.playerUUIDs, this.isLocked, this.bindAttempts,
                System.currentTimeMillis(), 0, 0);
    }

    @Contract("_ -> new")
    public @NotNull DeviceTaskData withPlayerUUIDs(@Nullable List<UUID> uuids) {
        return new DeviceTaskData(this.devicePositions, uuids, this.isLocked, this.bindAttempts,
                this.deviceFindTime, this.currentDeviceIndex, this.currentPlayerIndex);
    }

    @Contract("_ -> new")
    public @NotNull DeviceTaskData withLocked(boolean locked) {
        return new DeviceTaskData(this.devicePositions, this.playerUUIDs, locked, this.bindAttempts,
                this.deviceFindTime, this.currentDeviceIndex, this.currentPlayerIndex);
    }

    @Contract(" -> new")
    public @NotNull DeviceTaskData withIncrementedAttempts() {
        return new DeviceTaskData(this.devicePositions, this.playerUUIDs, this.isLocked,
                this.bindAttempts + 1, this.deviceFindTime, this.currentDeviceIndex, this.currentPlayerIndex);
    }

    @Contract(" -> new")
    public @NotNull DeviceTaskData withResetAttempts() {
        return new DeviceTaskData(this.devicePositions, this.playerUUIDs, this.isLocked,
                0, this.deviceFindTime, this.currentDeviceIndex, this.currentPlayerIndex);
    }

    @Contract(" -> new")
    public @NotNull DeviceTaskData withNextDevice() {
        return new DeviceTaskData(this.devicePositions, this.playerUUIDs, this.isLocked,
                this.bindAttempts, this.deviceFindTime, this.currentDeviceIndex + 1, this.currentPlayerIndex);
    }

    @Contract(" -> new")
    public @NotNull DeviceTaskData withNextPlayer() {
        return new DeviceTaskData(this.devicePositions, this.playerUUIDs, this.isLocked,
                this.bindAttempts, this.deviceFindTime, this.currentDeviceIndex, this.currentPlayerIndex + 1);
    }

    @Contract(" -> new")
    public @NotNull DeviceTaskData withIncrementBoth() {
        return new DeviceTaskData(this.devicePositions, this.playerUUIDs, this.isLocked,
                this.bindAttempts, this.deviceFindTime, this.currentDeviceIndex + 1, this.currentPlayerIndex + 1);
    }

    @Contract("_ -> new")
    public @NotNull DeviceTaskData withDeviceIndex(int index) {
        return new DeviceTaskData(this.devicePositions, this.playerUUIDs, this.isLocked,
                this.bindAttempts, this.deviceFindTime, index, this.currentPlayerIndex);
    }

    @Contract("_ -> new")
    public @NotNull DeviceTaskData withPlayerIndex(int index) {
        return new DeviceTaskData(this.devicePositions, this.playerUUIDs, this.isLocked,
                this.bindAttempts, this.deviceFindTime, this.currentDeviceIndex, index);
    }

    // ===== 查询方法 =====

    public boolean hasValidDevice() {
        return devicePositions != null && !devicePositions.isEmpty();
    }

    public boolean hasValidPlayers() {
        return playerUUIDs != null && !playerUUIDs.isEmpty();
    }

    public boolean hasMoreDevices() {
        return devicePositions != null && currentDeviceIndex < devicePositions.size();
    }

    public boolean hasMorePlayers() {
        return playerUUIDs != null && currentPlayerIndex < playerUUIDs.size();
    }

    public boolean hasMoreWork() {
        return hasMoreDevices() && hasMorePlayers();
    }

    @Nullable
    public BlockPos getCurrentDevice() {
        if (devicePositions == null || currentDeviceIndex >= devicePositions.size()) {
            return null;
        }
        return devicePositions.get(currentDeviceIndex);
    }

    @Nullable
    public UUID getCurrentPlayer() {
        if (playerUUIDs == null || currentPlayerIndex >= playerUUIDs.size()) {
            return null;
        }
        return playerUUIDs.get(currentPlayerIndex);
    }

    public int getTotalDeviceCount() {
        return devicePositions == null ? 0 : devicePositions.size();
    }

    public int getTotalPlayerCount() {
        return playerUUIDs == null ? 0 : playerUUIDs.size();
    }

    public int getRemainingDeviceCount() {
        return devicePositions == null ? 0 : devicePositions.size() - currentDeviceIndex;
    }

    public int getRemainingPlayerCount() {
        return playerUUIDs == null ? 0 : playerUUIDs.size() - currentPlayerIndex;
    }

    public boolean isExpired(long timeoutMs) {
        return System.currentTimeMillis() - deviceFindTime > timeoutMs;
    }

    public boolean shouldRetry(int maxAttempts) {
        return bindAttempts < maxAttempts;
    }

    public boolean isComplete() {
        return !hasMoreDevices() || !hasMorePlayers();
    }

    // ===== 序列化 =====

    public CompoundTag serialize() {
        return (CompoundTag) CODEC.encodeStart(NbtOps.INSTANCE, this)
                .result()
                .orElse(new CompoundTag());
    }

    public static DeviceTaskData deserialize(CompoundTag tag) {
        return CODEC.decode(NbtOps.INSTANCE, tag)
                .result()
                .map(Pair::getFirst)
                .orElse(new DeviceTaskData());
    }

    @Override
    public @NotNull String toString() {
        return String.format("DeviceTaskData{devices=%d, players=%d, locked=%s, attempts=%d, " +
                        "deviceIdx=%d, playerIdx=%d}",
                getTotalDeviceCount(), getTotalPlayerCount(), isLocked, bindAttempts,
                currentDeviceIndex, currentPlayerIndex);
    }
}