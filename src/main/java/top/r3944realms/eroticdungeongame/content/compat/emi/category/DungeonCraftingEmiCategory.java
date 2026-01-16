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

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.register.EDGItems;

public class DungeonCraftingEmiCategory extends EmiRecipeCategory {
    public static final ResourceLocation UID = EroticDungeon.rl("dungeon_crafting_table");
    public DungeonCraftingEmiCategory() {
        super(UID, (draw, x, y, delta) -> {});
    }
    @Override
    public void render(GuiGraphics draw, int x, int y, float delta) {
        draw.renderItem(EDGItems.DUNGEON_CRAFTING_TABLE.get().getDefaultInstance(), x, y);
    }

    @Override
    public void renderSimplified(GuiGraphics draw, int x, int y, float delta) {
        draw.renderItem(EDGItems.DUNGEON_CRAFTING_TABLE.get().getDefaultInstance(), x, y);
    }
}
