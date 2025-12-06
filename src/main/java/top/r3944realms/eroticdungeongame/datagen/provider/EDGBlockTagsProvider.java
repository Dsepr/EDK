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

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.block.AbstractSeatBlock;
import top.r3944realms.eroticdungeongame.content.register.EDGBlocks;

import java.util.concurrent.CompletableFuture;

public class EDGBlockTagsProvider extends BlockTagsProvider {
    public static final TagKey<Block> CARRYON_BLACKLIST =
            TagKey.create(ForgeRegistries.BLOCKS.getRegistryKey(),
                    EroticDungeon.rl("carryon", "block_blacklist"));

    public EDGBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                                @Nullable ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider,
                EroticDungeon.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.@NotNull Provider provider) {
        // 遍历所有注册的方块，找出座位方块
        for (RegistryObject<Block> blockObject : EDGBlocks.BLOCKS.getEntries()) {
            Block block = blockObject.get();

            // 检查是否是座位方块（根据你的类层次结构）
            if (block instanceof AbstractSeatBlock) {

                // 添加到 CarryOn 黑名单
                tag(CARRYON_BLACKLIST)
                        .add(block)
                        .replace(false);

            }
        }
    }
}
