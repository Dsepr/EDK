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

package top.r3944realms.eroticdungeongame.content.recipe;

import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.registries.RegistryObject;
import top.r3944realms.eroticdungeongame.content.register.EDGItems;

import java.util.function.Supplier;

public class EDGRecipeTypeCategories {
    public static RecipeBookCategories WOODEN_DEVICE;
    public static RecipeBookCategories METAL_DEVICE;
    public static RecipeBookCategories OTHER_DEVICE;
    public static RecipeBookCategories EQUIPMENT;
    public static RecipeBookCategories MISC_THING;
    public static RecipeBookCategories EDG_CRAFTING_SEARCH;


    public static void init() {
        //NOOP
    }
    @SuppressWarnings("UnreachableCode")
    public static void reload() {
        EDG_CRAFTING_SEARCH = RecipeBookCategories.create("edg_crafting_search", Items.COMPASS.getDefaultInstance());
        WOODEN_DEVICE = RecipeBookCategories.create("edg_wooden_device", EDGItems.OAK_SPANISH_DONKEY.get().getDefaultInstance(), EDGItems.OAK_CUFF_POLE.get().getDefaultInstance());
        METAL_DEVICE = RecipeBookCategories.create("edg_metal_device", getOrDefault(EDGItems.IRON_CAGE_ITEM, Items.BARRIER::getDefaultInstance));
        OTHER_DEVICE = RecipeBookCategories.create("edg_other_device", Items.STRUCTURE_VOID.getDefaultInstance());
        MISC_THING = RecipeBookCategories.create("edg_misc_thing",  getOrDefault(EDGItems.DUNGEON_CRAFTING_TABLE, Items.BARRIER::getDefaultInstance));
        EQUIPMENT = RecipeBookCategories.create("edg_equipment",  getOrDefault(EDGItems.WHIP, Items.DIAMOND_HELMET::getDefaultInstance));
    }
    private static ItemStack getOrDefault(RegistryObject<Item> registryObject,
                                          Supplier<ItemStack> defaultValue) {
        return registryObject.isPresent() ?
                registryObject.get().getDefaultInstance() :
                defaultValue.get();
    }

}
