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

package top.r3944realms.eroticdungeongame.client.model.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.WoodType;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.client.model.block.SpanishDonkeyBlockModel;
import top.r3944realms.eroticdungeongame.content.item.SpanishDonkeyItem;
import top.r3944realms.eroticdungeongame.util.WoodTypeHelper;

public class SpanishDonkeyItemModel extends DefaultedItemGeoModel<SpanishDonkeyItem> {
    public final ResourceLocation TEXTURE;
    public static final ResourceLocation ANIMATION = EroticDungeon.rl("animations/block/spanish_donkey.animation.json");
    public static final ResourceLocation MODEL = EroticDungeon.rl("geo/block/spanish_donkey.geo.json");

    public SpanishDonkeyItemModel(WoodType woodType) {
        super(SpanishDonkeyBlockModel.PATH);
        TEXTURE = WoodTypeHelper.getDirectlyWoodPlankRL(woodType);// 给直接的贴图

    }

    @Override
    public ResourceLocation getModelResource(SpanishDonkeyItem animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(SpanishDonkeyItem animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(SpanishDonkeyItem animatable) {
        return ANIMATION;
    }
}
