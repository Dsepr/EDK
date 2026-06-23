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

package top.r3944realms.eroticdungeongame.content.animation;

import io.zershyan.sccore.animation.AnimationApi;
import io.zershyan.sccore.animation.helper.AnimationHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.EroticDungeon;

import java.util.Objects;
import java.util.Optional;

/**
 * 动画接口 - 定义地牢设备动画的基本行为
 */
public interface IEDGAnimation {

    // ======================== 常量 ========================

    ResourceLocation DEVICE_LAYER = EroticDungeon.rl("device_layer");
    ResourceLocation EQUIP_LAYER = EroticDungeon.rl("equip_layer");

    int MIN_VARIANT = 1;
    int MAX_VARIANT = 99;
    int DEFAULT_VARIANT = 1;

    // ======================== 核心方法 ========================

    /**
     * 获取动画的基础 ID
     */
    ResourceLocation getBaseId();

    /**
     * 获取对应的方块类
     */
    Class<?> getBlockClass();

    // ======================== 默认方法 ========================

    /**
     * 获取默认动画 ID（后缀 01）
     */
    @NotNull
    default ResourceLocation getDefaultId() {
        return getBaseId().withSuffix(String.format("%02d", DEFAULT_VARIANT));
    }

    /**
     * 获取指定变体的动画 ID
     *
     * @param variant 变体编号 (1-99)
     * @return 格式化的动画 ID
     * @throws IllegalArgumentException 如果 variant 超出范围
     */
    @NotNull
    default ResourceLocation getVariantId(int variant) {
        validateVariant(variant);
        return getBaseId().withSuffix(String.format("%02d", variant));
    }

    /**
     * 验证变体编号是否有效
     */
    private void validateVariant(int variant) {
        if (variant < MIN_VARIANT || variant > MAX_VARIANT) {
            throw new IllegalArgumentException(
                    String.format("Variant must be between %d and %d, got: %d",
                            MIN_VARIANT, MAX_VARIANT, variant)
            );
        }
    }

    /**
     * 播放默认动画
     */
    default void play(Player player) {
        play(player, DEFAULT_VARIANT);
    }

    /**
     * 播放指定变体的动画
     */
    default void play(Player player, int variant) {
        if (player == null) return;

        ResourceLocation animationId = getVariantId(variant);
        AnimationApi.getHelper(player)
                .playAnimation(DEVICE_LAYER, animationId);
    }

    /**
     * 检查玩家是否正在播放此动画（默认变体）
     */
    default boolean isPlayingOn(Player player) {
        return isPlayingOn(player, DEFAULT_VARIANT);
    }

    /**
     * 检查玩家是否正在播放此动画的指定变体
     */
    default boolean isPlayingOn(Player player, int variant) {
        if (player == null) return false;

        ResourceLocation animationId = getVariantId(variant);
        ResourceLocation playing = Device.getPlayingAnimation(player);
        return Objects.equals(playing, animationId);
    }

    /**
     * 停止此动画在玩家身上的播放
     */
    default void stopOn(Player player) {
        Device.stop(player);
    }

    // ======================== 内部类 - 设备层 ========================

    /**
     * 设备层动画管理工具
     */
    final class Device {
        private Device() {} // 防止实例化

        /**
         * 获取玩家当前正在播放的设备层动画
         */
        @Nullable
        public static ResourceLocation getPlayingAnimation(Player player) {
            if (player == null) return null;
            return AnimationApi.getHelper(player)
                    .getAnimationPlaying(DEVICE_LAYER);
        }

        /**
         * 获取玩家当前正在播放的设备层动画（Optional 包装）
         */
        public static Optional<ResourceLocation> getPlayingAnimationOptional(Player player) {
            return Optional.ofNullable(getPlayingAnimation(player));
        }

        /**
         * 检查玩家是否正在播放指定的动画
         */
        public static boolean isPlaying(Player player, IEDGAnimation animation) {
            return isPlaying(player, animation, DEFAULT_VARIANT);
        }

