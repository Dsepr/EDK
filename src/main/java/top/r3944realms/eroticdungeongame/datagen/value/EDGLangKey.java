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

package top.r3944realms.eroticdungeongame.datagen.value;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Unmodifiable;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.block.type.*;
import top.r3944realms.eroticdungeongame.content.register.EDGBlocks;
import top.r3944realms.eroticdungeongame.content.register.EDGItems;
import top.r3944realms.eroticdungeongame.content.register.EDGSoundEvents;
import top.r3944realms.eroticdungeongame.util.WoodTypeHelper;
import top.r3944realms.lib39.datagen.value.ILangKeyValue;
import top.r3944realms.lib39.datagen.value.ILangKeyValueCollection;
import top.r3944realms.lib39.datagen.value.LangKeyValue;
import top.r3944realms.lib39.datagen.value.ModPartEnum;
import top.r3944realms.lib39.util.lang.Pair;
import top.r3944realms.lib39.util.lang.Tuple;

import java.util.ArrayList;
import java.util.List;

public enum EDGLangKey implements ILangKeyValueCollection {
    INSTANCE;
    /**
     * The Lang key values.
     */
    final List<LangKeyValue> langKeyValues = new ArrayList<>();
    EDGLangKey () {
        initLangKeyValues();
    }

    public void initLangKeyValues() {
        initKey();
        initEntityKeyValues();
        initBlockAndBlockItemLangKeyValues();
    }

    private void initKey() {
        addLang(
                LangKeyValue.ofKey(EroticDungeon.MOD_ID + ".name", ModPartEnum.DEFAULT,
                        "Erotic Dungeon", "地牢游戏", "地牢游戲", "牢戯"
                )
        );
        addLang(
                LangKeyValue.ofSupplier(EDGItems.WHIP, ModPartEnum.ITEM,
                        "Whip", "鞭子", "鞭子", "鞭"
                )
        );
        addLang(
                LangKeyValue.ofKey(EDGSoundEvents.getSubTitleTranslateKey("lock"), ModPartEnum.SOUND,
                        "Lock", "上锁", "上鎖", "鎖"
                )
        );
        addLang(
                LangKeyValue.ofKey(EDGSoundEvents.getSubTitleTranslateKey("unlock"), ModPartEnum.SOUND,
                        "Unlock", "解锁", "解鎖", "解"
                )
        );
        addLang(
                LangKeyValue.ofKey(EDGSoundEvents.getSubTitleTranslateKey("whip"), ModPartEnum.SOUND,
                        "Whip Hit", "鞭子击打", "鞭子擊打", "鞭擊"
                )
        );
        addLang(
                LangKeyValue.ofKey(ModPartEnum.ENCHANTMENT.getFullKey(EroticDungeon.MOD_ID, "carrot_and_stick"), ModPartEnum.ENCHANTMENT,
                        "Carrot And Stick", "恩威并施", "恩威並施", "恩威並施"
                )
        );
        LangKeyValue dungeonTable = LangKeyValue.ofSupplier(EDGBlocks.DUNGEON_CRAFTING_TABLE, ModPartEnum.BLOCK,
                "Dungeon Crafting Table", "地牢工作台", "地牢工作台", "牢戯製物案"
        );
        addLang(
                LangKeyValue.ofKey("stat."+ EroticDungeon.MOD_ID + ".interact_with_dungeon_crafting_table", ModPartEnum.DESCRIPTION,
                        "Interactions with Dungeon Crafting Table", "与地牢工作台交互", "與地牢工作台交互", "操持地牢造物案"

                )
        );
        addLang(
                LangKeyValue.copyOf(EDGItems.DUNGEON_CRAFTING_TABLE, ModPartEnum.ITEM,
                        dungeonTable
                )
        );
        addLang(
                LangKeyValue.copyOf(ModPartEnum.CONTAINER.getFullKey(EroticDungeon.MOD_ID, "crafting_table"), ModPartEnum.CONTAINER,
                        dungeonTable
                )
        );
        addLang(
                LangKeyValue.copyOf("emi.category." + EroticDungeon.MOD_ID + ".dungeon_crafting_table", ModPartEnum.TITLE,
                        dungeonTable
                )
        );
        addLang(
                LangKeyValue.ofKey("entity.minecraft.villager." + EroticDungeon.MOD_ID + ".dungeon_craftsman", ModPartEnum.ENTITY,
                        "Dungeon Craftsman", "地牢工匠", "地牢工匠" ,"牢戯匠"
                )
        );

    }
    private void initEntityKeyValues() {
        addLang(
                LangKeyValue.ofKey(ModPartEnum.ENTITY.getFullKey(EroticDungeon.MOD_ID, "seat"), ModPartEnum.ENTITY,
                    "Seat", "座椅", "座椅", "座"
                )
        );
    }

