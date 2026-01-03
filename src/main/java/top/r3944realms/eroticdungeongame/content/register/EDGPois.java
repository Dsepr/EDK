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

package top.r3944realms.eroticdungeongame.content.register;

import com.google.common.collect.ImmutableSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;

public class EDGPois {
    public static final String DU_CT_POI = "dungeon_crafting_table_poi";
    public static final ResourceKey<PoiType> PROFITEER_KEY = createkey(DU_CT_POI);
    public static final DeferredRegister<PoiType> POI_TYPES =
            DeferredRegister.create(ForgeRegistries.POI_TYPES, EroticDungeon.MOD_ID);

    public static final RegistryObject<PoiType> DU_CRAFTING_TABLE_POI = POI_TYPES.register(DU_CT_POI,
            () -> new PoiType(ImmutableSet.copyOf(EDGBlocks.DUNGEON_CRAFTING_TABLE.get().getStateDefinition().getPossibleStates()),
                    1,1));
    private static @NotNull ResourceKey<PoiType> createkey(String pName){
        return  ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE,new ResourceLocation(EroticDungeon.MOD_ID, pName));
    }
    public static void register(IEventBus eventBus) {
        POI_TYPES.register(eventBus);
    }
}
