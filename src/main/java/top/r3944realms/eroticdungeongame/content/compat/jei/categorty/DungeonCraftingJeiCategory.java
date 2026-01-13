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

package top.r3944realms.eroticdungeongame.content.compat.jei.categorty;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonRecipe;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonShapedRecipe;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonShapelessRecipe;
import top.r3944realms.eroticdungeongame.content.register.EDGItems;

import java.util.Arrays;

public class DungeonCraftingJeiCategory implements IRecipeCategory<DungeonRecipe> {
    public static final ResourceLocation UID = EroticDungeon.rl("dungeon_crafting_table");
    private static final MutableComponent TITLE = Component.translatable("container.eroticdungeongame.crafting_table");
    private static final ResourceLocation SLOT = EroticDungeon.rl("textures/gui/container/dungeon_slot.png");
    private static final ResourceLocation CRAFTING_TABLE_LOCATION = EroticDungeon.rl("textures/gui/container/dungeon_crafting_table.png");

    private final IDrawable bgDraw;
    private final IDrawable slotDraw;
    private final IDrawable icon;
    public static final RecipeType<DungeonRecipe> DUNGEON_RECIPE_TYPE =
            new RecipeType<>(UID, DungeonRecipe.class);

    public DungeonCraftingJeiCategory(IGuiHelper helper) {
        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(EDGItems.DUNGEON_CRAFTING_TABLE.get()));
        this.bgDraw = helper.createDrawable(CRAFTING_TABLE_LOCATION,29, 16, 116, 54);
        this.slotDraw = helper.createDrawable(SLOT, 0, 0, 25,25);
    }
    @Override
    public @NotNull RecipeType<DungeonRecipe> getRecipeType() {
        return DUNGEON_RECIPE_TYPE;
    }

    @Override
    public @NotNull Component getTitle() {
        return TITLE;
    }

    @SuppressWarnings("removal")
    @Override
    public @Nullable IDrawable getBackground() {
        return bgDraw;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull DungeonRecipe recipe, @NotNull IFocusGroup focuses) {
        NonNullList<Ingredient> ingredients = recipe.getIngredients();
        ItemStack resultStack = recipe.getOutput();
        if(recipe instanceof DungeonShapedRecipe || recipe instanceof DungeonShapelessRecipe){
            int borderSlotSize = 18;
            for (int row = 0; row <= 2; ++row) {//0 1
                for (int column = 0; column <= 2; ++column) {
                    int inputIndex = row * 3 + column;
                    if (inputIndex < ingredients.size()) {
                        builder.addSlot(RecipeIngredientRole.INPUT, (column * borderSlotSize) + 1, (row * borderSlotSize) + 1)
                                .addItemStacks(Arrays.asList(ingredients.get(inputIndex).getItems()));
                    }
                }
            }
            builder.addSlot(RecipeIngredientRole.OUTPUT, 94, 20)
                    .addItemStack(resultStack);
            if(recipe instanceof DungeonShapelessRecipe) builder.setShapeless();
        }
    }
}
