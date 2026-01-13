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

package top.r3944realms.eroticdungeongame.content.register;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import top.r3944realms.eroticdungeongame.EroticDungeon;

public class EDGCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EroticDungeon.MOD_ID);

    private static final RegistryObject<CreativeModeTab> MAIN = CREATIVE_TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable(EroticDungeon.MOD_ID + ".name"))
            .icon(() -> EDGItems.DUNGEON_CRAFTING_TABLE.get().getDefaultInstance())
            .displayItems((itemDisplayParameters, output) -> {
                output.accept(EDGItems.DUNGEON_CRAFTING_TABLE.get());
                output.accept(EDGItems.WHIP.get());
                EDGItems.CUFF_BED_ITEMS.values().forEach(i -> output.accept(i.get()));
                EDGItems.RACK_ITEMS.values().forEach(i -> output.accept(i.get()));
                EDGItems.CRUX_ITEMS.values().forEach(i -> output.accept(i.get()));
                EDGItems.X_CROSS_ITEMS.values().forEach(i -> output.accept(i.get()));
                EDGItems.PETRINE_CROSS_ITEMS.values().forEach(i -> output.accept(i.get()));
                EDGItems.SPANISH_DONKEY_ITEMS.values().forEach(i -> output.accept(i.get()));
                EDGItems.PILLORY_ITEMS.values().forEach(i -> output.accept(i.get()));
                EDGItems.WALL_RACK_ITEMS.values().forEach(i -> output.accept(i.get()));
                output.accept(EDGItems.IRON_CAGE_ITEM.get());
                EDGItems.CUFF_POLE_ITEMS.values().forEach(i -> output.accept(i.get()));
                EDGItems.PRONE_BENCH_ITEMS.values().forEach(i -> output.accept(i.get()));
                EDGItems.HANGING_POST_ITEMS.values().forEach(i -> output.accept(i.get()));
            })
            .build()
    );

    public static void register(IEventBus eventBus) {
        CREATIVE_TABS.register(eventBus);
    }
}
