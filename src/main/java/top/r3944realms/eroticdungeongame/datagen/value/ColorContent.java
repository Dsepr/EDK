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
import top.r3944realms.lib39.util.lang.Tuple;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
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
    public final static Map<ColorContent, Tuple> COLOR_LANG_MAP =  Map.ofEntries(
            Map.entry(WHITE, Tuple.of("White", "白色", "白色", "白")),
            Map.entry(ORANGE, Tuple.of("Orange", "橙色", "橙色", "橙")),
            Map.entry(MAGENTA, Tuple.of("Magenta", "品红色", "洋紅色", "紫紅")),
            Map.entry(LIGHT_BLUE, Tuple.of("Light Blue", "淡蓝色", "淡藍色", "淺藍")),
            Map.entry(YELLOW, Tuple.of("Yellow", "黄色", "黃色", "黃")),
            Map.entry(LIME, Tuple.of("Lime", "黄绿色", "萊姆色", "青檸")),
            Map.entry(PINK, Tuple.of("Pink", "粉红色", "粉紅色", "粉紅")),
            Map.entry(GRAY, Tuple.of("Gray", "灰色", "灰色", "灰")),
            Map.entry(LIGHT_GRAY, Tuple.of("Light Gray", "淡灰色", "淡灰色", "淺灰")),
            Map.entry(CYAN, Tuple.of("Cyan", "青色", "青色", "青")),
            Map.entry(PURPLE, Tuple.of("Purple", "紫色", "紫色", "紫")),
            Map.entry(BLUE, Tuple.of("Blue", "蓝色", "藍色", "藍")),
            Map.entry(BROWN, Tuple.of("Brown", "棕色", "棕色", "棕")),
            Map.entry(GREEN, Tuple.of("Green", "绿色", "綠色", "綠")),
            Map.entry(RED, Tuple.of("Red", "红色", "紅色", "紅")),
            Map.entry(BLACK, Tuple.of("Black", "黑色", "黑色", "黑"))
    );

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

    public static Tuple getColorNameTranslation(ColorContent color) {
        return COLOR_LANG_MAP.get(color);
    }
}
