/*
 * *
 *  * Copyright (c) 2025 R3944Realms. All rights reserved.
 *  *
 *  * This work is licensed under the Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License.
 *  * To view a copy of this license, visit http://creativecommons.org/licenses/by-nc-sa/4.0/
 *  * or send a letter to Creative Commons, PO Box 1866, Mountain View, CA 94042, USA.
 *  *
 *  * 本作品采用知识共享署名-非商业性使用-相同方式共享 4.0 国际许可协议进行许可。
 *
 */

package top.r3944realms.eroticdungeongame.util;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.WoodType;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;

public class WoodTypeHelper {
    public static WoodType[] SUPPORTED_WOOD_TYPES = new WoodType[] {
        WoodType.OAK,
        WoodType.SPRUCE,
        WoodType.BIRCH,
        WoodType.ACACIA,
        WoodType.CHERRY,
        WoodType.JUNGLE,
        WoodType.DARK_OAK,
        WoodType.CRIMSON,
        WoodType.WARPED,
        WoodType.MANGROVE,
        WoodType.BAMBOO,
    };

    public static @NotNull String getWoodSpecialFullName(@NotNull WoodType woodType) {
        String wood = woodType.name();
        if (woodType.equals(WoodType.CRIMSON) || woodType.equals(WoodType.WARPED)) {
            wood += "_stem";
        } else if(woodType.equals(WoodType.BAMBOO)) {
            wood += "_block";
        }
        else wood += "_log";
        return wood;
    }
    public static @NotNull String getStrippedWoodName(@NotNull WoodType woodType) {
        return "stripped_" + getWoodSpecialFullName(woodType);
    }
    public static @NotNull String getWoodPlankName(@NotNull WoodType woodType) {
        return getWoodSimpleName(woodType) + "_planks";
    }

    public static @NotNull ResourceLocation getStrippedWoodRL(@NotNull WoodType woodType) {
        return EroticDungeon.mrl("block/" + getStrippedWoodName(woodType));
    }

    public static @NotNull ResourceLocation getWoodPlankRL(@NotNull WoodType woodType) {
        return EroticDungeon.mrl("block/" + getWoodPlankName(woodType));
    }

    public static @NotNull ResourceLocation getDirectlyStrippedWoodRL(@NotNull WoodType woodType) {
        return EroticDungeon.mrl("textures/block/" + getStrippedWoodName(woodType) + ".png");
    }

    public static @NotNull ResourceLocation getDirectlyWoodPlankRL(@NotNull WoodType woodType) {
        return EroticDungeon.mrl("textures/block/" + getWoodPlankName(woodType) + ".png");
    }

    public static @NotNull String getWoodSimpleName(@NotNull WoodType woodType) {
        return woodType.name();
    }
}
