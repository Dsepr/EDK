/*
 * *
 *  * Copyright (c) 2026 R3944Realms. All rights reserved.
 *  *
 *  * This work is licensed under the Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License.
 *  * To view a copy of this license, visit http://creativecommons.org/licenses/by-nc-sa/4.0/
 *  * or send a letter to Creative Commons, PO Box 1866, Mountain View, CA 94042, USA.
 *  *
 *  * 本作品采用知识共享署名-非商业性使用-相同方式共享 4.0 国际许可协议进行许可。
 *
 */

package top.r3944realms.eroticdungeongame.core.event;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RegisterRecipeBookCategoriesEvent;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.EDGVillagerTrades;
import top.r3944realms.eroticdungeongame.content.capability.DungeonDataSyncManager;
import top.r3944realms.eroticdungeongame.content.compat.CarryOnCompat;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonCraftingBookCategory;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonRecipe;
import top.r3944realms.eroticdungeongame.content.recipe.EDGRecipeBookTypes;
import top.r3944realms.eroticdungeongame.content.recipe.EDGRecipeTypeCategories;
import top.r3944realms.eroticdungeongame.content.register.EDGCapabilities;
import top.r3944realms.eroticdungeongame.content.register.EDGRecipeTypes;
import top.r3944realms.eroticdungeongame.datagen.EDGDataGenEvent;
import top.r3944realms.lib39.api.event.RegisterCompatEvent;
import top.r3944realms.lib39.api.event.SyncManagerRegisterEvent;

import java.util.List;

public class CommonHandler {
    @net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = EroticDungeon.MOD_ID, bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.FORGE)
    public static class Game extends CommonHandler {
        public static DungeonDataSyncManager dungeonDataSyncManager;
        public static ResourceLocation DUNGEON_SYNC = EroticDungeon.rl("dungeon_sync");
        @SubscribeEvent
        public static void attachCapability(AttachCapabilitiesEvent<?> event) {
            EDGCapabilities.attachCapability(event);
        }

        @SubscribeEvent
        public static void syncCapabilities(SyncManagerRegisterEvent event) {
            dungeonDataSyncManager = new DungeonDataSyncManager();
            event.registerSyncManager(DUNGEON_SYNC, dungeonDataSyncManager, EDGCapabilities.PLAYER_DUNGEON_DATA_CAP);
        }
        private static char ticks = 0;
        @SubscribeEvent
        public static void onPlayerTick (TickEvent.PlayerTickEvent event) {
            Player player = event.player;
            ticks++;

            if (ticks % 2 == 0) {
                DungeonDataSyncManager.tick(player);
            }
        }

        @SubscribeEvent
        public static void onRegisterCompat(RegisterCompatEvent event) {
            event.registerCompat(CarryOnCompat.ID, CarryOnCompat.INSTANCE);
        }

        @SubscribeEvent
        public static void onPlayerLogin (PlayerEvent.PlayerLoggedInEvent event) {
            Player player = event.getEntity();
            if (player == null || player.level().isClientSide()) return;
            DungeonDataSyncManager.login(player);
        }

        @SubscribeEvent
        public static void onPlayerLogout (PlayerEvent.PlayerLoggedOutEvent event) {
            Player player = event.getEntity();
            if (player == null || player.level().isClientSide()) return;
            DungeonDataSyncManager.logout(player);
        }
    }
    @net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = EroticDungeon.MOD_ID, bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD)
    public static class Mod extends CommonHandler {
        @SubscribeEvent
        public static void onSetUp (FMLCommonSetupEvent event) {
            event.enqueueWork(() -> {
                EDGVillagerTrades.init(VillagerTrades.TRADES);
            });
        }
        @SubscribeEvent
        public static void registerCapability(RegisterCapabilitiesEvent event) {
            EDGCapabilities.registerCapability(event);
        }
        @SubscribeEvent
        public static void gatherData(GatherDataEvent event) {
            EDGDataGenEvent.gatherData(event);
        }
        @SubscribeEvent
        public static void RegisterRecipeBookCategories (RegisterRecipeBookCategoriesEvent event) {
            EDGRecipeTypeCategories.reload();
            event.registerBookCategories(EDGRecipeBookTypes.DUNGEON_CRAFTING, List.of(
                    EDGRecipeTypeCategories.EDG_CRAFTING_SEARCH ,EDGRecipeTypeCategories.WOODEN_DEVICE,
                    EDGRecipeTypeCategories.METAL_DEVICE, EDGRecipeTypeCategories.MISC_THING,
                    EDGRecipeTypeCategories.OTHER_DEVICE, EDGRecipeTypeCategories.EQUIPMENT
            ));
            event.registerAggregateCategory(EDGRecipeTypeCategories.EDG_CRAFTING_SEARCH,
                    ImmutableList.of(
                            EDGRecipeTypeCategories.WOODEN_DEVICE, EDGRecipeTypeCategories.METAL_DEVICE,
                            EDGRecipeTypeCategories.OTHER_DEVICE, EDGRecipeTypeCategories.EQUIPMENT,
                            EDGRecipeTypeCategories.MISC_THING
                    )
            );
            event.registerRecipeCategoryFinder(EDGRecipeTypes.DUNGEON_CRAFTING.get(), recipe -> {
                if (recipe instanceof DungeonRecipe dungeonRecipe){
                    DungeonCraftingBookCategory category = dungeonRecipe.category();
                    return switch (category) {
                        case WOODEN_DEVICE -> EDGRecipeTypeCategories.WOODEN_DEVICE;
                        case METAL_DEVICE -> EDGRecipeTypeCategories.METAL_DEVICE;
                        case OTHER_DEVICE -> EDGRecipeTypeCategories.OTHER_DEVICE;
                        case EQUIPMENT -> EDGRecipeTypeCategories.EDG_CRAFTING_SEARCH;
                        case MISC -> EDGRecipeTypeCategories.MISC_THING;
                    };
                }
                return RecipeBookCategories.UNKNOWN;
            });
        }

    }
}
