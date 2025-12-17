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

package top.r3944realms.eroticdungeongame.content.block.type;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.shapes.VoxelShape;
import top.r3944realms.eroticdungeongame.content.block.multiply.horizontal.HorizontalTripleSeatBlock;
import top.r3944realms.eroticdungeongame.content.block.part.AdvanceSeatPart;
import top.r3944realms.lib39.util.shape.ShapeUtil;

import java.util.EnumMap;
import java.util.Map;

public class RackBlock extends HorizontalTripleSeatBlock {
    private final WoodType woodType;
    private static final BlockBehaviour.Properties PROPERTIES = BlockBehaviour.Properties.of()
            .strength(2.0f)
            .explosionResistance(3.0f)
            .sound(SoundType.WOOD)
            .noOcclusion();
    public RackBlock(WoodType woodType) {
        super(PROPERTIES);
        this.woodType = woodType;
    }

    public WoodType getWoodType() {
        return woodType;
    }

    @Override
    public void setupShape() {
        VoxelShape foot = ShapeUtil.builder()
                .addPixelBox(0, 8, 0, 16, 10, 16)
                .addPixelBox(0, 0, 11, 2, 8, 13)
                .addPixelBox(14, 0, 11, 16, 8, 13)
                .addPixelBox(0, 10, 11, 2, 17, 16)
                .addPixelBox(14, 10, 11, 16, 17, 16)
                .build();
        VoxelShape middle = ShapeUtil.builder()
                .addPixelBox(0, 8, 0, 16, 10, 16)
                .build();
        VoxelShape head = ShapeUtil.builder()
                .addPixelBox(0, 8, 0, 16, 10, 16)     // 顶部平板
                .addPixelBox(0, 0, 4, 2, 8, 6)        // 左下立柱
                .addPixelBox(14, 0, 4, 16, 8, 6)      // 右下立柱
                .addPixelBox(0, 10, 4, 2, 17, 6)      // 左上立柱
                .addPixelBox(14, 10, 4, 16, 17, 6)    // 右上立柱
                .addPixelBox(7, 10, 4, 9, 15, 6)      // 中间立柱
                .addPixelBox(2, 15, 4, 14, 17, 6)     // 顶部横梁
                .build();
        EnumMap<AdvanceSeatPart, Map<Direction, VoxelShape>> shapes = new EnumMap<>(AdvanceSeatPart.class);
        shapes.put(AdvanceSeatPart.HEAD, ShapeUtil.createUniformDirectionMap(head));
        shapes.put(AdvanceSeatPart.MIDDLE, ShapeUtil.createUniformDirectionMap(middle));
        shapes.put(AdvanceSeatPart.FOOT, ShapeUtil.createUniformDirectionMap(foot));
        this.shapeMap = shapes;
    }
}
