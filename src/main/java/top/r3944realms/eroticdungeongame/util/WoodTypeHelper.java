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
import top.r3944realms.lib39.util.lang.Tuple;

import java.util.Map;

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
    public static final Map<WoodType, Tuple> WOOD_TYPE_LANG_MAP = Map.ofEntries(
            Map.entry(WoodType.OAK, Tuple.of("Oak",  "橡木", "橡木", "柞木")), //英文， 简体中文， 繁体中文（台湾），文言文
            Map.entry(WoodType.SPRUCE, Tuple.of("Spruce", "云杉木", "杉木", "雲杉")),
            Map.entry(WoodType.BIRCH, Tuple.of("Birch", "白桦木", "樺木", "白樺")),
            Map.entry(WoodType.ACACIA, Tuple.of("Acacia", "金合欢木", "相思木", "金合歡")),
            Map.entry(WoodType.CHERRY, Tuple.of("Cherry", "樱花木", "櫻花木", "櫻")),
            Map.entry(WoodType.JUNGLE, Tuple.of("Jungle", "丛林木", "叢林木", "叢林")),
            Map.entry(WoodType.DARK_OAK, Tuple.of("Dark Oak", "深色橡木", "黑橡木", "烏樫")),
            Map.entry(WoodType.CRIMSON, Tuple.of("Crimson", "绯红木", "緋紅木", "緋紅")),
            Map.entry(WoodType.WARPED, Tuple.of("Warped", "诡异木", "扭曲木", "詭譎")),
            Map.entry(WoodType.MANGROVE, Tuple.of("Mangrove", "红树木", "紅樹木", "紅樹")),
            Map.entry(WoodType.BAMBOO, Tuple.of("Bamboo", "竹", "竹", "竹"))
    );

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
    public static @NotNull String getWoodLog(@NotNull WoodType woodType) {
        return getWoodSpecialFullName(woodType);
    }

    public static @NotNull String getStrippedWoodName(@NotNull WoodType woodType) {
        return "stripped_" + getWoodSpecialFullName(woodType);
    }

    public static @NotNull String getWoodPlankName(@NotNull WoodType woodType) {
        return getWoodSimpleName(woodType) + "_planks";
    }


    public static @NotNull ResourceLocation getWoodLogRL(@NotNull WoodType woodType) {
        return EroticDungeon.mrl("block/" + getWoodLog(woodType));
    }

    public static @NotNull ResourceLocation getStrippedWoodRL(@NotNull WoodType woodType) {
        return EroticDungeon.mrl("block/" + getStrippedWoodName(woodType));
    }

    public static @NotNull ResourceLocation getWoodPlankRL(@NotNull WoodType woodType) {
        return EroticDungeon.mrl("block/" + getWoodPlankName(woodType));
    }

    public static @NotNull ResourceLocation getDirectlyWoodLogRL(@NotNull WoodType woodType) {
        return EroticDungeon.mrl("textures/block/" + getWoodLog(woodType) + ".png");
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
    public static Tuple getWoodNameTranslation(@NotNull WoodType woodType) {
       return WOOD_TYPE_LANG_MAP.get(woodType);
    }
}
