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
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.shapes.VoxelShape;
import top.r3944realms.eroticdungeongame.content.block.IWoodTypeBlock;
import top.r3944realms.eroticdungeongame.content.block.multiply.vertical.VerticalTripleSeatBlock;
import top.r3944realms.eroticdungeongame.content.block.part.AdvanceSeatPart;
import top.r3944realms.eroticdungeongame.content.block.part.SeatPart;
import top.r3944realms.lib39.util.shape.ShapeUtil;

import java.util.EnumMap;
import java.util.Map;

public class HangingPostBlock extends VerticalTripleSeatBlock implements IWoodTypeBlock {
    private final WoodType woodType;
    public HangingPostBlock(WoodType woodType) {
        super(PROPERTIES);
        this.woodType = woodType;
    }

    @Override
    public void setupShape() {
        VoxelShape middleAndFoot = ShapeUtil.builder()
                .addPixelBox(6, 0, 12, 10, 16, 16)
                .build();
        VoxelShape head = ShapeUtil.builder()
                .addPixelBox(6, 0, 12, 10, 11, 16)
                .addPixelBox(6, 9, 0, 10, 11, 12)
                .build();
        Map<Direction, VoxelShape> mf = ShapeUtil.createUniformDirectionMap(middleAndFoot);
        EnumMap<AdvanceSeatPart, Map<Direction, VoxelShape>> shapes = new EnumMap<>(AdvanceSeatPart.class);
        shapes.put(AdvanceSeatPart.FOOT, mf);
        shapes.put(AdvanceSeatPart.MIDDLE, mf);
        shapes.put(AdvanceSeatPart.HEAD, ShapeUtil.createUniformDirectionMap(head));
        this.shapeMap = shapes;
    }

    @Override
    public WoodType getWoodType() {
        return woodType;
    }
}