    private void initBlockAndBlockItemLangKeyValues() {
        for (RackBlock rackBlock : EDGBlocks.getRackBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(rackBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> rackBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Rack",
                    woodNameTranslation.get(1) + "拉肢架",
                    woodNameTranslation.get(2) + "拉肢架",
                    woodNameTranslation.get(3) + "拉肢架"
            );
            addLang(keyValue);
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.RACK_ITEMS.get(rackBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (CuffBedBlock cuffedBlock : EDGBlocks.getCuffedBlocks()) {
            Tuple colorNameTranslation = ColorContent.getColorNameTranslation(cuffedBlock.getColor());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> cuffedBlock, ModPartEnum.BLOCK,
                    colorNameTranslation.get(0) + " Cuff Bed",
                    colorNameTranslation.get(1) + "拘束床",
                    colorNameTranslation.get(2) + "拘束床",
                    colorNameTranslation.get(3) + "拘束床"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.CUFF_BED_ITEMS.get(cuffedBlock.getColor()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (CruxBlock cruxBlock : EDGBlocks.getCruxBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(cruxBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> cruxBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Crux",
                    woodNameTranslation.get(1) + "十字架",
                    woodNameTranslation.get(2) + "十字架",
                    woodNameTranslation.get(3) + "十字架"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.CRUX_ITEMS.get(cruxBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (PetrineCrossBlock petrineCrossBlock : EDGBlocks.getPetrineCrossBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(petrineCrossBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> petrineCrossBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Petrine Cross",
                    woodNameTranslation.get(1) + "彼得十字架",
                    woodNameTranslation.get(2) + "彼得十字架",
                    woodNameTranslation.get(3) + "十字架"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.PETRINE_CROSS_ITEMS.get(petrineCrossBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (XCrossBlock xCrossBlock : EDGBlocks.getXCrossBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(xCrossBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> xCrossBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " X Cross",
                    woodNameTranslation.get(1) + "X形十字架",
                    woodNameTranslation.get(2) + "X形十字架",
                    woodNameTranslation.get(3) + "乂形架"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.X_CROSS_ITEMS.get(xCrossBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (SpanishDonkeyBlock spanishDonkeyBlock : EDGBlocks.getSpanishDonkeyBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(spanishDonkeyBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> spanishDonkeyBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Spanish Donkey",
                    woodNameTranslation.get(1) + "木马",
                    woodNameTranslation.get(2) + "木馬",
                    woodNameTranslation.get(3) + "木驢"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.SPANISH_DONKEY_ITEMS.get(spanishDonkeyBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (PilloryBlock pilloryBlock : EDGBlocks.getPilloryBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(pilloryBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> pilloryBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Pillory",
                    woodNameTranslation.get(1) + "颈手枷",
                    woodNameTranslation.get(2) + "頸手枷",
                    woodNameTranslation.get(3) + "枷鎖"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.PILLORY_ITEMS.get(pilloryBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (WallRackBlock wallRackBlock : EDGBlocks.getWallRackBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(wallRackBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> wallRackBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Wall Rack",
                    woodNameTranslation.get(1) + "壁挂拉肢架",
                    woodNameTranslation.get(2) + "壁掛拉肢架",
                    woodNameTranslation.get(3) + "牆架"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.WALL_RACK_ITEMS.get(wallRackBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }

        for (HangingPostBlock hangingPostBlock : EDGBlocks.getHangingPostBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(hangingPostBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> hangingPostBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Hanging Post",
                    woodNameTranslation.get(1) + "悬挂架",
                    woodNameTranslation.get(2) + "懸挂架",
                    woodNameTranslation.get(3) + "絞刑架"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.HANGING_POST_ITEMS.get(hangingPostBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (ProneBenchBlock proneBenchBlock : EDGBlocks.getProneBenchBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(proneBenchBlock.getWoodType());
            Tuple colorNameTranslation = ColorContent.getColorNameTranslation(proneBenchBlock.getColor());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> proneBenchBlock, ModPartEnum.BLOCK,
                    colorNameTranslation.get(0) + " " + woodNameTranslation.get(0) + " Prone Bench",
                    "" + colorNameTranslation.get(1) + woodNameTranslation.get(1) + "俯卧凳",
                    "" + colorNameTranslation.get(2) + woodNameTranslation.get(2) + "俯卧凳",
                    "" + colorNameTranslation.get(3) + woodNameTranslation.get(3) + "刑凳"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.PRONE_BENCH_ITEMS.get(Pair.of(proneBenchBlock.getColor(), proneBenchBlock.getWoodType())), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        for (CuffPoleBlock cuffPoleBlock : EDGBlocks.getCuffPoleBlocks()) {
            Tuple woodNameTranslation = WoodTypeHelper.getWoodNameTranslation(cuffPoleBlock.getWoodType());
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    () -> cuffPoleBlock, ModPartEnum.BLOCK,
                    woodNameTranslation.get(0) + " Cuff Pole",
                    woodNameTranslation.get(1) + "锁链柱",
                    woodNameTranslation.get(2) + "鎖鏈柱",
                    woodNameTranslation.get(3) + "刑柱"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGItems.CUFF_POLE_ITEMS.get(cuffPoleBlock.getWoodType()), ModPartEnum.ITEM,
                            keyValue
                    )
            );
        }
        {
            LangKeyValue keyValue = LangKeyValue.ofSupplier(
                    EDGItems.IRON_CAGE_ITEM, ModPartEnum.ITEM,
                    "Iron Cage", "铁笼", "鐵籠", "籠"
            );
            addLang(
                    keyValue
            );
            addLang(
                    LangKeyValue.copyOf(
                            EDGBlocks.IRON_CAGE, ModPartEnum.BLOCK,
                            keyValue
                    )
            );
        }
    }

    @Contract(pure = true)
    @Override
    public @Unmodifiable List<? extends ILangKeyValue> getValues() {
        return List.copyOf(langKeyValues);
    }

    /**
     * Add lang.
     *
     * @param keyValue the key value
     */
    public void addLang(LangKeyValue keyValue) {
        langKeyValues.add(keyValue);
    }

    /**
     * Clear.
     */
    public void clear() {
        langKeyValues.clear();
    }
}
