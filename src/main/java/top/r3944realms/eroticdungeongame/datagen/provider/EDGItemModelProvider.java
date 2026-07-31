/*
 *  Copyright 2025-2026 R3944Realms
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */

package top.r3944realms.eroticdungeongame.datagen.provider;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.core.register.EDGItems;
import top.r3944realms.eroticdungeongame.util.ColorContent;
import top.r3944realms.eroticdungeongame.util.WoodTypeHelper;

public class EDGItemModelProvider extends ItemModelProvider {
    public EDGItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, EroticDungeon.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        generateWhipItemModel();
        generateColorModels();
        generateIronCageItemModel();
        generateAllWoodenItemModels();
        generateSpanishDonkeyItemModels();
        generateDungeonCraftingTableItemModel();
        generateLoveMachineItemItemModel();
        generatePronePositionLimbRestraintModels();
        generateKneelDisplayRackRestraintModels();
        creatWhiteConicalPaperHatModel();
    }

    protected void generateWhipItemModel() {
        getBuilder("whip")
                .texture("layer0", "item/whip")
                .parent(getExistingFile(EroticDungeon.mrl("item/handheld")));
    }

    protected void generateDungeonCraftingTableItemModel() {
        getBuilder("dungeon_crafting_table")
                .parent(getExistingFile(EroticDungeon.rl("block/dungeon_crafting_table")));
    }

    protected void generateIronCageItemModel() {
        getBuilder("iron_cage")
                .parent(getExistingFile(EroticDungeon.rl("block/iron_cage")));
    }

    protected void generateLoveMachineItemItemModel() {
        getBuilder("end_rod_love_machine")
                .parent(getExistingFile(EroticDungeon.rl("block/love_machine")));
        getBuilder("lightning_rod_love_machine")
                .parent(getExistingFile(EroticDungeon.rl("block/love_machine")));
    }

    protected void generateSpanishDonkeyItemModels() {
        for (WoodType woodType : WoodTypeHelper.SUPPORTED_WOOD_TYPES){
            getBuilder(woodType.name() + "_spanish_donkey")
                    .parent(getExistingFile(EroticDungeon.rl("block/spanish_donkey/" + woodType.name())));
        }
    }

    protected void generateColorModels() {
        for (String color : ColorContent.COLORS) {
            // 为每种颜色的床物品创建模型
            createCuffBedItemModel(color);
            createDisplayRackItemModel(color);
            createGlassDisplayRackItemModel(color);
        }
        createGlassDisplayRackItemModel();
    }

    protected void generateAllWoodenItemModels() {
        for (WoodType woodType : WoodTypeHelper.SUPPORTED_WOOD_TYPES) {
            createXCrossItemModel(woodType);
            createPetrineCrossItemModel(woodType);
            createCruxItemModel(woodType);
            createRackItemModel(woodType);
            createPilloryItemModel(woodType);
            createWallRackItemModel(woodType);
            createCuffPoleItemModel(woodType);
            createHangingPostItemModel(woodType);
            for (String color : ColorContent.COLORS) {
                createProneBenchItemModel(color, woodType);
            }
            createSignArmorModel(woodType);
        }
    }

    private void creatWhiteConicalPaperHatModel() {
        basicItem(EDGItems.WHITE_CONICAL_PAPER_HAT.get());
    }

    private void createCuffPoleItemModel(@NotNull WoodType wood) {
        String itemName = wood.name() + "_cuff_pole";
        ResourceLocation rl = WoodTypeHelper.getWoodLogRL(wood);
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("item/base_cuff_pole")))
                .texture("wood", rl);
    }
    private void createProneBenchItemModel(@NotNull String color, @NotNull WoodType wood) {
        String itemName =  color + "_" + wood.name() + "_prone_bench";
        ResourceLocation woodRl = WoodTypeHelper.getStrippedWoodRL(wood);
        ResourceLocation woolRl = EroticDungeon.mrl("block/" + color + "_wool");
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("block/base_prone_bench")))
                .texture("wool", woolRl)
                .texture("wood", woodRl);
    }

    private void createRackItemModel(@NotNull WoodType wood) {
        String itemName = wood.name() + "_rack";
        ResourceLocation rl = WoodTypeHelper.getStrippedWoodRL(wood);
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("item/base_rack")))
                .texture("wood", rl);
    }

    private void createCuffBedItemModel(String color) {
        String itemName = color + "_cuff_bed";
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("item/base_cuff_bed")))
                .texture("bed", EroticDungeon.rl("block/bed/" + color));
    }

    private void createDisplayRackItemModel(String color) {
        String itemName = color + "_display_rack";
        ResourceLocation woolRl = EroticDungeon.mrl("block/" + color + "_wool");
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("item/base_display_rack")))
                .texture("wool", woolRl);
    }

    private void createGlassDisplayRackItemModel() {
        createGlassDisplayRackItemModel(null);
    }

    private void createGlassDisplayRackItemModel(@Nullable String color) {
        if (color != null) {
            String itemName = color + "_stained_glass_display_rack";
            getBuilder(itemName)
                    .parent(getExistingFile(EroticDungeon.rl("item/base_glass_display_rack")))
                    .renderType("translucent")
                    .texture("glass", EroticDungeon.mrl("block/" + color + "_stained_glass"));
        } else {
            getBuilder("glass_display_rack")
                    .parent(getExistingFile(EroticDungeon.rl("item/base_glass_display_rack")))
                    .texture("glass", EroticDungeon.mrl("block/glass"));
        }
    }

    private void createXCrossItemModel(@NotNull WoodType wood) {
        String itemName = wood.name() + "_x_cross";
        ResourceLocation rl = WoodTypeHelper.getStrippedWoodRL(wood);
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("item/base_x_cross")))
                .texture("wood", rl);
    }

    private void createCruxItemModel(@NotNull WoodType wood) {
        String itemName = wood.name() + "_crux";
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("item/base_crux")))
                .texture("wood", rl);
    }

    private void createPetrineCrossItemModel(@NotNull WoodType wood) {
        String itemName = wood.name() + "_petrine_cross";
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("item/base_petrine_cross")))
                .texture("wood", rl);
    }

    private void createHangingPostItemModel(@NotNull WoodType wood) {
        String itemName = wood.name() + "_hanging_post";
        ResourceLocation rl = WoodTypeHelper.getStrippedWoodRL(wood);
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("item/base_hanging_post")))
                .texture("wood", rl);
    }

    private void createPilloryItemModel(@NotNull WoodType wood) {
        String itemName = wood.name() + "_pillory";
        ResourceLocation rl = WoodTypeHelper.getWoodPlankRL(wood);
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("item/base_pillory")))
                .texture("wood", rl);
    }

    private void createWallRackItemModel(@NotNull WoodType wood) {
        String itemName = wood.name() + "_wall_rack";
        ResourceLocation woodPlankRL = WoodTypeHelper.getWoodPlankRL(wood);
        ResourceLocation woodLogRL = WoodTypeHelper.getWoodLogRL(wood);
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("item/base_wall_rack")))
                .texture("plank", woodPlankRL)
                .texture("wood", woodLogRL);
    }

    private void createSignArmorModel(@NotNull WoodType type) {
        String itemName = type.name() + "_sign_armor";
        ResourceLocation signRL = EroticDungeon.rl("item/sign/" + type.name());
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("item/base_sign_armor")));
    }

    /*Prone Position Limb Restraint Items*/
    //============= BEGIN
    protected void generatePronePositionLimbRestraintModels() {
        for (String color : ColorContent.COLORS) {
            createPronePositionLimbRestraintItemModel(color);
        }
    }

    private void createPronePositionLimbRestraintItemModel(String color) {
        ResourceLocation woolRl = EroticDungeon.mrl("block/" + color + "_wool");
        getBuilder("item/" + color + "_prone_position_limb_restraint")
                .parent(getExistingFile(EroticDungeon.rl("item/base_prone_position_limb_restraint")))
                .texture("wool", woolRl);
    }
    //============= END

    /*Kneel Displayer Rack Items*/
    //============= BEGIN
    protected void generateKneelDisplayRackRestraintModels() {
        for (String color : ColorContent.COLORS) {
            createKneelDisplayRackItemModel(color);
        }
    }

    private void createKneelDisplayRackItemModel(String color) {
        ResourceLocation woolRl = EroticDungeon.mrl("block/" + color + "_wool");
        getBuilder("item/" + color + "_kneel_display_rack")
                .parent(getExistingFile(EroticDungeon.rl("item/base_kneel_display_rack")))
                .texture("wool", woolRl);
    }
    //============= END
}
