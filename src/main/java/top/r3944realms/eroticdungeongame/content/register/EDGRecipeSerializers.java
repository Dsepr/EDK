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

package top.r3944realms.eroticdungeongame.content.register;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonShapedRecipe;
import top.r3944realms.eroticdungeongame.content.recipe.DungeonShapelessRecipe;

public class EDGRecipeSerializers {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, EroticDungeon.MOD_ID);

    public static final RegistryObject<RecipeSerializer<DungeonShapedRecipe>> SHAPED_DUNGEON_RECIPE = RECIPE_SERIALIZERS.register(
            "dungeon_shaped_recipe", DungeonShapedRecipe.Serializer::new
    );
    public static final RegistryObject<RecipeSerializer<DungeonShapelessRecipe>> DUNGEON_SHAPELESS_RECIPE = RECIPE_SERIALIZERS.register(
            "dungeon_shapeless_recipe", DungeonShapelessRecipe.Serializer::new
    );

    public static void register(IEventBus eventBus) {
        RECIPE_SERIALIZERS.register(eventBus);
    }
}
