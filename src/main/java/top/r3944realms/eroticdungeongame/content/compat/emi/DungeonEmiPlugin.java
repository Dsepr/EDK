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
