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

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.item.IronCageItem;
import top.r3944realms.eroticdungeongame.content.item.SpanishDonkeyItem;
import top.r3944realms.eroticdungeongame.datagen.value.ColorContent;

import java.util.HashMap;
import java.util.Map;

public class EDGItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, EroticDungeon.MOD_ID);
    // 床物品列表
    public static final Map<ColorContent, RegistryObject<Item>> CUFF_BED_ITEMS = new HashMap<>();
    public static final Map<WoodType, RegistryObject<Item>> RACK_ITEMS = new HashMap<>();
    public static final Map<WoodType, RegistryObject<Item>> X_CROSS_ITEMS = new HashMap<>();
    public static final Map<WoodType, RegistryObject<Item>> PETRINE_CROSS_ITEMS = new HashMap<>();
    public static final Map<WoodType, RegistryObject<Item>> CRUX_ITEMS = new HashMap<>();
    public static final Map<WoodType, RegistryObject<Item>> SPANISH_DONKEY_ITEMS = new HashMap<>();
    public static final Map<WoodType, RegistryObject<Item>> PILLORY_ITEMS = new HashMap<>();
    // 床物品注册
    public static final RegistryObject<Item> WHITE_CUFF_BED = registerCuffBedItem(ColorContent.WHITE);
    public static final RegistryObject<Item> ORANGE_CUFF_BED = registerCuffBedItem(ColorContent.ORANGE);
    public static final RegistryObject<Item> MAGENTA_CUFF_BED = registerCuffBedItem(ColorContent.MAGENTA);
    public static final RegistryObject<Item> LIGHT_BLUE_CUFF_BED = registerCuffBedItem(ColorContent.LIGHT_BLUE);
    public static final RegistryObject<Item> YELLOW_CUFF_BED = registerCuffBedItem(ColorContent.YELLOW);
    public static final RegistryObject<Item> LIME_CUFF_BED = registerCuffBedItem(ColorContent.LIME);
    public static final RegistryObject<Item> PINK_CUFF_BED = registerCuffBedItem(ColorContent.PINK);
    public static final RegistryObject<Item> GRAY_CUFF_BED = registerCuffBedItem(ColorContent.GRAY);
    public static final RegistryObject<Item> LIGHT_GRAY_CUFF_BED = registerCuffBedItem(ColorContent.LIGHT_GRAY);
    public static final RegistryObject<Item> CYAN_CUFF_BED = registerCuffBedItem(ColorContent.CYAN);
    public static final RegistryObject<Item> PURPLE_CUFF_BED = registerCuffBedItem(ColorContent.PURPLE);
    public static final RegistryObject<Item> BLUE_CUFF_BED = registerCuffBedItem(ColorContent.BLUE);
    public static final RegistryObject<Item> BROWN_CUFF_BED = registerCuffBedItem(ColorContent.BROWN);
    public static final RegistryObject<Item> GREEN_CUFF_BED = registerCuffBedItem(ColorContent.GREEN);
    public static final RegistryObject<Item> RED_CUFF_BED = registerCuffBedItem(ColorContent.RED);
    public static final RegistryObject<Item> BLACK_CUFF_BED = registerCuffBedItem(ColorContent.BLACK);

    public static final RegistryObject<Item> OAK_RACK =  registerRackItem(WoodType.OAK);
    public static final RegistryObject<Item> SPRUCE_RACK =  registerRackItem(WoodType.SPRUCE);
    public static final RegistryObject<Item> BIRCH_RACK =  registerRackItem(WoodType.BIRCH);
    public static final RegistryObject<Item> ACACIA_RACK =  registerRackItem(WoodType.ACACIA);
    public static final RegistryObject<Item> CHERRY_RACK =  registerRackItem(WoodType.CHERRY);
    public static final RegistryObject<Item> JUNGLE_RACK =  registerRackItem(WoodType.JUNGLE);
    public static final RegistryObject<Item> DARK_OAK_RACK =  registerRackItem(WoodType.DARK_OAK);
    public static final RegistryObject<Item> CRIMSON_RACK =  registerRackItem(WoodType.CRIMSON);
    public static final RegistryObject<Item> WARPED_RACK =  registerRackItem(WoodType.WARPED);
    public static final RegistryObject<Item> MANGROVE_RACK =  registerRackItem(WoodType.MANGROVE);
    public static final RegistryObject<Item> BAMBOO_RACK =  registerRackItem(WoodType.BAMBOO);

    public static final RegistryObject<Item> OAK_X_CROSS =  registerXCrossItem(WoodType.OAK);
    public static final RegistryObject<Item> SPRUCE_X_CROSS =  registerXCrossItem(WoodType.SPRUCE);
    public static final RegistryObject<Item> BIRCH_X_CROSS =  registerXCrossItem(WoodType.BIRCH);
    public static final RegistryObject<Item> ACACIA_X_CROSS =  registerXCrossItem(WoodType.ACACIA);
    public static final RegistryObject<Item> CHERRY_X_CROSS =  registerXCrossItem(WoodType.CHERRY);
    public static final RegistryObject<Item> JUNGLE_X_CROSS =  registerXCrossItem(WoodType.JUNGLE);
    public static final RegistryObject<Item> DARK_OAK_X_CROSS =  registerXCrossItem(WoodType.DARK_OAK);
    public static final RegistryObject<Item> CRIMSON_X_CROSS =  registerXCrossItem(WoodType.CRIMSON);
    public static final RegistryObject<Item> WARPED_X_CROSS =  registerXCrossItem(WoodType.WARPED);
    public static final RegistryObject<Item> MANGROVE_X_CROSS =  registerXCrossItem(WoodType.MANGROVE);
    public static final RegistryObject<Item> BAMBOO_X_CROSS =  registerXCrossItem(WoodType.BAMBOO);

    public static final RegistryObject<Item> OAK_PETRINE_CROSS =  registerPetrineCrossItem(WoodType.OAK);
    public static final RegistryObject<Item> SPRUCE_PETRINE_CROSS =  registerPetrineCrossItem(WoodType.SPRUCE);
    public static final RegistryObject<Item> BIRCH_PETRINE_CROSS =  registerPetrineCrossItem(WoodType.BIRCH);
    public static final RegistryObject<Item> ACACIA_PETRINE_CROSS =  registerPetrineCrossItem(WoodType.ACACIA);
    public static final RegistryObject<Item> CHERRY_PETRINE_CROSS =  registerPetrineCrossItem(WoodType.CHERRY);
    public static final RegistryObject<Item> JUNGLE_PETRINE_CROSS =  registerPetrineCrossItem(WoodType.JUNGLE);
    public static final RegistryObject<Item> DARK_OAK_PETRINE_CROSS =  registerPetrineCrossItem(WoodType.DARK_OAK);
    public static final RegistryObject<Item> CRIMSON_PETRINE_CROSS =  registerPetrineCrossItem(WoodType.CRIMSON);
    public static final RegistryObject<Item> WARPED_PETRINE_CROSS =  registerPetrineCrossItem(WoodType.WARPED);
    public static final RegistryObject<Item> MANGROVE_PETRINE_CROSS =  registerPetrineCrossItem(WoodType.MANGROVE);
    public static final RegistryObject<Item> BAMBOO_PETRINE_CROSS =  registerPetrineCrossItem(WoodType.BAMBOO);

    public static final RegistryObject<Item> OAK_CRUX =  registerCruxItem(WoodType.OAK);
    public static final RegistryObject<Item> SPRUCE_CRUX =  registerCruxItem(WoodType.SPRUCE);
    public static final RegistryObject<Item> BIRCH_CRUX =  registerCruxItem(WoodType.BIRCH);
    public static final RegistryObject<Item> ACACIA_CRUX =  registerCruxItem(WoodType.ACACIA);
    public static final RegistryObject<Item> CHERRY_CRUX =  registerCruxItem(WoodType.CHERRY);
    public static final RegistryObject<Item> JUNGLE_CRUX =  registerCruxItem(WoodType.JUNGLE);
    public static final RegistryObject<Item> DARK_OAK_CRUX =  registerCruxItem(WoodType.DARK_OAK);
    public static final RegistryObject<Item> CRIMSON_CRUX =  registerCruxItem(WoodType.CRIMSON);
    public static final RegistryObject<Item> WARPED_CRUX =  registerCruxItem(WoodType.WARPED);
    public static final RegistryObject<Item> MANGROVE_CRUX =  registerCruxItem(WoodType.MANGROVE);
    public static final RegistryObject<Item> BAMBOO_CRUX =  registerCruxItem(WoodType.BAMBOO);

    public static final RegistryObject<Item> OAK_SPANISH_DONKEY =  registerSpanishDonkeyItem(WoodType.OAK);
    public static final RegistryObject<Item> SPRUCE_SPANISH_DONKEY =  registerSpanishDonkeyItem(WoodType.SPRUCE);
    public static final RegistryObject<Item> BIRCH_SPANISH_DONKEY =  registerSpanishDonkeyItem(WoodType.BIRCH);
    public static final RegistryObject<Item> ACACIA_SPANISH_DONKEY =  registerSpanishDonkeyItem(WoodType.ACACIA);
    public static final RegistryObject<Item> CHERRY_SPANISH_DONKEY =  registerSpanishDonkeyItem(WoodType.CHERRY);
    public static final RegistryObject<Item> JUNGLE_SPANISH_DONKEY =  registerSpanishDonkeyItem(WoodType.JUNGLE);
    public static final RegistryObject<Item> DARK_OAK_SPANISH_DONKEY =  registerSpanishDonkeyItem(WoodType.DARK_OAK);
    public static final RegistryObject<Item> CRIMSON_SPANISH_DONKEY =  registerSpanishDonkeyItem(WoodType.CRIMSON);
    public static final RegistryObject<Item> WARPED_SPANISH_DONKEY =  registerSpanishDonkeyItem(WoodType.WARPED);
    public static final RegistryObject<Item> MANGROVE_SPANISH_DONKEY =  registerSpanishDonkeyItem(WoodType.MANGROVE);
    public static final RegistryObject<Item> BAMBOO_SPANISH_DONKEY =  registerSpanishDonkeyItem(WoodType.BAMBOO);


   public static final RegistryObject<Item> OAK_PILLORY =  registerPilloryItem(WoodType.OAK);
   public static final RegistryObject<Item> SPRUCE_PILLORY =  registerPilloryItem(WoodType.SPRUCE);
   public static final RegistryObject<Item> BIRCH_PILLORY =  registerPilloryItem(WoodType.BIRCH);
   public static final RegistryObject<Item> ACACIA_PILLORY =  registerPilloryItem(WoodType.ACACIA);
   public static final RegistryObject<Item> CHERRY_PILLORY =  registerPilloryItem(WoodType.CHERRY);
   public static final RegistryObject<Item> JUNGLE_PILLORY =  registerPilloryItem(WoodType.JUNGLE);
   public static final RegistryObject<Item> DARK_OAK_PILLORY =  registerPilloryItem(WoodType.DARK_OAK);
   public static final RegistryObject<Item> CRIMSON_PILLORY =  registerPilloryItem(WoodType.CRIMSON);
   public static final RegistryObject<Item> WARPED_PILLORY =  registerPilloryItem(WoodType.WARPED);
   public static final RegistryObject<Item> MANGROVE_PILLORY =  registerPilloryItem(WoodType.MANGROVE);
   public static final RegistryObject<Item> BAMBOO_PILLORY =  registerPilloryItem(WoodType.BAMBOO);

    public static final RegistryObject<Item> IRON_CAGE_ITEM = ITEMS.register("iron_cage", () -> new IronCageItem(new Item.Properties()));

    private static RegistryObject<Item> registerCuffBedItem(@NotNull ColorContent color) {
        String name = color.getName() + "_cuff_bed";
        RegistryObject<Item> item = ITEMS.register(name, () -> new BlockItem(
                EDGBlocks.getCuffedBlock(color)
                ,new Item.Properties()
        ));
        CUFF_BED_ITEMS.put(color,item);
        return item;
    }

    private static RegistryObject<Item> registerRackItem(@NotNull WoodType wood) {
        String name = wood.name() + "_rack";
        RegistryObject<Item> item = ITEMS.register(name, () -> new BlockItem(
                EDGBlocks.getRackBlock(wood)
                ,new Item.Properties()
        ));
        RACK_ITEMS.put(wood,item);
        return item;
    }

    private static RegistryObject<Item> registerXCrossItem(@NotNull WoodType wood) {
        String name = wood.name() + "_x_cross";
        RegistryObject<Item> item = ITEMS.register(name, () -> new BlockItem(
                EDGBlocks.getXCrossBlock(wood),
                new Item.Properties()
        ));
        X_CROSS_ITEMS.put(wood, item);
        return item;
    }

    private static RegistryObject<Item> registerPetrineCrossItem(@NotNull WoodType wood) {
        String name = wood.name() + "_petrine_cross";
        RegistryObject<Item> item = ITEMS.register(name, () -> new BlockItem(
                EDGBlocks.getPetrineCrossBlock(wood),
                new Item.Properties()
        ));
        PETRINE_CROSS_ITEMS.put(wood, item);
        return item;
    }

    private static RegistryObject<Item> registerCruxItem(@NotNull WoodType wood) {
        String name = wood.name() + "_crux";
        RegistryObject<Item> item = ITEMS.register(name, () -> new BlockItem(
                EDGBlocks.getCruxBlock(wood),
                new Item.Properties()
        ));
        CRUX_ITEMS.put(wood ,item);
        return item;
    }

    private static RegistryObject<Item> registerSpanishDonkeyItem(@NotNull WoodType wood) {
        String name = wood.name() + "_spanish_donkey";
        RegistryObject<Item> item = ITEMS.register(name, () -> new SpanishDonkeyItem(
                wood,
                new Item.Properties()
        ));
        SPANISH_DONKEY_ITEMS.put(wood ,item);
        return item;
    }

    private static RegistryObject<Item> registerPilloryItem(@NotNull WoodType woodType) {
        String name = woodType.name() + "_pillory";
        RegistryObject<Item> item = ITEMS.register(name, () -> new BlockItem(
                EDGBlocks.getPilloryBlock(woodType)
                ,new Item.Properties()
        ));
        PILLORY_ITEMS.put(woodType,item);
        return item;
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
