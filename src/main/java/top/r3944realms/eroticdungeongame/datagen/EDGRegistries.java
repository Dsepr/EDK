package top.r3944realms.eroticdungeongame.datagen;

import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import top.r3944realms.eroticdungeongame.content.EDGDamageTypes;

public class EDGRegistries {
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
            .add(Registries.DAMAGE_TYPE, EDGDamageTypes::bootstrap)
            ;
}