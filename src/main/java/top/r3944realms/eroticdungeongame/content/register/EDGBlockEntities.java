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

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.block.blockentity.DefaultSeatBlockEntity;
import top.r3944realms.eroticdungeongame.content.block.blockentity.IronCageBlockEntity;
import top.r3944realms.eroticdungeongame.content.block.blockentity.SpanishDonkeyBlockEntity;

public class EDGBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, EroticDungeon.MOD_ID);
    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<DefaultSeatBlockEntity>> DEFAULT_SEAT_BLOCK_ENTITY = BLOCK_ENTITIES.register("default_seat",
            () -> BlockEntityType.Builder
                    .of(DefaultSeatBlockEntity::new, EDGBlocks.getCuffedBlocks())
                    .build(null)
    );
    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<IronCageBlockEntity>> IRON_CAGE_SEAT_BLOCK_ENTITY = BLOCK_ENTITIES.register("iron_cage",
            () -> BlockEntityType.Builder
                    .of(IronCageBlockEntity::new, EDGBlocks.IRON_CAGE.get())
                    .build(null)
    );

    @SuppressWarnings("DataFlowIssue")
    public static final RegistryObject<BlockEntityType<SpanishDonkeyBlockEntity>> SPANISH_DONKEY_BLOCK_ENTITY = BLOCK_ENTITIES.register("spanish_donkey",
            () -> BlockEntityType.Builder
                    .of(SpanishDonkeyBlockEntity::new, EDGBlocks.getSpanishDonkeyBlocks())
                    .build(null)
    );
    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }

}
