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
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.datagen.value.ColorContent;

public class EDGItemModelProvider extends ItemModelProvider {
    public EDGItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, EroticDungeon.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        generateCuffBedItemModels();
    }
    private void generateCuffBedItemModels() {
        for (String color : ColorContent.COLORS) {
            // 为每种颜色的床物品创建模型
            createCuffBedItemModel(color);
        }
    }

    private void createCuffBedItemModel(String color) {
        String itemName = color + "_cuff_bed";

        // 使用完整的床模型作为物品模型
        getBuilder(itemName)
                .parent(getExistingFile(EroticDungeon.rl("item/base_cuff_bed")))
                .texture("2", EroticDungeon.rl("block/bed/" + color));
    }
}
