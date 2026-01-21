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
