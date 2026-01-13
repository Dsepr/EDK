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

package top.r3944realms.eroticdungeongame.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.datagen.provider.*;
import top.r3944realms.eroticdungeongame.datagen.value.EDGBlockLootTables;
import top.r3944realms.eroticdungeongame.datagen.value.EDGLangKey;
import top.r3944realms.lib39.datagen.provider.SimpleLanguageProvider;
import top.r3944realms.lib39.datagen.provider.SimpleLootTableProvider;
import top.r3944realms.lib39.datagen.provider.SubProvidersWrapper;
import top.r3944realms.lib39.datagen.value.McLocale;

import java.util.concurrent.CompletableFuture;

public class EDGDataGenEvent {

    public static void gatherData(@NotNull GatherDataEvent event) {
        EroticDungeon.getLogger().info("GatherDataEvent thread: {}", Thread.currentThread().getName());
        DataGenerator gen = event.getGenerator();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        PackOutput packOutput = gen.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        gen.addProvider(true, new SimpleLanguageProvider(packOutput, EroticDungeon.MOD_ID, McLocale.EN_US, EDGLangKey.INSTANCE));
        gen.addProvider(true, new SimpleLanguageProvider(packOutput, EroticDungeon.MOD_ID, McLocale.ZH_CN, EDGLangKey.INSTANCE));
        gen.addProvider(true, new SimpleLanguageProvider(packOutput, EroticDungeon.MOD_ID, McLocale.ZH_TW, EDGLangKey.INSTANCE));
        gen.addProvider(true, new SimpleLanguageProvider(packOutput, EroticDungeon.MOD_ID, McLocale.LZH, EDGLangKey.INSTANCE));
        gen.addProvider(true, new EDGBlockModelProvider(packOutput, existingFileHelper));
        gen.addProvider(true, new EDGBlockStatesProvider(packOutput, existingFileHelper));
        gen.addProvider(true, new EDGItemModelProvider(packOutput, existingFileHelper));
        EDGBlockTagsProvider blockTagsProvider = new EDGBlockTagsProvider(packOutput, lookupProvider, existingFileHelper);
        gen.addProvider(true, blockTagsProvider);
        gen.addProvider(true, new EDGItemTagProvider(packOutput, lookupProvider, blockTagsProvider.contentsGetter(), existingFileHelper));
        gen.addProvider(true, new EDGSoundDefinitionsProvider(packOutput,existingFileHelper));
        gen.addProvider(true, new SimpleLootTableProvider(packOutput,
                new SubProvidersWrapper()
                        .addBlockEntry(new EDGBlockLootTables()))
        );
        gen.addProvider(true, new EDGRecipeProvider(packOutput));
        gen.addProvider(true, new EDGPoiTypeTagsProvider(packOutput, lookupProvider, existingFileHelper));
        gen.addProvider(true, new EDGAnimationProvider(gen));
        gen.addProvider(true, new EDGAnimationLayerProvider(gen));
    }

}
