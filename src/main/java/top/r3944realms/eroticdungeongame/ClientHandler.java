package top.r3944realms.eroticdungeongame;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import top.r3944realms.eroticdungeongame.content.animation.AnimationLayers;

public class ClientHandler {
    public static class Game extends ClientHandler {

    }
    @net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = EroticDungeon.MOD_ID, bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)

    public static class Mod extends ClientHandler {
        @SubscribeEvent
        public static void onFMLClientSetUp (FMLClientSetupEvent event) {
            event.enqueueWork(AnimationLayers::initialize);
        }
    }

}
