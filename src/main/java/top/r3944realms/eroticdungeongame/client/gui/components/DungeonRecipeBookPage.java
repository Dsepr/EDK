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

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.StateSwitchingButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class DungeonRecipeBookPage extends RecipeBookPage {
    public DungeonRecipeBookPage() {
        overlay = new DungeonOverlayRecipeComponent();
        for(int i = 0; i < 20; ++i) {
            this.buttons.set(i, new DungeonRecipeButton());
        }
    }
    @Override
    public void init(@NotNull Minecraft minecraft, int x, int y) {
        this.minecraft = minecraft;
        assert minecraft.player != null;
        this.recipeBook = minecraft.player.getRecipeBook();

        for(int i = 0; i < this.buttons.size(); ++i) {
            this.buttons.get(i).setPosition(x + 11 + 25 * (i % 5), y + 31 + 25 * (i / 5));
        }

        this.forwardButton = new StateSwitchingButton(x + 93, y + 137, 12, 17, false);
        this.forwardButton.initTextureValues(1, 208, 13, 18, DungeonRecipeBookComponent.RECIPE_BOOK_LOCATION);
        this.backButton = new StateSwitchingButton(x + 38, y + 137, 12, 17, true);
        this.backButton.initTextureValues(1, 208, 13, 18, DungeonRecipeBookComponent.RECIPE_BOOK_LOCATION);

    }
}
