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

package top.r3944realms.eroticdungeongame.core.compat.maid.barin;

import com.github.tartaricacid.touhoulittlemaid.entity.ai.brain.task.MaidCheckRateTask;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.api.EroticDungeonGameApi;
import top.r3944realms.eroticdungeongame.content.block.blockentity.BaseSeatBlockEntity;
import top.r3944realms.eroticdungeongame.core.compat.maid.LittleMaid;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.DeviceTaskData;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.FilterTaskData;
import top.r3944realms.eroticdungeongame.core.compat.maid.extra.ChatBabbles;
import top.r3944realms.lib39.util.IUniPosOwner;
import top.r3944realms.superleadrope.api.SuperLeadRopeApi;
import top.r3944realms.superleadrope.core.register.SLPItems;

import java.util.*;
import java.util.function.BiPredicate;

/**
 * 任务阶段1：扫描工作点附近的所有可用设备和符合条件的玩家
 * 不执行任何操作，只汇总数据到 DeviceTaskData
 */
public class FindPlayerAndDeviceNearWorkPos extends MaidCheckRateTask implements IUniPosOwner {

    private static final int MAX_DELAY_TIME = 10;
    private static final int SCAN_RADIUS = 20;
    private static final int WORK_AREA_RADIUS = 15;

    // 设备扫描配置
    private static final int DEVICE_SEARCH_RADIUS = 15;
    private static final int DEVICE_SEARCH_COOLDOWN = 100;
    private static final int MAX_RETRY_ATTEMPTS = 12;
    private static final int SEARCH_RADIUS_INCREMENT = 5;

    // 状态变量
    private int searchCooldown = 0;
    private int deviceSearchCooldown = 0;
    private int retryAttempts = 0;
    private int currentSearchRadius = DEVICE_SEARCH_RADIUS;
    private FilterTaskData currentConfig = null;
    private int returnToWorkPosTimer = 0;
    private boolean hasDataCollected = false;

    public FindPlayerAndDeviceNearWorkPos() {
        super(ImmutableMap.of());
        this.setMaxCheckRate(MAX_DELAY_TIME);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, @NotNull EntityMaid maid) {
        //  只做检查，不修改任何数据
        if (!super.checkExtraStartConditions(level, maid)) {
            return false;
        }

        if (maid.getScheduleDetail() != Activity.WORK) {
            return false;
        }

        FilterTaskData config = maid.getData(LittleMaid.FILTER_DATA_KEY);
        if (config == null || !config.hasValidConfig()) {
            return false;
        }

        // 检查拴绳
        if (!maid.getItemInHand(InteractionHand.MAIN_HAND).is(SLPItems.SUPER_LEAD_ROPE.get())) {
            handleItem(maid);
        }

        if (!maid.getItemInHand(InteractionHand.MAIN_HAND).is(SLPItems.SUPER_LEAD_ROPE.get())) {
            return false;
        }

        if (!maid.canBrainMoving()) {
            return false;
        }

        // 检查是否已经完成数据收集
        DeviceTaskData existingData = maid.getData(LittleMaid.DEVICE_TASK_DATA_KEY);
        if (existingData != null && existingData.hasValidDevice() && existingData.hasValidPlayers()) {
            //  如果有数据且还有未完成的工作，跳过扫描
            if (existingData.hasMoreWork()) {
                hasDataCollected = true;
                return false; // 正在处理中，不扫描
            }
            // 如果数据已全部处理完成（没有更多工作），清除数据让后续重新扫描
            if (existingData.isComplete()) {
                maid.setData(LittleMaid.DEVICE_TASK_DATA_KEY, new DeviceTaskData());
                hasDataCollected = false;
                // 继续执行扫描
            }
        }


        // 设备查找冷却
        if (deviceSearchCooldown > 0) {
            deviceSearchCooldown--;
            return false;
        }

        currentConfig = config;

        // 设置工作点
        maid.setHomeModeEnable(true);
        if (currentConfig.workPos() != null) {
            maid.getSchedulePos().setHomeModeEnable(maid, currentConfig.workPos());
        }

        // 检查是否在工作区域内
        BlockPos wp = currentConfig.workPos();
        double distanceToWorkPos = Math.sqrt(maid.distanceToSqr(wp.getX(), wp.getY(), wp.getZ()));
        if (distanceToWorkPos > WORK_AREA_RADIUS) {
            if (returnToWorkPosTimer <= 0) {
                maid.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
                BehaviorUtils.setWalkAndLookTargetMemories(maid,
                        new BlockPosTracker(wp), 1.0f, 2);
                returnToWorkPosTimer = 20;
            } else {
                returnToWorkPosTimer--;
            }
            return false;
        }

        returnToWorkPosTimer = 0;

        if (searchCooldown > 0) {
            searchCooldown--;
            return false;
        }

        return true;
    }

