/*
 *  Copyright 2025-2026 R3944Realms
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package top.r3944realms.eroticdungeongame.core.compat.emi.category;

import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonCustomRecipe;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonRecipe;
import top.r3944realms.eroticdungeongame.core.register.EDGRecipeTypes;

import java.util.List;

public class DungeonCraftingRecipeMaker {
    public static void registerDungeonCraftingRecipes(EmiRegistry registry) {
        List<DungeonRecipe> recipes = registry.getRecipeManager().getAllRecipesFor(EDGRecipeTypes.DUNGEON_CRAFTING.get()).stream().filter(i->!(i instanceof DungeonCustomRecipe)).toList();
        for (DungeonRecipe recipe : recipes) {
            List<EmiIngredient> input = recipe.getIngredients().stream()
                    .map(EmiIngredient::of)
                    .toList();
            registry.addRecipe(new DungeonCraftingEmiRecipe(recipe.getId(), input, List.of(EmiStack.of(recipe.getOutput()))));
        }

    }
}
