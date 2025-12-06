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
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.client.model.block.IronCageBlockModel;
import top.r3944realms.eroticdungeongame.content.item.IronCageItem;

public class IronCageItemModel extends DefaultedItemGeoModel<IronCageItem> {
    public static final ResourceLocation TEXTURE = EroticDungeon.rl("textures/block/iron_cage.png");
    public static final ResourceLocation ANIMATION = EroticDungeon.rl("animations/block/iron_cage.animation.json");
    public static final ResourceLocation MODEL = EroticDungeon.rl("geo/block/iron_cage.geo.json");

    public IronCageItemModel() {
        super(IronCageBlockModel.PATH);
    }

    @Override
    public ResourceLocation getModelResource(IronCageItem animatable) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(IronCageItem animatable) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(IronCageItem animatable) {
        return ANIMATION;
    }
}
