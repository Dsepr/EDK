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

public enum DungeonRecipeCategory {
    MAIN_WOODEN_DEVICES("main_wooden_devices"),
    MAIN_COLORFUL_DEVICE("main_colorful_devices"),
    MIXIN_WOODEN_AND_COLOR_DEVICES("mixin_wooden_and_color_devices"),
    METAL_DEVICES("metal_devices"),
    OTHER_DEVICES("other_devices"),
    COMBAT("combat"),
    TOOLS("tools"),
    MISC("misc")
    ;
    private final String recipeFolderName;

    private DungeonRecipeCategory(String recipeFolderName) {
        this.recipeFolderName = recipeFolderName;
    }

    public String getFolderName() {
        return this.recipeFolderName;
    }
}
