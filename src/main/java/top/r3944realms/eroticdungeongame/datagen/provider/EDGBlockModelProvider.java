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
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.generators.BlockModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.datagen.value.ColorContent;

public class EDGBlockModelProvider extends BlockModelProvider {

    public EDGBlockModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, EroticDungeon.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        generateCuffBedModels();
    }
    private void generateCuffBedModels() {
        for (String color : ColorContent.COLORS) {
            // 生成床头部模型
            createCuffBedHeadModel(color);
            // 生成床脚部模型
            createCuffBedFootModel(color);
        }
    }

    private void createCuffBedHeadModel(String color) {
        ResourceLocation rl = EroticDungeon.rl("block/bed/" + color);
        getBuilder("block/cuff_bed/" + color + "_head")
                .parent(getExistingFile(EroticDungeon.rl("block/base_cuff_bed_head")))
                .texture("2", rl)
                .texture("particle", rl)
                .ao(false);
    }
    private void createCuffBedFootModel(String color) {
        ResourceLocation rl = EroticDungeon.rl("block/bed/" + color);
        getBuilder("block/cuff_bed/" + color + "_foot")
                .parent(getExistingFile(EroticDungeon.rl("block/base_cuff_bed_foot")))
                .texture("2", rl)
                .texture("particle", rl)
                .ao(false);

    }
}
