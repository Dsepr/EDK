/*
 * *
 *  * Copyright (c) 2025 R3944Realms. All rights reserved.
 *  *
 *  * This work is licensed under the Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License.
 *  * To view a copy of this license, visit http://creativecommons.org/licenses/by-nc-sa/4.0/
 *  * or send a letter to Creative Commons, PO Box 1866, Mountain View, CA 94042, USA.
 *  *
 *  * 本作品采用知识共享署名-非商业性使用-相同方式共享 4.0 国际许可协议进行许可。
 *
 */

package top.r3944realms.eroticdungeongame.content.animation.data;

import com.linearpast.sccore.animation.data.GenericAnimationData;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.animation.type.IAnimationType;
import top.r3944realms.eroticdungeongame.content.animation.type.SeatAnimationType;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class SeatAnimations {
    public static final class SeatAnimation implements ISeatAnimation {
        private final IAnimationType type;
        private final String name;
        private final AnimationProperties properties;

            public SeatAnimation(IAnimationType type, String name, @NotNull Consumer<AnimationProperties> animationProperties) {
                this.type = type;
                this.name = name;
                this.properties = AnimationProperties.create(getSeatAnimationLocation());
                seatAnimations.put(getSeatAnimationLocation(), this);
                animationProperties.accept(properties);
            }

            public SeatAnimation(IAnimationType type, String name) {
                this.type = type;
                this.name = name;
                this.properties = AnimationProperties.create(getSeatAnimationLocation());
                seatAnimations.put(getSeatAnimationLocation(), this);
            }

            @Override
            public IAnimationType getSeatAnimationType() {
                return type;
            }

            @Contract(" -> new")
            @Override
            public @NotNull ResourceLocation getSeatAnimationLocation() {
                return EroticDungeon.rl(name);
            }

            @Contract(" -> new")
            @Override
            public @NotNull AnimationProperties getAnimationProperties() {
                return AnimationProperties.create(getSeatAnimationLocation());
            }
    }
    public static Map<ResourceLocation, ISeatAnimation> seatAnimations = new HashMap<>();
    public static SeatAnimation DEFAULT_CUFF_ANIMATION = new SeatAnimation(SeatAnimationType.CUFF_BED, "default_cuff",
        c -> c.withLyingType(GenericAnimationData.LyingType.FRONT)
    );
    public static SeatAnimation DEFAULT_IRON_ANIMATION = new SeatAnimation(SeatAnimationType.RACK, "default_iron");
    public static SeatAnimation DEFAULT_RACK_ANIMATION = new SeatAnimation(SeatAnimationType.RACK, "default_rack",
            c -> c.withLyingType(GenericAnimationData.LyingType.FRONT)
    );
    public static boolean registerSeatAnimation(ISeatAnimation seatAnimation) {
        if (seatAnimation == null || seatAnimations.containsKey(seatAnimation.getSeatAnimationLocation())) {
            return false;
        }
        seatAnimations.put(seatAnimation.getSeatAnimationLocation(), seatAnimation);
        return true;
    }

    public static Map<ResourceLocation, AnimationProperties> getSeatAnimations() {
        return seatAnimations.entrySet().stream()
                .collect(
                        Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> entry.getValue().getAnimationProperties()
                        )
                );
    }
}