    public static void handleItem(@NotNull EntityMaid maid) {
        for (int slot = 0; slot < maid.getAvailableInv(false).getSlots(); slot++) {
            ItemStack stackInSlot = maid.getAvailableInv(false).getStackInSlot(slot);
            if (stackInSlot.getItem() == SLPItems.SUPER_LEAD_ROPE.get()) {
                ItemStack mainHandItem = maid.getMainHandItem();
                if (mainHandItem.isEmpty()) {
                    maid.setItemInHand(InteractionHand.MAIN_HAND, stackInSlot.copy());
                    maid.getAvailableInv(false).setStackInSlot(slot, ItemStack.EMPTY);
                } else {
                    maid.setItemInHand(InteractionHand.MAIN_HAND, stackInSlot.copy());
                    maid.getAvailableInv(false).setStackInSlot(slot, mainHandItem.copy());
                }
            }
        }
    }

    @Override
    protected void start(@NotNull ServerLevel level, @NotNull EntityMaid maid, long gameTime) {
        searchCooldown = 20;

        if (currentConfig == null || !currentConfig.hasValidConfig()) {
            //  停止任务，下次重新尝试
            hasDataCollected = true;  // 标记完成，让 canStillUse 返回 false
            maid.setData(LittleMaid.DEVICE_TASK_DATA_KEY, new DeviceTaskData());
            return;
        }

        // 如果已有数据，不再重复收集
        DeviceTaskData existingData = maid.getData(LittleMaid.DEVICE_TASK_DATA_KEY);
        if (existingData != null && existingData.hasValidDevice() && existingData.hasValidPlayers()) {
            hasDataCollected = true;
            return;
        }

        // 重试次数过多，放弃
        if (retryAttempts >= MAX_RETRY_ATTEMPTS) {
            retryAttempts = 0;
            currentSearchRadius = DEVICE_SEARCH_RADIUS;
            maid.getChatBubbleManager().addChatBubble(
                    ChatBabbles.createTextChatBubbleData(20,
                            ChatBabbles.getRandomBabbleComponent("device_search_giveup", maid))
            );
            hasDataCollected = true;  //  标记完成
            return;
        }

        // ===== 收集设备列表 =====
        int searchRadius = currentSearchRadius + (retryAttempts * SEARCH_RADIUS_INCREMENT);
        List<BlockPos> devices = scanDevices(level, maid, currentConfig.workPos(), searchRadius);

        if (devices.isEmpty()) {
            retryAttempts++;
            deviceSearchCooldown = DEVICE_SEARCH_COOLDOWN;
            maid.getChatBubbleManager().addChatBubble(
                    ChatBabbles.createTextChatBubbleData(20,
                            ChatBabbles.getRandomBabbleComponent("no_device_retry", maid))
            );
            //  让任务停止，下次重新调度
            // 注意：不设置 hasDataCollected = true，让 canStillUse 根据条件判断
            // 但当前 canStillUse 会检查 deviceSearchCooldown > 0 返回 false
            return;
        }

        // ===== 收集玩家列表 =====
        List<UUID> players = scanPlayers(level, maid, currentConfig.workPos(), this::filterPlayer);

        if (players.isEmpty()) {
            maid.getChatBubbleManager().addChatBubble(
                    ChatBabbles.createTextChatBubbleData(20,
                            ChatBabbles.getRandomBabbleComponent("idle", maid))
            );
            //  没有玩家，暂时停止，下次再试
            // canStillUse 中 deviceSearchCooldown 为 0，会继续运行
            // 但为了避免卡住，设置一个短冷却
            deviceSearchCooldown = 20;  // 1秒后重试
            return;
        }

        // ===== 保存数据到 DeviceTaskData =====
        DeviceTaskData deviceData = new DeviceTaskData(devices, players);
        maid.setData(LittleMaid.DEVICE_TASK_DATA_KEY, deviceData);

        hasDataCollected = true;
        retryAttempts = 0;
        currentSearchRadius = DEVICE_SEARCH_RADIUS;

        maid.getChatBubbleManager().addChatBubble(
                ChatBabbles.createTextChatBubbleData(20,
                        ChatBabbles.getRandomBabbleComponent("found_device", maid))
        );
    }

