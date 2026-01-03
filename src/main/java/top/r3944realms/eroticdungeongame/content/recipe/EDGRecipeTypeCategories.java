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
import net.minecraftforge.registries.RegistryObject;
import top.r3944realms.eroticdungeongame.content.register.EDGItems;

import java.util.function.Supplier;

public class EDGRecipeTypeCategories {
    public static RecipeBookCategories WOODEN_DEVICE;
    public static RecipeBookCategories METAL_DEVICE;
    public static RecipeBookCategories OTHER_DEVICE;
    public static RecipeBookCategories MISC_THING;


    public static void init() {
        //NOOP
    }
    @SuppressWarnings("UnreachableCode")
    public static void reload() {
        WOODEN_DEVICE = RecipeBookCategories.create("wooden_device", EDGItems.SPANISH_DONKEY_ITEMS.values().stream().map(i -> getOrDefault(i, Items.BARRIER::getDefaultInstance)).toArray(ItemStack[]::new));
        METAL_DEVICE = RecipeBookCategories.create("metal_device", getOrDefault(EDGItems.IRON_CAGE_ITEM, Items.BARRIER::getDefaultInstance));
        OTHER_DEVICE = RecipeBookCategories.create("other_device", Items.STRUCTURE_VOID.getDefaultInstance());
        MISC_THING = RecipeBookCategories.create("misc_thing",  getOrDefault(EDGItems.DUNGEON_CRAFTING_TABLE, Items.BARRIER::getDefaultInstance));
    }
    private static ItemStack getOrDefault(RegistryObject<Item> registryObject,
                                          Supplier<ItemStack> defaultValue) {
        return registryObject.isPresent() ?
                registryObject.get().getDefaultInstance() :
                defaultValue.get();
    }
}
