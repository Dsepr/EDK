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

import net.minecraft.world.level.block.state.properties.WoodType;
import org.jetbrains.annotations.NotNull;

public class WoodTypeHelper {
    public static @NotNull String getWoodName(@NotNull WoodType woodType) {
        String wood = woodType.name();
        if (woodType.equals(WoodType.CRIMSON) || woodType.equals(WoodType.WARPED)) {
            wood += "_stem";
        } else if(woodType.equals(WoodType.BAMBOO)) {
            wood += "_block";
        }
        else wood += "_log";
        return wood;
    }
}
