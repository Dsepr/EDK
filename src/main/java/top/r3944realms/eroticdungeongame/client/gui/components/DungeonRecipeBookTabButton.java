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
