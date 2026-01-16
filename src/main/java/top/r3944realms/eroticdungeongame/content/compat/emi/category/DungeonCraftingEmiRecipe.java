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

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiTexture;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.compat.emi.DungeonEmiPlugin;
import top.r3944realms.eroticdungeongame.content.compat.emi.widget.DungeonCraftingNoSlotWidget;

import java.util.List;

@SuppressWarnings("ClassCanBeRecord")
public class DungeonCraftingEmiRecipe implements EmiRecipe {
    private static final ResourceLocation CRAFTING_TABLE_LOCATION = EroticDungeon.rl("textures/gui/container/dungeon_crafting_table.png");
    private static final EmiTexture DUNGEON_CRAFTING = new EmiTexture(CRAFTING_TABLE_LOCATION, 29, 16, 116, 54);
    private final ResourceLocation id;
    private final List<EmiStack> outputs;
    private final List<EmiIngredient> inputs;

    public DungeonCraftingEmiRecipe(ResourceLocation id, List<EmiIngredient> inputs, List<EmiStack> outputs) {
        this.id = id;
        this.inputs = inputs;
        this.outputs = outputs;
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return DungeonEmiPlugin.DUNGEON_CRAFTING;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return inputs;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return outputs;
    }

    @Override
    public boolean supportsRecipeTree() {
        return true;
    }

    @Override
    public int getDisplayWidth() {
        return 116;
    }

    @Override
    public int getDisplayHeight() {
        return 54;
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(DUNGEON_CRAFTING, 0, 0);
        int borderSlotSize = 18;
        for (int row = 0; row <= 2; ++row) {
            for (int column = 0; column <= 2; ++column) {
                int inputIndex = row * 3 + column;
                widgets.add(new DungeonCraftingNoSlotWidget(getInput(inputs, inputIndex), column * borderSlotSize, row * borderSlotSize));
            }
        }
        DungeonCraftingNoSlotWidget widget = new DungeonCraftingNoSlotWidget(outputs.get(0), 90, 14);
        widget.large(true);
        widget.recipeContext(this);
        widgets.add(widget);

    }

    private EmiIngredient getInput(@NotNull List<EmiIngredient> inputs, int index) {
        if (index < inputs.size()) {
            return inputs.get(index);
        }
        return EmiStack.EMPTY;
    }
}