    private boolean filterPlayer(EntityMaid maid, ServerPlayer player) {
        if (EroticDungeonGameApi.isInDevice(player)) return false;
        if (currentConfig == null) return false;
        return currentConfig.toMutable().matches(maid, player);
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, @NotNull EntityMaid maid, long gameTime) {
        //  数据收集完成后立即结束
        if (hasDataCollected) {
            return false;  // 任务结束，让出控制权
        }

        // 如果设备查找冷却中，也结束任务
        if (deviceSearchCooldown > 0) {
            return false;
        }

        // 如果达到最大重试次数，结束任务
        if (retryAttempts >= MAX_RETRY_ATTEMPTS) {
            return false;
        }

        // 其他情况继续运行
        return true;
    }

    @Override
    protected void tick(@NotNull ServerLevel level, @NotNull EntityMaid maid, long gameTime) {
        // 数据收集在 start 中完成，tick 中不做额外操作
    }

    @Override
    protected void stop(@NotNull ServerLevel level, @NotNull EntityMaid maid, long gameTime) {
        //  stop 中只做清理，不修改核心数据
        maid.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);

        // 如果数据收集完成，保留 DeviceTaskData
        if (!hasDataCollected) {
            maid.setData(LittleMaid.DEVICE_TASK_DATA_KEY, new DeviceTaskData());
        }

        currentConfig = null;
    }

    // ==================== 扫描方法 ====================

    /**
     * 扫描工作点附近的所有可用设备
     * 使用 IUniPosOwner.canLock 检查设备是否可用
     */
    private @NotNull List<BlockPos> scanDevices(
            @NotNull ServerLevel level,
            EntityMaid maid,
            BlockPos workPos,
            int searchRadius) {

        if (workPos == null) {
            return Collections.emptyList();
        }

        BlockPos searchCenter = workPos;
        if (maid.distanceToSqr(workPos.getCenter()) > 100) {
            searchCenter = maid.blockPosition();
        }

        final int finalSearchRadius = Math.min(searchRadius, 50);
        final BlockPos finalSearchCenter = searchCenter;

        List<BlockPos> result = new ArrayList<>();

        BlockPos.betweenClosedStream(
                        new BlockPos(finalSearchCenter.getX() - finalSearchRadius,
                                finalSearchCenter.getY() - finalSearchRadius,
                                finalSearchCenter.getZ() - finalSearchRadius),
                        new BlockPos(finalSearchCenter.getX() + finalSearchRadius,
                                finalSearchCenter.getY() + finalSearchRadius,
                                finalSearchCenter.getZ() + finalSearchRadius)
                ).map(BlockPos::immutable)
                .forEach(pos -> {
                    if (isValidDevice(level, pos) && canLock(level, pos)) {
                        result.add(pos);
                    }
                });

        // 按距离工作点排序
        result.sort(Comparator.comparingDouble(pos -> pos.distSqr(workPos)));

        return result;
    }

    /**
     * 扫描工作点附近所有符合条件的玩家
     */
    private @NotNull List<UUID> scanPlayers(
            @NotNull ServerLevel level,
            EntityMaid maid,
            BlockPos workPos,
            BiPredicate<EntityMaid, ServerPlayer> filter) {

        if (workPos == null) {
            return Collections.emptyList();
        }

        AABB searchArea = new AABB(workPos).inflate(SCAN_RADIUS);

        List<ServerPlayer> players = level.getEntitiesOfClass(
                ServerPlayer.class,
                searchArea,
                player -> player.isAlive() && !player.isSpectator()
        );

        return players.stream()
                .filter(player -> filter.test(maid, player))
                .map(Player::getUUID)
                .toList();
    }

    private boolean isValidDevice(@NotNull ServerLevel level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof BaseSeatBlockEntity seatBe)) {
            return false;
        }
        return seatBe.getBoundPlayerUUID() == null;
    }

    protected boolean timedOut(long gameTime) {
        return false;
    }
}