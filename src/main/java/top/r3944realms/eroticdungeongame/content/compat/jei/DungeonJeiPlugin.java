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

package top.r3944realms.eroticdungeongame.content.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.client.gui.screens.DungeonCraftingScreen;
import top.r3944realms.eroticdungeongame.content.compat.jei.categorty.DungeonCraftingJeiCategory;
import top.r3944realms.eroticdungeongame.content.menu.DungeonCraftingMenu;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonRecipe;
import top.r3944realms.eroticdungeongame.content.register.EDGItems;
import top.r3944realms.eroticdungeongame.content.register.EDGMenuTypes;
import top.r3944realms.eroticdungeongame.content.register.EDGRecipeTypes;
import top.r3944realms.lib39.util.ILevelHelper;

import java.util.List;

@JeiPlugin
@SuppressWarnings("unused")
public class DungeonJeiPlugin implements IModPlugin {
    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return EroticDungeon.rl("jei_plugin");
    }

    @Override
    public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new DungeonCraftingJeiCategory(registration.getJeiHelpers().getGuiHelper()));
    }
    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registration) {
        Level level;
        if (ILevelHelper.getServerLevel() != null) {
            level = ILevelHelper.getServerLevel();
        } else if (ILevelHelper.getClientLevel() != null) {
            level = ILevelHelper.getClientLevel();
        } else throw new IllegalStateException("DungeonJeiPlugin doesn't have a level");
        RecipeManager recipeManager = level.getRecipeManager();
        List<DungeonRecipe> recipes = recipeManager.getAllRecipesFor(EDGRecipeTypes.DUNGEON_CRAFTING.get());
        registration.addRecipes(DungeonCraftingJeiCategory.DUNGEON_RECIPE_TYPE, recipes);
    }

    @Override
    public void registerGuiHandlers(@NotNull IGuiHandlerRegistration registration) {
        // 注册GUI交互器
        registration.addRecipeClickArea(DungeonCraftingScreen.class, 67, 36, 34, 13,
                DungeonCraftingJeiCategory.DUNGEON_RECIPE_TYPE);
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
        // 注册配方催化剂
        registration.addRecipeCatalyst(EDGItems.DUNGEON_CRAFTING_TABLE.get().getDefaultInstance(), DungeonCraftingJeiCategory.DUNGEON_RECIPE_TYPE);
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(DungeonCraftingMenu.class, EDGMenuTypes.DUNGEON_CRAFTING_MENU.get(), DungeonCraftingJeiCategory.DUNGEON_RECIPE_TYPE, 1, 9, 10, 36);
    }
}
