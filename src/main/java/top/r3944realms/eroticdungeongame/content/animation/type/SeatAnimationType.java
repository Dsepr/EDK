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

package top.r3944realms.eroticdungeongame.content.animation.type;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.block.IronCageBlock;

public enum SeatAnimationType implements IAnimationType {
    CUFF_BED(0, "cuff_bed", "edg_cuff_bed"),
    IRON_CAGE(1, "iron_cage", "edg_iron_cage"),
    RACK(2, "rack", "edg_rack"),
    ;
    private final String typeName;
    private final String animationName;
    private final int animationId;
    SeatAnimationType(int animationId, String typeName, String animationName) {
        this.typeName = typeName;
        this.animationId = animationId;
        this.animationName = animationName;
    }

    @Override
    public String getTypeName() {
        return typeName;
    }

    @Contract(pure = true)
    @Override
    public @NotNull String getAnimationName() {
        return animationName;
    }

    @Override
    public int getAnimalId() {
        return animationId;
    }

}
