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

import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.block.type.*;
import top.r3944realms.eroticdungeongame.content.register.EDGBlocks;
import top.r3944realms.lib39.datagen.provider.subprovider.BlockLootTables;

public class EDGBlockLootTables extends BlockLootTables {
    public EDGBlockLootTables() {
        dropSelf(EDGBlocks.IRON_CAGE);
        for (RackBlock rackBlock : EDGBlocks.getRackBlocks()) {
            dropSelf(rackBlock);
        }
        for (CuffBedBlock cuffedBlock : EDGBlocks.getCuffedBlocks()) {
            dropSelf(cuffedBlock);
        }
        for (CruxBlock cruxBlock : EDGBlocks.getCruxBlocks()) {
            dropSelf(cruxBlock);
        }
        for (PetrineCrossBlock petrineCrossBlock : EDGBlocks.getPetrineCrossBlocks()) {
            dropSelf(petrineCrossBlock);
        }
        for (XCrossBlock xCrossBlock : EDGBlocks.getXCrossBlocks()) {
            dropSelf(xCrossBlock);
        }
        for (SpanishDonkeyBlock spanishDonkeyBlock : EDGBlocks.getSpanishDonkeyBlocks()) {
            dropSelf(spanishDonkeyBlock);
        }
        for (PilloryBlock pilloryBlock : EDGBlocks.getPilloryBlocks()) {
            dropSelf(pilloryBlock);
        }
        for (WallRackBlock wallRackBlock : EDGBlocks.getWallRackBlocks()) {
            dropSelf(wallRackBlock);
        }
        for (ProneBenchBlock proneBenchBlock : EDGBlocks.getProneBenchBlocks()) {
            dropSelf(proneBenchBlock);
        }
        for (CuffPoleBlock cuffPoleBlock : EDGBlocks.getCuffPoleBlocks()) {
            dropSelf(cuffPoleBlock);
        }
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return EDGBlocks.BLOCKS.getEntries().stream().map(RegistryObject::get)::iterator;
    }
}
