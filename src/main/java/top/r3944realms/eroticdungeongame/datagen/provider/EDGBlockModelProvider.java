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
        generateCruxModels();
        generateXCrossModels();
        generatePetrineCrossModels();
        generateSpanishDonkeyModels();
        generatePilloryModels();
    }
    protected void generateSpanishDonkeyModels() {
        for (WoodType woodType : WoodTypeHelper.SUPPORTED_WOOD_TYPES) {
            createSpanishDonkeyModel(woodType);
        }
    }
    protected void generateRackModels() {
        for (WoodType woodType : WoodTypeHelper.SUPPORTED_WOOD_TYPES) {
            createRackHeadModel(woodType);
            createRackMiddleModel(woodType);
            createRackFootModel(woodType);
        }
    }
    protected void generateCuffBedModels() {
        for (String color : ColorContent.COLORS) {
            createCuffBedHeadModel(color);
            createCuffBedFootModel(color);
        }
    }
    protected void generateXCrossModels() {
        for (WoodType woodType : WoodTypeHelper.SUPPORTED_WOOD_TYPES) {
           createXCrossHeadModel(woodType);
           createXCrossFootModel(woodType);
        }
    }

    protected void generatePilloryModels() {
        for (WoodType woodType : WoodTypeHelper.SUPPORTED_WOOD_TYPES) {
            createPilloryClosedHeadModel(woodType);
            createPilloryOpenedHeadModel(woodType);
            createPilloryFootModel(woodType);
        }
    }
    /*Spanish Donkey*/
    //============= BEGIN
    private void createSpanishDonkeyModel(WoodType woodType) {
        ResourceLocation texture = WoodTypeHelper.getWoodPlankRL(woodType);
        getBuilder("block/spanish_donkey/" + woodType.name())
                .parent(getExistingFile(EroticDungeon.rl("block/spanish_donkey")))
                .texture("wood", texture)
                .ao(false);
    }
    //============= END

    /*Cuff Bed*/
    //============= BEGIN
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
    //============= END

    /*Rack*/
    //============= BEGIN
    private void createRackHeadModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getStrippedWoodRL(wood);
        getBuilder("block/rack/" + woodString + "_head")
                .parent(getExistingFile(EroticDungeon.rl("block/base_rack_head")))
                .texture("wood", rl)
                .ao(false);
    }

    private void createRackMiddleModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getStrippedWoodRL(wood);
        getBuilder("block/rack/" + woodString + "_middle")
                .parent(getExistingFile(EroticDungeon.rl("block/base_rack_middle")))
                .texture("wood", rl)
                .ao(false);

    }

    private void createRackFootModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getStrippedWoodRL(wood);
        getBuilder("block/rack/" + woodString + "_foot")
                .parent(getExistingFile(EroticDungeon.rl("block/base_rack_foot")))
                .texture("wood", rl)
                .ao(false);
    }
    //============= END

    /*X Cross*/
    //============= BEGIN
    private void createXCrossHeadModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getStrippedWoodRL(wood);
        getBuilder("block/x_cross/" + woodString + "_head")
                .parent(getExistingFile(EroticDungeon.rl("block/base_x_cross_head")))
                .texture("wood", rl)
                .ao(false);
    }

    private void createXCrossFootModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getStrippedWoodRL(wood);
        getBuilder("block/x_cross/" + woodString + "_foot")
                .parent(getExistingFile(EroticDungeon.rl("block/base_x_cross_foot")))
                .texture("wood", rl)
                .ao(false);

    }
    //============= END

    /*Petrine Cross*/
    //============= BEGIN
    private void generatePetrineCrossModels() {
        for (WoodType woodType : WoodTypeHelper.SUPPORTED_WOOD_TYPES) {
            createPetrineCrossHeadModel(woodType);
            createPetrineCrossFootLeftModel(woodType);
            createPetrineCrossFootRightModel(woodType);
            createPetrineCrossFootMiddleModel(woodType);
        }
    }

    private void createPetrineCrossFootLeftModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder("block/petrine_cross/" + woodString + "_foot_left")
                .parent(getExistingFile(EroticDungeon.rl("block/base_petrine_cross_foot_left")))
                .texture("wood", rl)
                .ao(false);
    }

    private void createPetrineCrossFootRightModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder("block/petrine_cross/" + woodString + "_foot_right")
                .parent(getExistingFile(EroticDungeon.rl("block/base_petrine_cross_foot_right")))
                .texture("wood", rl)
                .ao(false);
    }

    private void createPetrineCrossFootMiddleModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder("block/petrine_cross/" + woodString + "_foot_middle")
                .parent(getExistingFile(EroticDungeon.rl("block/base_petrine_cross_foot_middle")))
                .texture("wood", rl)
                .ao(false);
    }

    private void createPetrineCrossHeadModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder("block/petrine_cross/" + woodString + "_head")
                .parent(getExistingFile(EroticDungeon.rl("block/base_petrine_cross_head")))
                .texture("wood", rl)
                .ao(false);
    }
    //============= END

    /*Crux*/
    //============= BEGIN
    private void generateCruxModels() {
        for (WoodType woodType : WoodTypeHelper.SUPPORTED_WOOD_TYPES) {
            createCruxFootModel(woodType);
            createCruxHeadRightModel(woodType);
            createCruxHeadLeftModel(woodType);
            createCruxHeadMiddleModel(woodType);
        }
    }

    private void createCruxHeadLeftModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder("block/crux/" + woodString + "_head_left")
                .parent(getExistingFile(EroticDungeon.rl("block/base_crux_head_left")))
                .texture("wood", rl)
                .ao(false);
    }

    private void createCruxHeadRightModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder("block/crux/" + woodString + "_head_right")
                .parent(getExistingFile(EroticDungeon.rl("block/base_crux_head_right")))
                .texture("wood", rl)
                .ao(false);
    }

    private void createCruxHeadMiddleModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder("block/crux/" + woodString + "_head_middle")
                .parent(getExistingFile(EroticDungeon.rl("block/base_crux_head_middle")))
                .texture("wood", rl)
                .ao(false);
    }

    private void createCruxFootModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder("block/crux/" + woodString + "_foot")
                .parent(getExistingFile(EroticDungeon.rl("block/base_crux_foot")))
                .texture("wood", rl)
                .ao(false);
    }
    //============= END


    /*Pillory*/
    //============= BEGIN
    private void createPilloryOpenedHeadModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder("block/pillory/" + woodString + "_head_opened")
                .parent(getExistingFile(EroticDungeon.rl("block/base_pillory_head_opened")))
                .texture("wood", rl)
                .ao(false);
    }

    private void createPilloryClosedHeadModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder("block/pillory/" + woodString + "_head_closed")
                .parent(getExistingFile(EroticDungeon.rl("block/base_pillory_head_closed")))
                .texture("wood", rl)
                .ao(false);
    }

    private void createPilloryFootModel(WoodType wood) {
        String woodString = WoodTypeHelper.getWoodSimpleName(wood);
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder("block/pillory/" + woodString + "_foot")
                .parent(getExistingFile(EroticDungeon.rl("block/base_pillory_foot")))
                .texture("wood", rl)
                .ao(false);

    }
    //============= END
}
