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

package top.r3944realms.eroticdungeongame.content.animation;

import com.linearpast.sccore.animation.event.create.AnimationRegisterEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.r3944realms.eroticdungeongame.content.animation.data.AnimationProperties;
import top.r3944realms.eroticdungeongame.content.animation.data.SeatAnimations;

import java.util.HashMap;
import java.util.Map;

public enum EDGAnimationHandler {
    INSTANCE;
    public final Logger LOGGER = LoggerFactory.getLogger(EDGAnimationHandler.class);
    private static final Map<ResourceLocation, AnimationProperties> seatAnimations = new HashMap<>();
    private static void registerAnimations(AnimationRegisterEvent.Animation event) {
        for (AnimationProperties animationProperties : seatAnimations.values()) {
            event.registerAnimation(animationProperties.getKey(), animationProperties.getAnimation());
        }
    }
    private void register0() {
        seatAnimations.clear();
        seatAnimations.putAll(SeatAnimations.getSeatAnimations());
        MinecraftForge.EVENT_BUS.addListener(EDGAnimationHandler::registerAnimations);
    }
    public static void register() {
        INSTANCE.register0();
    }
}
