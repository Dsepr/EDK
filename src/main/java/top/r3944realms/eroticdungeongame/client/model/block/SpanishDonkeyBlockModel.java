/*
 *  Copyright 2025-2026 R3944Realms
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package top.r3944realms.eroticdungeongame.client.model.block;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.WoodType;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.block.blockentity.SpanishDonkeyBlockEntity;
import top.r3944realms.eroticdungeongame.util.WoodTypeHelper;

public class SpanishDonkeyBlockModel extends DefaultedBlockGeoModel<SpanishDonkeyBlockEntity> {
    public final ResourceLocation TEXTURE;
    public static final ResourceLocation PATH = EroticDungeon.rl("spanish_donkey");
    public SpanishDonkeyBlockModel(WoodType woodType) {
        super(PATH);
        TEXTURE = WoodTypeHelper.getDirectlyWoodPlankRL(woodType);
    }

    @Override
    public ResourceLocation getTextureResource(SpanishDonkeyBlockEntity animatable) {
        return TEXTURE;
    }
}
