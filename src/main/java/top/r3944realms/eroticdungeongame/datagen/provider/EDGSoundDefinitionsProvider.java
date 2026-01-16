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

package top.r3944realms.eroticdungeongame.datagen.provider;

import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.SoundDefinition;
import net.minecraftforge.common.data.SoundDefinitionsProvider;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.register.EDGSoundEvents;

public class EDGSoundDefinitionsProvider extends SoundDefinitionsProvider {
    public EDGSoundDefinitionsProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, EroticDungeon.MOD_ID, helper);
    }

    public SoundDefinition getSoundDefinition(String subTitle, SoundDefinition.Sound... sounds) {
        return SoundDefinition.definition().subtitle(subTitle).with(sounds);
    }

    @Override
    public void registerSounds() {
        add(
                EDGSoundEvents.LOCKING,
                getSoundDefinition(EDGSoundEvents.getSubTitleTranslateKey("lock"),
                        sound(EDGSoundEvents.RL_LOCKING, SoundDefinition.SoundType.SOUND))
        );
        add(
                EDGSoundEvents.UNLOCKING,
                getSoundDefinition(EDGSoundEvents.getSubTitleTranslateKey("unlock"),
                        sound(EDGSoundEvents.RL_UNLOCKING, SoundDefinition.SoundType.SOUND))
        );
        add(
                EDGSoundEvents.WHIP,
                getSoundDefinition(EDGSoundEvents.getSubTitleTranslateKey("whip"),
                        sound(EDGSoundEvents.RL_WHIP, SoundDefinition.SoundType.SOUND)
                )
        );
    }
}
