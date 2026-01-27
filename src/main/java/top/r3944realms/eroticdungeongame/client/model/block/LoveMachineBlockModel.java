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
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.block.blockentity.LoveMachineBlockEntity;

public class LoveMachineBlockModel extends DefaultedBlockGeoModel<LoveMachineBlockEntity> {
    public static final ResourceLocation PATH = EroticDungeon.rl("love_machine");
    public final ResourceLocation MODEL_RL;
    public LoveMachineBlockModel(String type) {
        super(PATH);
        MODEL_RL = EroticDungeon.rl("geo/block/" + type + "_love_machine.geo.json");
    }

    @Override
    public ResourceLocation getModelResource(LoveMachineBlockEntity animatable) {
        return MODEL_RL;
    }
}
