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
