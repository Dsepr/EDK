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

package top.r3944realms.eroticdungeongame.content.entity.npc.ai.goal;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import top.r3944realms.eroticdungeongame.content.entity.npc.NPCServerPlayer;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.function.Predicate;

public class NPCFindTargetGoal extends Goal {
    private final NPCServerPlayer npc;
    private LivingEntity target;
    private final double searchRadius;
    private final int cooldown;
    private int cooldownTicks;

    // 目标过滤条件
    private Predicate<LivingEntity> targetFilter;

    // 优先级排序器
    private Comparator<LivingEntity> targetSorter;

    public NPCFindTargetGoal(NPCServerPlayer npc, double searchRadius, int cooldown) {
        this.npc = npc;
        this.searchRadius = searchRadius;
        this.cooldown = cooldown;
        this.setFlags(EnumSet.of(Flag.LOOK));

        // 默认过滤器：排除自己、死亡、创造模式玩家
        this.targetFilter = entity ->
                entity != npc &&
                        entity.isAlive() &&
                        entity instanceof Player player && !player.isCreative();

        // 默认排序：最近优先
        this.targetSorter = Comparator.comparingDouble(npc::distanceToSqr);
    }

    // 允许自定义过滤和排序
    public NPCFindTargetGoal withFilter(Predicate<LivingEntity> filter) {
        this.targetFilter = filter;
        return this;
    }

    public NPCFindTargetGoal withSorter(Comparator<LivingEntity> sorter) {
        this.targetSorter = sorter;
        return this;
    }

    @Override
    public boolean canUse() {
        if (npc.getTarget() != null) return false;
        if (cooldownTicks > 0) return false;

        // 寻找有效目标
        this.target = findNearestTarget();
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        // 继续条件：目标存在且存活，且没有更紧急的目标
        return target != null &&
                target.isAlive() &&
                npc.getTarget() == target &&
                !hasHigherPriorityTarget();
    }

    @Override
    public void start() {
        if (target != null) {
            npc.setTarget(target);
            cooldownTicks = cooldown;
        }
    }

    @Override
    public void stop() {
        // 不清除 target，让其他 Goal 决定是否保留
        cooldownTicks = cooldown;
    }

    @Override
    public void tick() {
        if (cooldownTicks > 0) {
            cooldownTicks--;
        }

        // 定期验证目标是否仍然有效
        if (npc.tickCount % 20 == 0 && target != null && !isValidTarget(target)) {
            npc.setTarget(null);
            target = null;
        }
    }

    private LivingEntity findNearestTarget() {
        return npc.level().getEntitiesOfClass(
                        LivingEntity.class,
                        npc.getBoundingBox().inflate(searchRadius),
                        this::isValidTarget
                ).stream()
                .min(targetSorter)
                .orElse(null);
    }

    private boolean isValidTarget(LivingEntity entity) {
        // 基础检查
        if (entity == npc) return false;
        if (!entity.isAlive()) return false;
        if (entity.isRemoved()) return false;

        // 视线检查（性能消耗较大）
        if (requiresLineOfSight() && !npc.hasLineOfSight(entity)) {
            return false;
        }

        // 应用过滤器
        return targetFilter.test(entity);
    }

    private boolean hasHigherPriorityTarget() {
        // 检查是否有更高优先级
        return npc.getLastHurtByMob() != null &&
                npc.getLastHurtByMob().isAlive() &&
                npc.distanceToSqr(npc.getLastHurtByMob()) < searchRadius * searchRadius;
    }

    private boolean requiresLineOfSight() {
        return true; // 可配置
    }

}
