package top.r3944realms.eroticdungeongame.content.animation;

import net.minecraft.world.entity.player.Player;

public interface IAnimationHandler {
    String CURRENT_ANIMATION_KEY = "currentAnimation";
    default void loadAllAnimations() {}
    void playerSeatAnimation(Player player, Integer animationId);
    void removeSeatAnimation(Player player);
}
