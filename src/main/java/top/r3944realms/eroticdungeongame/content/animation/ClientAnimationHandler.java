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

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
public enum ClientAnimationHandler implements IAnimationHandler {
    INSTANCE;
    public static final Logger LOGGER = LoggerFactory.getLogger(ClientAnimationHandler.class);
    public final Map<Integer, AnimationProperties> SEAT_ANIMATIONS = new HashMap<>();

    @Override
    public void loadAllAnimations() {
        loadSeatAnimations();
    }

    @Override
    public void playerSeatAnimation(Player player, Integer animationId) {

    }

    @Override
    public void removeSeatAnimation(Player player) {

    }

    private void loadSeatAnimations() {

    }
}