        /**
         * 检查玩家是否正在播放指定变体的动画
         */
        public static boolean isPlaying(Player player, IEDGAnimation animation, int variant) {
            if (player == null || animation == null) return false;

            ResourceLocation expected = animation.getVariantId(variant);
            ResourceLocation actual = getPlayingAnimation(player);
            return Objects.equals(expected, actual);
        }

        /**
         * 停止玩家当前播放的设备层动画
         */
        public static void stop(Player player) {
            if (player == null) return;
            AnimationApi.getHelper(player)
                    .removeAnimation(DEVICE_LAYER);
        }

        /**
         * 刷新玩家的设备层动画（用于同步）
         */
        public static void refresh(ServerPlayer target) {
            if (target == null) return;

            AnimationHelper helper = AnimationApi.getHelper(target);
            ResourceLocation current = helper.getAnimationPlaying(DEVICE_LAYER);

            if (current != null) {
                helper.playAnimation(DEVICE_LAYER, current);
            }
        }

        /**
         * 强制在玩家身上播放动画（覆盖当前）
         */
        public static void forcePlay(Player player, IEDGAnimation animation) {
            forcePlay(player, animation, DEFAULT_VARIANT);
        }

        /**
         * 强制在玩家身上播放指定变体的动画
         */
        public static void forcePlay(Player player, IEDGAnimation animation, int variant) {
            if (player == null || animation == null) return;

            // 先停止当前动画
            stop(player);
            // 播放新动画
            animation.play(player, variant);
        }
    }

    // ======================== 内部类 - 装备层 ========================

    /**
     * 装备层动画管理工具
     */
    final class Equip {
        private Equip() {} // 防止实例化

        /**
         * 获取玩家当前正在播放的装备层动画
         */
        @Nullable
        public static ResourceLocation getPlayingAnimation(Player player) {
            if (player == null) return null;
            return AnimationApi.getHelper(player)
                    .getAnimationPlaying(EQUIP_LAYER);
        }

        /**
         * 获取玩家当前正在播放的装备层动画（Optional 包装）
         */
        public static Optional<ResourceLocation> getPlayingAnimationOptional(Player player) {
            return Optional.ofNullable(getPlayingAnimation(player));
        }

        /**
         * 检查玩家是否正在播放指定的动画
         */
        public static boolean isPlaying(Player player, IEDGAnimation animation) {
            return isPlaying(player, animation, DEFAULT_VARIANT);
        }

        /**
         * 检查玩家是否正在播放指定变体的动画
         */
        public static boolean isPlaying(Player player, IEDGAnimation animation, int variant) {
            if (player == null || animation == null) return false;

            ResourceLocation expected = animation.getVariantId(variant);
            ResourceLocation actual = getPlayingAnimation(player);
            return Objects.equals(expected, actual);
        }

        /**
         * 停止玩家当前播放的装备层动画
         */
        public static void stop(Player player) {
            if (player == null) return;
            AnimationApi.getHelper(player)
                    .removeAnimation(EQUIP_LAYER);
        }

        /**
         * 刷新玩家的装备层动画（用于同步）
         */
        public static void refresh(ServerPlayer target) {
            if (target == null) return;

            AnimationHelper helper = AnimationApi.getHelper(target);
            ResourceLocation current = helper.getAnimationPlaying(EQUIP_LAYER);

            if (current != null) {
                helper.playAnimation(EQUIP_LAYER, current);
            }
        }

        /**
         * 强制在玩家身上播放动画（覆盖当前）
         */
        public static void forcePlay(Player player, IEDGAnimation animation) {
            forcePlay(player, animation, DEFAULT_VARIANT);
        }

        /**
         * 强制在玩家身上播放指定变体的动画
         */
        public static void forcePlay(Player player, IEDGAnimation animation, int variant) {
            if (player == null || animation == null) return;

            // 先停止当前动画
            stop(player);
            // 播放新动画
            animation.play(player, variant);
        }
    }
}