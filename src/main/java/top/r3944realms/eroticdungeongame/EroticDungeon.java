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

package top.r3944realms.eroticdungeongame;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import software.bernie.geckolib.GeckoLib;
import top.r3944realms.eroticdungeongame.content.recipe.EDGRecipeBookTypes;
import top.r3944realms.eroticdungeongame.content.recipe.EDGRecipeTypeCategories;
import top.r3944realms.eroticdungeongame.content.register.*;

@Mod(EroticDungeon.MOD_ID)
public class EroticDungeon {
    public static final String MOD_ID = "eroticdungeongame";//Erotic Dungeon Game
    public static final Logger LOGGER = LoggerFactory.getLogger(EroticDungeon.class);
    public static final IEventBus EVENT_BUS = FMLJavaModLoadingContext.get().getModEventBus();
    public EroticDungeon() {
        initialize(EVENT_BUS);
    }
    public static void initialize(IEventBus eventBus) {
        GeckoLib.initialize();
        EDGItems.register(eventBus);
        EDGBlocks.register(eventBus);
        EDGBlockEntities.register(eventBus);
        EDGCreativeTabs.register(eventBus);
        EDGEntities.register(eventBus);
        EDGSoundEvents.register(eventBus);
        EDGPois.register(eventBus);
        EDGVillagers.register(eventBus);
        EDGMenuTypes.register(eventBus);
        EDGRecipeTypes.register(eventBus);
        EDGCustomStats.register(eventBus);
        EDGRecipeSerializers.register(eventBus);
        EDGParticleTypes.register(eventBus);
        EDGEnchantments.register(eventBus);
        EDGRecipeBookTypes.init();
        EDGRecipeTypeCategories.init();
    }
    @Contract("_ -> new")
    public static @NotNull ResourceLocation rl(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
    @Contract("_, _ -> new")
    public static @NotNull ResourceLocation rl(String modId, String path) {
        return new ResourceLocation(modId, path);
    }
    @Contract("_ -> new")
    public static @NotNull ResourceLocation mrl(String path) {
        return new ResourceLocation(path);
    }
    public static Logger getLogger() {
        return LOGGER;
    }
}
