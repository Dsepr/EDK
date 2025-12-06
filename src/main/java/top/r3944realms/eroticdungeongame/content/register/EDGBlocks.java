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

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.block.CuffBedBlock;
import top.r3944realms.eroticdungeongame.content.block.IronCageBlock;
import top.r3944realms.eroticdungeongame.content.block.RackBlock;
import top.r3944realms.eroticdungeongame.datagen.value.ColorContent;
import top.r3944realms.lib39.util.block.BlockRegistryBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EDGBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, EroticDungeon.MOD_ID);
    public static final List<RegistryObject<Block>> SEAT_BLOCKS = new ArrayList<>();
    public static final Map<ColorContent,RegistryObject<Block>> CUFF_BED_BLOCKS = new HashMap<>();
    public static final Map<WoodType, RegistryObject<Block>> RACK_BLOCKS = new HashMap<>();
    public static final RegistryObject<Block> WHITE_CUFF_BED = registerCuffBed(ColorContent.WHITE);
    public static final RegistryObject<Block> ORANGE_CUFF_BED = registerCuffBed(ColorContent.ORANGE);
    public static final RegistryObject<Block> MAGENTA_CUFF_BED = registerCuffBed(ColorContent.MAGENTA);
    public static final RegistryObject<Block> LIGHT_BLUE_CUFF_BED = registerCuffBed(ColorContent.LIGHT_BLUE);
    public static final RegistryObject<Block> YELLOW_CUFF_BED = registerCuffBed(ColorContent.YELLOW);
    public static final RegistryObject<Block> LIME_CUFF_BED = registerCuffBed(ColorContent.LIME);
    public static final RegistryObject<Block> PINK_CUFF_BED = registerCuffBed(ColorContent.PINK);
    public static final RegistryObject<Block> GRAY_CUFF_BED = registerCuffBed(ColorContent.GRAY);
    public static final RegistryObject<Block> LIGHT_GRAY_CUFF_BED = registerCuffBed(ColorContent.LIGHT_GRAY);
    public static final RegistryObject<Block> CYAN_CUFF_BED = registerCuffBed(ColorContent.CYAN);
    public static final RegistryObject<Block> PURPLE_CUFF_BED = registerCuffBed(ColorContent.PURPLE);
    public static final RegistryObject<Block> BLUE_CUFF_BED = registerCuffBed(ColorContent.BLUE);
    public static final RegistryObject<Block> BROWN_CUFF_BED = registerCuffBed(ColorContent.BROWN);
    public static final RegistryObject<Block> GREEN_CUFF_BED = registerCuffBed(ColorContent.GREEN);
    public static final RegistryObject<Block> RED_CUFF_BED = registerCuffBed(ColorContent.RED);
    public static final RegistryObject<Block> BLACK_CUFF_BED = registerCuffBed(ColorContent.BLACK);
    public static final RegistryObject<Block> OAK_RACK =  registerRack(WoodType.OAK);
    public static final RegistryObject<Block> SPRUCE_RACK =  registerRack(WoodType.SPRUCE);
    public static final RegistryObject<Block> BIRCH_RACK =  registerRack(WoodType.BIRCH);
    public static final RegistryObject<Block> ACACIA_RACK =  registerRack(WoodType.ACACIA);
    public static final RegistryObject<Block> CHERRY_RACK =  registerRack(WoodType.CHERRY);
    public static final RegistryObject<Block> JUNGLE_RACK =  registerRack(WoodType.JUNGLE);
    public static final RegistryObject<Block> DARK_OAK_RACK =  registerRack(WoodType.DARK_OAK);
    public static final RegistryObject<Block> CRIMSON_RACK =  registerRack(WoodType.CRIMSON);
    public static final RegistryObject<Block> WARPED_RACK =  registerRack(WoodType.WARPED);
    public static final RegistryObject<Block> MANGROVE_RACK =  registerRack(WoodType.MANGROVE);
    public static final RegistryObject<Block> BAMBOO_RACK =  registerRack(WoodType.BAMBOO);
    public static final RegistryObject<Block> IRON_CAGE = BlockRegistryBuilder
            .create()
            .withName("iron_cage")
            .registerBlock(BLOCKS, IronCageBlock::new)
            .build();
    private static RegistryObject<Block> registerRack(@NotNull WoodType woodType) {
        String name = woodType.name() + "_rack";
        RegistryObject<Block> block = BlockRegistryBuilder
                .create()
                .withName(name)
                .registerBlock(BLOCKS, () -> new RackBlock(woodType))
                .build();
        RACK_BLOCKS.put(woodType, block);
        SEAT_BLOCKS.add(block);
        return block;
    }

    public static @NotNull RackBlock getRackBlock(WoodType content) {
        return (RackBlock) RACK_BLOCKS.get(content).get();
    }

    public static @NotNull RackBlock @NotNull [] getRackBlocks() {
        return RACK_BLOCKS.values().stream().map(RegistryObject::get).map(RackBlock.class::cast).toArray(RackBlock[]::new);
    }

    private static RegistryObject<Block> registerCuffBed(@NotNull ColorContent color) {
        String name = color.getName() + "_cuff_bed";
        RegistryObject<Block> block = BlockRegistryBuilder
                .create()
                .withName(name)
                .registerBlock(BLOCKS, () -> new CuffBedBlock(color))
                .build();
        CUFF_BED_BLOCKS.put(color, block);
        SEAT_BLOCKS.add(block);
        return block;
    }
    public static @NotNull CuffBedBlock getCuffedBlock(ColorContent content) {
        return (CuffBedBlock) CUFF_BED_BLOCKS.get(content).get();
    }
    public static @NotNull CuffBedBlock @NotNull [] getCuffedBlocks() {
        return  CUFF_BED_BLOCKS.values().stream().map(RegistryObject::get).map(CuffBedBlock.class::cast).toArray(CuffBedBlock[]::new);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
