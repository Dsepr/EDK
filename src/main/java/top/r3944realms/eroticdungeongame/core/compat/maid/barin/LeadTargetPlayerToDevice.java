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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.api.EroticDungeonGameApi;
import top.r3944realms.eroticdungeongame.content.block.blockentity.BaseSeatBlockEntity;
import top.r3944realms.eroticdungeongame.content.util.FurnitureHelper;
import top.r3944realms.eroticdungeongame.core.compat.maid.LittleMaid;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.DeviceTaskData;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.FilterTaskData;
import top.r3944realms.eroticdungeongame.core.compat.maid.extra.ChatBabbles;
import top.r3944realms.lib39.util.IUniPosOwner;
import top.r3944realms.superleadrope.api.SuperLeadRopeApi;
import top.r3944realms.superleadrope.api.type.util.ILeashHelper;
import top.r3944realms.superleadrope.core.register.SLPItems;
import top.r3944realms.superleadrope.core.register.SLPSoundEvents;

import java.util.UUID;

/**
 * 任务阶段2：从 DeviceTaskData 读取设备列表和玩家列表，
 * 逐个引导玩家到设备并绑定
 */
public class LeadTargetPlayerToDevice extends MaidCheckRateTask implements IUniPosOwner {

    private static final int MAX_DELAY_TIME = 10;
    private static final int BIND_RADIUS = 2;
    private static final int MAX_BIND_ATTEMPTS = 400;
    public static final float LEASH_DISTANCE = 2.0F;
    private int costToFinishUseDevice = 0;
    private FilterTaskData taskData = null;
    private BlockPos currentDevicePos = null;
    private UUID currentPlayerUUID = null;

    // 是否已开始处理
    private boolean isProcessing = false;

    public LeadTargetPlayerToDevice() {
        super(ImmutableMap.of());
        this.setMaxCheckRate(MAX_DELAY_TIME);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, @NotNull EntityMaid maid) {
        //  只做检查，不修改数据
        if (!super.checkExtraStartConditions(level, maid)) {
            return false;
        }

        if (maid.getScheduleDetail() != Activity.WORK) {
            return false;
        }

        if (!maid.canBrainMoving()) {
            return false;
        }

        taskData = maid.getData(LittleMaid.FILTER_DATA_KEY);
        if (taskData == null || taskData.workPos() == null) {
            return false;
        }

        // 检查是否有数据
        DeviceTaskData deviceData = maid.getData(LittleMaid.DEVICE_TASK_DATA_KEY);
        if (deviceData == null || !deviceData.hasValidDevice() || !deviceData.hasValidPlayers()) {
            return false;
        }

        // 检查是否还有更多设备/玩家需要处理
        return deviceData.hasMoreDevices() && deviceData.hasMorePlayers();
    }

    @Override
    protected void start(@NotNull ServerLevel level, @NotNull EntityMaid maid, long gameTime) {
        //  start 中开始处理下一个绑定
        DeviceTaskData deviceData = maid.getData(LittleMaid.DEVICE_TASK_DATA_KEY);
        if (deviceData == null) return;

        // 获取当前要处理的设备和玩家
        BlockPos targetDevice = deviceData.getCurrentDevice();
        UUID targetPlayer = deviceData.getCurrentPlayer();

        if (targetDevice == null || targetPlayer == null) {
            // 没有更多可处理的，标记完成
            maid.setData(LittleMaid.DEVICE_TASK_DATA_KEY, new DeviceTaskData());
            return;
        }

        // 验证设备是否仍然有效
        if (isInvalidSeatBlockEntity(level.getBlockEntity(targetDevice)) || !canLock(level, targetDevice)) {
            // 设备失效，跳过该设备
            DeviceTaskData updated = deviceData.withNextDevice();
            maid.setData(LittleMaid.DEVICE_TASK_DATA_KEY, updated);
            // 递归处理下一个
            start(level, maid, gameTime);
            return;
        }

        // 检查玩家是否仍然可绑定
        Player player = level.getPlayerByUUID(targetPlayer);
        if (player == null || !player.isAlive() ||
                SuperLeadRopeApi.getLeashHelper().getLeashedHelper(player).isLeashed() ||
                EroticDungeonGameApi.isInDevice(player)) {
            // 玩家不可用，跳过该玩家
            DeviceTaskData updated = deviceData.withNextPlayer();
            maid.setData(LittleMaid.DEVICE_TASK_DATA_KEY, updated);
            start(level, maid, gameTime);
            return;
        }

        //  锁定设备
        if (!tryLock(level, targetDevice)) {
            // 设备被占用，跳过
            DeviceTaskData updated = deviceData.withNextDevice();
            maid.setData(LittleMaid.DEVICE_TASK_DATA_KEY, updated);
            start(level, maid, gameTime);
            return;
        }

        // 保存当前处理的目标
        this.currentDevicePos = targetDevice;
        this.currentPlayerUUID = targetPlayer;
        this.isProcessing = true;

        // 更新数据状态为已锁定
        DeviceTaskData lockedData = deviceData.withLocked(true);
        maid.setData(LittleMaid.DEVICE_TASK_DATA_KEY, lockedData);

        // 引导玩家到设备
        maid.getChatBubbleManager().addChatBubble(
                ChatBabbles.createTextChatBubbleData(20,
                        ChatBabbles.getRandomBabbleComponent("capture", maid))
        );

        maid.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);

