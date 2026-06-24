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

package top.r3944realms.eroticdungeongame.datagen.provider;

import net.minecraft.data.DataGenerator;
import top.leisuretimedock.animationcore.animation.data.ACAnimationLayerProvider;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.animation.EDGDeviceAnimations;

public class EDGAnimationLayerProvider extends ACAnimationLayerProvider {
    public EDGAnimationLayerProvider(DataGenerator generator) {
        super(generator, EroticDungeon.MOD_ID);
    }

    @Override
    protected LayerBuilder createLayerData() {
        return LayerBuilder.create()
                .addBaseLayer(EDGDeviceAnimations.EQUIP_LAYER, Integer.MAX_VALUE - 1)
                .addBaseLayer(EDGDeviceAnimations.DEVICE_LAYER, Integer.MAX_VALUE);
    }
}
