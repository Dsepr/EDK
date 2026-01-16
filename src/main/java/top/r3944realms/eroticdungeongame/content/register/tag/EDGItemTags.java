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

package top.r3944realms.eroticdungeongame.content.register.tag;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;

public class EDGItemTags {
    public static final TagKey<Item> SEAT =             tag("seat");
    public static final TagKey<Item>  CUFF_BED =        tag("cuff_bed");
    public static final TagKey<Item>  RACK =            tag("rack");
    public static final TagKey<Item>  X_CROSS =         tag("x_cross");
    public static final TagKey<Item>  PETRINE_CROSS =   tag("petrine_cross");
    public static final TagKey<Item>  CRUX =            tag("crux");
    public static final TagKey<Item>  SPANISH_DONKEY =  tag("spanish_donkey");
    public static final TagKey<Item>  PILLORY =         tag("pillory");
    public static final TagKey<Item>  WALL_RACK =       tag("wall_rack");
    public static final TagKey<Item>  CUFF_POLE =       tag("cuff_pole");
    public static final TagKey<Item>  PRONE_BENCH =     tag("prone_bench");
    public static final TagKey<Item>  HANGING_POST =    tag("hanging_post");
    private static @NotNull TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, EroticDungeon.rl(EroticDungeon.MOD_ID, "item/" + name));
    }
}
