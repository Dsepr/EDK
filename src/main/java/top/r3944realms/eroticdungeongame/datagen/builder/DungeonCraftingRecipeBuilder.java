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

package top.r3944realms.eroticdungeongame.datagen.builder;

import com.google.gson.JsonObject;
import net.minecraft.data.recipes.FinishedRecipe;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonCraftingBookCategory;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonRecipeCategory;

public abstract class DungeonCraftingRecipeBuilder {
    protected static DungeonCraftingBookCategory determineBookCategory(@NotNull DungeonRecipeCategory category) {
        return switch (category) {
            case MAIN_WOODEN_DEVICES, MAIN_COLORFUL_DEVICE, MIXIN_WOODEN_AND_COLOR_DEVICES -> DungeonCraftingBookCategory.WOODEN_DEVICE;
            case METAL_DEVICES -> DungeonCraftingBookCategory.METAL_DEVICE;
            case OTHER_DEVICES -> DungeonCraftingBookCategory.OTHER_DEVICE;
            case TOOLS, COMBAT -> DungeonCraftingBookCategory.EQUIPMENT;
            case MISC -> DungeonCraftingBookCategory.MISC;
        };
    }

    protected abstract static class CraftingResult implements FinishedRecipe {
        private final DungeonCraftingBookCategory category;

        protected CraftingResult(DungeonCraftingBookCategory category) {
            this.category = category;
        }

        public void serializeRecipeData(@NotNull JsonObject json) {
            json.addProperty("category", this.category.getSerializedName());
        }
    }
}
