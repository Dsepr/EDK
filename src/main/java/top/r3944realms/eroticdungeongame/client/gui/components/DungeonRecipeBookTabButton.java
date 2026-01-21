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

package top.r3944realms.eroticdungeongame.client.gui.components;

import net.minecraft.client.RecipeBookCategories;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class DungeonRecipeBookTabButton extends RecipeBookTabButton {
    public DungeonRecipeBookTabButton(RecipeBookCategories category) {
        super(category);
    }

    @Override
    public void initTextureValues(int xTexStart, int yTexStart, int xDiffTex, int yDiffTex, @NotNull ResourceLocation resourceLocation) {
        super.initTextureValues(xTexStart, yTexStart, xDiffTex, yDiffTex,  DungeonRecipeBookComponent.RECIPE_BOOK_LOCATION);
    }
}
