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
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.block.HorizontalDoubleSeatBlock;
import top.r3944realms.lib39.util.block.BlockRegistryBuilder;

import java.util.ArrayList;
import java.util.List;

public class EDGBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, EroticDungeon.MOD_ID);
    public static final List<RegistryObject<Block>> SEAT_BLOCKS = new ArrayList<>();
    public static final RegistryObject<Block> CUFF_BED =
            BlockRegistryBuilder
                    .create()
                    .withName("cuff_bed")
                    .registerBlock(BLOCKS, HorizontalDoubleSeatBlock::new)
                    .build();
    static {
        SEAT_BLOCKS.add(CUFF_BED);
    }
    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
