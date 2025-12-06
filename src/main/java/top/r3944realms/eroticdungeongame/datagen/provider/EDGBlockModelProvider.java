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
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.client.model.generators.BlockModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.datagen.value.ColorContent;
import top.r3944realms.eroticdungeongame.util.WoodTypeHelper;

public class EDGBlockModelProvider extends BlockModelProvider {

    public EDGBlockModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, EroticDungeon.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        generateCuffBedModels();
        generateRackModels();
    }
    private void generateRackModels() {
        for (WoodType woodType : WoodType.values().toList()) {
            createRackHeadModel(woodType);
            createRackMiddleModel(woodType);
            createRackFootModel(woodType);
        }
    }
    private void generateCuffBedModels() {
        for (String color : ColorContent.COLORS) {
            createCuffBedHeadModel(color);
            createCuffBedFootModel(color);
        }
    }

    private void createCuffBedHeadModel(String color) {
        ResourceLocation rl = EroticDungeon.rl("block/bed/" + color);
        getBuilder("block/cuff_bed/" + color + "_head")
                .parent(getExistingFile(EroticDungeon.rl("block/base_cuff_bed_head")))
                .texture("bed", rl)
                .ao(false);
    }
    private void createCuffBedFootModel(String color) {
        ResourceLocation rl = EroticDungeon.rl("block/bed/" + color);
        getBuilder("block/cuff_bed/" + color + "_foot")
                .parent(getExistingFile(EroticDungeon.rl("block/base_cuff_bed_foot")))
                .texture("bed", rl)
                .ao(false);

    }
    private void createRackHeadModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodName(wood);
        ResourceLocation rl = EroticDungeon.mrl("block/stripped_" + woodString);
        getBuilder("block/rack/" + woodString + "_head")
                .parent(getExistingFile(EroticDungeon.rl("block/rack_head")))
                .texture("wood", rl)
                .ao(false);
    }
    private void createRackMiddleModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodName(wood);
        ResourceLocation rl = EroticDungeon.mrl("block/stripped_" + woodString);
        getBuilder("block/rack/" + woodString + "_middle")
                .parent(getExistingFile(EroticDungeon.rl("block/rack_middle")))
                .texture("wood", rl)
                .ao(false);

    }
    private void createRackFootModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodName(wood);
        ResourceLocation rl = EroticDungeon.mrl("block/stripped_" + woodString);
        getBuilder("block/rack/" + woodString + "_foot")
                .parent(getExistingFile(EroticDungeon.rl("block/rack_foot")))
                .texture("wood", rl)
                .ao(false);
    }
}
