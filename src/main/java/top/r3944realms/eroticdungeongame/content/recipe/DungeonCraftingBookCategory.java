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

package top.r3944realms.eroticdungeongame.content.recipe;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum DungeonCraftingBookCategory implements StringRepresentable {
    WOODEN_DEVICE("wooden_device"),
    METAL_DEVICE("metal_device"),
    OTHER_DEVICE("other_device"),
    EQUIPMENT("equipment"),
    MISC("misc")
    ;
    @SuppressWarnings("deprecation")
    public static final EnumCodec<DungeonCraftingBookCategory> CODEC = StringRepresentable.fromEnum(DungeonCraftingBookCategory::values);
    private final String name;

    DungeonCraftingBookCategory(String name) {
        this.name = name;
    }

    @Override
    public @NotNull String getSerializedName() {
        return name;
    }
}
