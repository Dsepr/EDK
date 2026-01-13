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

package top.r3944realms.eroticdungeongame.content.register;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import top.r3944realms.eroticdungeongame.EroticDungeon;

public class EDGParticleTypes {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, EroticDungeon.MOD_ID);
    // 注册自定义竖向横扫粒子
    public static final RegistryObject<SimpleParticleType> VERTICAL_WHIP_SWEEP =
            PARTICLE_TYPES.register("vertical_whip_sweep",
                    () -> new SimpleParticleType(true));

    // 注册自定义鞭痕粒子
    public static final RegistryObject<SimpleParticleType> WHIP_SCAR =
            PARTICLE_TYPES.register("whip_scar",
                    () -> new SimpleParticleType(true));
    public static void register(IEventBus bus) {
        PARTICLE_TYPES.register(bus);
    }
}
