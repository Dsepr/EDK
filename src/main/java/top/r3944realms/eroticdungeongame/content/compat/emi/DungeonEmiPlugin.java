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

package top.r3944realms.eroticdungeongame.content.compat.emi;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import top.r3944realms.eroticdungeongame.content.compat.emi.category.DungeonCraftingEmiCategory;
import top.r3944realms.eroticdungeongame.content.compat.emi.category.DungeonCraftingRecipeMaker;
import top.r3944realms.eroticdungeongame.content.register.EDGItems;

import java.util.List;

@EmiEntrypoint
public class DungeonEmiPlugin implements EmiPlugin {
    public static final DungeonCraftingEmiCategory DUNGEON_CRAFTING = new DungeonCraftingEmiCategory();
    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(DUNGEON_CRAFTING);
        DungeonCraftingRecipeMaker.registerDungeonCraftingRecipes(registry);
        registry.addWorkstation(DUNGEON_CRAFTING, EmiIngredient.of(List.of(EmiStack.of(EDGItems.DUNGEON_CRAFTING_TABLE.get()))));
    }
}
