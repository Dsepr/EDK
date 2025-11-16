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

package top.r3944realms.eroticdungeongame.datagen.value;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public enum ColorContent implements StringRepresentable {
    WHITE("white"),
    ORANGE("orange"),
    MAGENTA("magenta"),
    LIGHT_BLUE("light_blue"),
    YELLOW("yellow"),
    LIME("lime"),
    PINK("pink"),
    GRAY("gray"),
    LIGHT_GRAY("light_gray"),
    CYAN("cyan"),
    PURPLE("purple"),
    BLUE("blue"),
    BROWN("brown"),
    GREEN("green"),
    RED("red"),
    BLACK("black");

    private final String name;

    ColorContent(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    // 获取所有颜色名称的列表
    public static final List<String> COLORS = Arrays.stream(values())
            .map(ColorContent::getName)
            .collect(Collectors.toList());

    // 获取所有枚举值的列表
    public static final List<ColorContent> VALUES = List.of(values());

    // 通过名称获取枚举
    public static ColorContent byName(String name) {
        return Arrays.stream(values())
                .filter(color -> color.name.equals(name))
                .findFirst()
                .orElse(WHITE); // 默认返回白色
    }

    @Override
    public @NotNull String getSerializedName() {
        return name;
    }

    @Contract(pure = true)
    @Override
    public @NotNull String toString() {
        return getSerializedName();
    }
}
