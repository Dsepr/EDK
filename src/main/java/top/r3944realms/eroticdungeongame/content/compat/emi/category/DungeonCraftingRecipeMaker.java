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

package top.r3944realms.eroticdungeongame.content.compat.emi.category;

import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonRecipe;
import top.r3944realms.eroticdungeongame.content.register.EDGRecipeTypes;

import java.util.List;

public class DungeonCraftingRecipeMaker {
    public static void registerDungeonCraftingRecipes(EmiRegistry registry) {
        List<DungeonRecipe> recipes = registry.getRecipeManager().getAllRecipesFor(EDGRecipeTypes.DUNGEON_CRAFTING.get());
        for (DungeonRecipe recipe : recipes) {
            List<EmiIngredient> input = recipe.getIngredients().stream()
                    .map(EmiIngredient::of)
                    .toList();
            registry.addRecipe(new DungeonCraftingEmiRecipe(recipe.getId(), input, List.of(EmiStack.of(recipe.getOutput()))));
        }

    }
}
