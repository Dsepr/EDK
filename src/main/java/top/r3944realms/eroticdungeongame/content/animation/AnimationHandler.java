package top.r3944realms.eroticdungeongame.content.animation;

import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

public enum AnimationHandler implements IAnimationHandler {
    INSTANCE;
    public static final Logger LOGGER = LoggerFactory.getLogger(ClientAnimationHandler.class);
    public final Map<Integer, AnimationProperties> SEAT_ANIMATIONS = new HashMap<>();

    @Override
    public void playerSeatAnimation(Player player, Integer animationId) {

    }

    @Override
    public void removeSeatAnimation(Player player) {

    }
}