        // 获取玩家实体用于路径寻找
        Player targetPlayerEntity = level.getPlayerByUUID(currentPlayerUUID);
        if (targetPlayerEntity != null) {
            BehaviorUtils.setWalkAndLookTargetMemories(maid, targetPlayerEntity, 0.6f, 2);
        }

        costToFinishUseDevice = MAX_BIND_ATTEMPTS;
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, @NotNull EntityMaid entity, long gameTime) {
        if (!isProcessing) return false;
        if (currentDevicePos == null || currentPlayerUUID == null) return false;

        DeviceTaskData deviceData = entity.getData(LittleMaid.DEVICE_TASK_DATA_KEY);
        if (deviceData == null || !deviceData.isLocked()) return false;

        return taskData != null && taskData.workPos() != null;
    }

    @Override
    protected void tick(@NotNull ServerLevel level, @NotNull EntityMaid maid, long gameTime) {
        if (!isProcessing || currentDevicePos == null || currentPlayerUUID == null) {
            return;
        }

        Player player = level.getPlayerByUUID(currentPlayerUUID);
        if (player == null || !player.isAlive()) {
            finishCurrent(level, maid);
            return;
        }

        // 验证设备是否仍然有效
        if (maid.tickCount % 20 == 0) {
            if (isInvalidSeatBlockEntity(level.getBlockEntity(currentDevicePos))) {
                unLock(level, currentDevicePos);
                finishCurrent(level, maid);
                return;
            }
        }

        //  检查玩家是否已被拴住
        boolean isLeashed = SuperLeadRopeApi.getLeashHelper().getLeashedHelper(player).isLeashed();

        //  如果没有拴住，尝试靠近拴绳
        if (!isLeashed) {
            if (maid.distanceToSqr(player) < LEASH_DISTANCE * LEASH_DISTANCE) {
                // 足够近，尝试拴绳
                ILeashHelper.ILeashed leashedHelper = SuperLeadRopeApi.getLeashHelper().getLeashedHelper(player);

                if (!maid.getItemInHand(InteractionHand.MAIN_HAND).is(SLPItems.SUPER_LEAD_ROPE.get())) {
                    FindPlayerAndDeviceNearWorkPos.handleItem(maid);
                }

                if (maid.getItemInHand(InteractionHand.MAIN_HAND).is(SLPItems.SUPER_LEAD_ROPE.get())) {
                    boolean leashed = leashedHelper.attachLeash(maid, 2.0d, 1.0d, 200);
                    if (leashed) {
                        ItemStack itemInHand = maid.getItemInHand(InteractionHand.MAIN_HAND);
                        itemInHand.hurtAndBreak(1, maid, i -> {});
                        maid.playSound(SLPSoundEvents.LEAD_TIED.get());
                        maid.swing(InteractionHand.MAIN_HAND);
                        maid.getChatBubbleManager().addChatBubble(
                                ChatBabbles.createTextChatBubbleData(20,
                                        ChatBabbles.getRandomBabbleComponent("leashed_player", maid))
                        );
                    }
                }
            } else {
                // 靠近玩家
                BehaviorUtils.setWalkAndLookTargetMemories(maid, player, 0.6f, 2);
                return;
            }
        }

        //  已拴住，引导到设备
        if (costToFinishUseDevice > 0) {
            // 引导玩家走向设备
            if (maid.tickCount % 10 == 0) {
                BehaviorUtils.setWalkAndLookTargetMemories(maid, new BlockPosTracker(currentDevicePos), 0.6f, 2);
            }

            // 检查女仆是否到达设备附近
            if (maid.distanceToSqr(currentDevicePos.getCenter()) < BIND_RADIUS * BIND_RADIUS) {
                // 尝试绑定到设备
                BaseSeatBlockEntity seatBlockEntity = FurnitureHelper.getSeatBlockEntity(level, currentDevicePos);
                if (seatBlockEntity != null) {
                    ILeashHelper.IHolder holderHelper = SuperLeadRopeApi.getLeashHelper().getHolderHelper(maid);

                    //  从拴绳释放玩家并绑定到设备
                    if (holderHelper.unleashEntity(player)) {
                        seatBlockEntity.bindPlayerToSeat(level, currentDevicePos,
                                level.getBlockState(currentDevicePos), player);

                        unLock(level, currentDevicePos);

                        maid.getChatBubbleManager().addChatBubble(
                                ChatBabbles.createTextChatBubbleData(20,
                                        ChatBabbles.getRandomBabbleComponent("bind", maid))
                        );
                        maid.swing(InteractionHand.MAIN_HAND);

                        finishCurrent(level, maid);
                        return;
                    }
                }
            }

            costToFinishUseDevice--;
        } else {
            // 超时
            unLock(level, currentDevicePos);
            // 释放拴绳
            ILeashHelper.IHolder holderHelper = SuperLeadRopeApi.getLeashHelper().getHolderHelper(maid);
            holderHelper.unleashEntity(player);
            finishCurrent(level, maid);
        }
    }

    @Override
    protected void stop(@NotNull ServerLevel level, @NotNull EntityMaid maid, long gameTime) {
        // stop 中清理状态，但保留数据供后续使用
        maid.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        maid.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);

        if (!isProcessing) {
            // 如果没有正在处理的任务，检查是否还有数据
            DeviceTaskData deviceData = maid.getData(LittleMaid.DEVICE_TASK_DATA_KEY);
            if (deviceData != null && !deviceData.hasMoreDevices() && !deviceData.hasMorePlayers()) {
                // 所有设备已处理完成，清除数据
                maid.setData(LittleMaid.DEVICE_TASK_DATA_KEY, new DeviceTaskData());
            }
        }

        taskData = null;
    }

    /**
     * 完成当前绑定，进入下一个
     */
    private void finishCurrent(@NotNull ServerLevel level, @NotNull EntityMaid maid) {
        DeviceTaskData deviceData = maid.getData(LittleMaid.DEVICE_TASK_DATA_KEY);
        if (deviceData == null) {
            isProcessing = false;
            currentDevicePos = null;
            currentPlayerUUID = null;
            return;
        }

        // 检查是否还有更多工作
        if (deviceData.hasMoreWork()) {
            // 移动到下一个设备和玩家
            DeviceTaskData updated = deviceData
                    .withNextDevice()
                    .withNextPlayer()
                    .withLocked(false)
                    .withResetAttempts();

            maid.setData(LittleMaid.DEVICE_TASK_DATA_KEY, updated);

            maid.getChatBubbleManager().addChatBubble(
                    ChatBabbles.createTextChatBubbleData(20,
                            ChatBabbles.getRandomBabbleComponent("task_complete", maid))
            );
        } else {
            // 所有任务完成，清除数据
            maid.setData(LittleMaid.DEVICE_TASK_DATA_KEY, new DeviceTaskData());
            maid.getChatBubbleManager().addChatBubble(
                    ChatBabbles.createTextChatBubbleData(20,
                            ChatBabbles.getRandomBabbleComponent("task_complete", maid))
            );
        }

        isProcessing = false;
        currentDevicePos = null;
        currentPlayerUUID = null;
        costToFinishUseDevice = 0;
    }

    private boolean isInvalidSeatBlockEntity(BlockEntity be) {
        if (be == null) return true;
        if (be instanceof BaseSeatBlockEntity seatBe) {
            return seatBe.getBoundPlayerUUID() != null;
        }
        return true;
    }

    protected boolean timedOut(long gameTime) {
        return costToFinishUseDevice <= 0;
    }
}