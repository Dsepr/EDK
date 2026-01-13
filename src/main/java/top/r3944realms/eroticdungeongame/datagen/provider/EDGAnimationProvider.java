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

package top.r3944realms.eroticdungeongame.datagen.provider;


import net.minecraft.data.DataGenerator;
import net.minecraft.world.phys.Vec3;
import top.leisuretimedock.animationcore.animation.data.AnimationDataBuilder;
import top.leisuretimedock.animationcore.animation.data.GenericAnimationData;
import top.leisuretimedock.animationcore.animation.data.util.ACAnimationProvider;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.animation.EDGAnimation;

import java.util.function.Consumer;


public class EDGAnimationProvider extends ACAnimationProvider {
    public EDGAnimationProvider(DataGenerator generator) {
        super(generator, EroticDungeon.MOD_ID);
    }

    @Override
    protected void registerAnimations(Consumer<GenericAnimationData> consumer) {
        GenericAnimationData cuff_bed = AnimationDataBuilder
                .create(EDGAnimation.CUFF_BED.getDefaultRL())
                .withName("cuff_bed")
                .withHeightModifier(0.25f)
                .withCamPitch(-90.0f)   // 垂直旋转（向上看90度）
                .addCamPosOffset(new Vec3(0, -0.75, -1)) // 向后移动1格
                .withCamPosOffsetRelative(true)
                .buildGeneric();
        consumer.accept(cuff_bed);

        GenericAnimationData prone_bench = AnimationDataBuilder
                .create(EDGAnimation.PRONE_BENCH.getDefaultRL())
                .withName("prone_bench")
                .withHeightModifier(0.35f)
                .withCamPitch(90.0f)
                .addCamPosOffset(new Vec3(0, -0.75, 0.75))
                .withCamPosOffsetRelative(true).buildGeneric();
        consumer.accept(prone_bench);

        GenericAnimationData iron_cage = AnimationDataBuilder
                .create(EDGAnimation.IRON_CAGE.getDefaultRL())
                .withName("iron_cage")
                .addCamPosOffset(new Vec3(0, 0, 0.75))
                .withCamPosOffsetRelative(true)
                .buildGeneric();
        consumer.accept(iron_cage);

        GenericAnimationData spanishDonkeyUp = AnimationDataBuilder
                .create(EDGAnimation.SPANISH_DONKEY.getDefaultRL())
                .withName("spanish_donkey_up")
                .addCamPosOffset(new Vec3(0, 0, 0.75))
                .withHeightModifier(0.75f)
                .buildGeneric();
        GenericAnimationData spanishDonkeyUpWithRoute = AnimationDataBuilder
                .create(EDGAnimation.SPANISH_DONKEY.getVarietyRL(2))
                .withName("spanish_donkey_up_with_route")
                .addCamPosOffset(new Vec3(0, 0, 0.75))
                .withHeightModifier(0.75f)
                .buildGeneric();

        GenericAnimationData spanishDonkeyChangeRoute = AnimationDataBuilder
                .create(EDGAnimation.SPANISH_DONKEY.getVarietyRL(3))
                .withName("spanish_donkey_change_route")
                .addCamPosOffset(new Vec3(0, 0, 0.75))
                .withHeightModifier(0.75f)
                .buildGeneric();
        GenericAnimationData spanishDonkeyChangeNotRoute = AnimationDataBuilder
                .create(EDGAnimation.SPANISH_DONKEY.getVarietyRL(4))
                .withName("spanish_donkey_change_not_route")
                .addCamPosOffset(new Vec3(0, 0, 0.75))
                .withHeightModifier(0.75f)
                .buildGeneric();

        consumer.accept(spanishDonkeyUp);
        consumer.accept(spanishDonkeyUpWithRoute);
        consumer.accept(spanishDonkeyChangeRoute);
        consumer.accept(spanishDonkeyChangeNotRoute);

        GenericAnimationData crux = AnimationDataBuilder
                .create(EDGAnimation.CRUX.getDefaultRL())
                .withName("crux")
                .buildGeneric();
        consumer.accept(crux);

        GenericAnimationData cuffPole = AnimationDataBuilder
                .create(EDGAnimation.CUFF_POLE.getDefaultRL())
                .withName("cuff_pole")
                .buildGeneric();
        consumer.accept(cuffPole);

        GenericAnimationData hangingPost = AnimationDataBuilder
                .create(EDGAnimation.HANGING_POST.getDefaultRL())
                .withName("hanging_post")
                .addCamPosOffset(new Vec3(0, 1.0, 0))
                .buildGeneric();
        consumer.accept(hangingPost);

        GenericAnimationData petrineCross = AnimationDataBuilder
                .create(EDGAnimation.PETRINE_CROSS.getDefaultRL())
                .withName("petrine_cross")
                .buildGeneric();
        consumer.accept(petrineCross);

        GenericAnimationData pillory = AnimationDataBuilder
                .create(EDGAnimation.PILLORY.getDefaultRL())
                .withName("pillory")
                .withHeightModifier(0.65f)
                .withCamPitch(90.0f)
                .buildGeneric();
        consumer.accept(pillory);

        GenericAnimationData rack = AnimationDataBuilder
                .create(EDGAnimation.RACK.getDefaultRL())
                .withName("rack")
                .withHeightModifier(0.25f)
                .withCamPitch(-90.0f)
                .addCamPosOffset(new Vec3(0, -0.75, -1)) // 向后移动1格
                .buildGeneric();
        consumer.accept(rack);

        GenericAnimationData xCross = AnimationDataBuilder
                .create(EDGAnimation.X_CROSS.getDefaultRL())
                .withName("x_cross")
                .buildGeneric();
        consumer.accept(xCross);

        GenericAnimationData wallRack = AnimationDataBuilder
                .create(EDGAnimation.WALL_RACK.getDefaultRL())
                .withName("wall_rack")
                .buildGeneric();
        consumer.accept(wallRack);
    }
}
