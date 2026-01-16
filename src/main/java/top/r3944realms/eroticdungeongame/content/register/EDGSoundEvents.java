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

package top.r3944realms.eroticdungeongame.content.register;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import top.r3944realms.eroticdungeongame.EroticDungeon;

public class EDGSoundEvents {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, EroticDungeon.MOD_ID);
    public static final ResourceLocation RL_LOCKING = EroticDungeon.rl("lock/lock");
    public static final ResourceLocation RL_UNLOCKING = EroticDungeon.rl("lock/unlock");
    public static final ResourceLocation RL_WHIP = EroticDungeon.rl("whip");

    public static final RegistryObject<SoundEvent> LOCKING = registerSound("lock");
    public static final RegistryObject<SoundEvent> UNLOCKING = registerSound("unlock");
    public static final RegistryObject<SoundEvent> WHIP = registerSound("whip");

    private static RegistryObject<SoundEvent> registerSound(String name) {
        ResourceLocation location = EroticDungeon.rl(name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(location));
    }
    public static void register(IEventBus bus) {
        SOUND_EVENTS.register(bus);
    }
    public static String getSubTitleTranslateKey(String name) {
        return "sound." + EroticDungeon.MOD_ID + ".subtitle." + name;
    }
}
