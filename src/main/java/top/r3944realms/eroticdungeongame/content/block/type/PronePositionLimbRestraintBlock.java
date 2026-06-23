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

package top.r3944realms.eroticdungeongame.content.block.type;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.shapes.VoxelShape;
import top.r3944realms.eroticdungeongame.content.block.IColorBlock;
import top.r3944realms.eroticdungeongame.content.block.multiply.horizontal.HorizontalDoubleSeatBlock;
import top.r3944realms.eroticdungeongame.content.block.part.SeatPart;
import top.r3944realms.eroticdungeongame.util.ColorContent;
import top.r3944realms.lib39.util.shape.ShapeUtil;

import java.util.EnumMap;
import java.util.Map;

public class PronePositionLimbRestraintBlock extends HorizontalDoubleSeatBlock implements IColorBlock {
    public final ColorContent color;
    public static final Properties PROPERTIES = Properties.of().strength(0.8F).sound(SoundType.WOOL).ignitedByLava();

    public PronePositionLimbRestraintBlock(ColorContent color) {
        super(PROPERTIES);
        this.color = color;
    }

    @Override
    public void setupShape() {

        VoxelShape head = ShapeUtil.builder()
                .addPixelBox(7.5, 6.775, 7.8, 8.75, 7.775, 16.05)
                .addPixelBox(5.025, 6.9125, 9.75, 10.95, 7.49375, 10.35)
                .addPixelBox(5.65, 7.04375, 12.3, 10.325, 7.45625, 12.9)
                .addPixelBox(7.5, 0.25, 16, 8.75, 2.25, 17.25)
                .addPixelBox(0, 0, 0, 16, 0.25, 16)
                .build();
        VoxelShape foot = ShapeUtil.builder()
                .addPixelBox(0, 0, 0, 16, 0.25, 5)
                .addPixelBox(5.175, 5.6, 1, 10.8, 6.95, 2.25)
                .addPixelBox(7.5, 4.975, 0, 8.75, 11.975, 1.25)
                .build();

        Map<Direction, VoxelShape> headMap = ShapeUtil.createUniformDirectionMap(head);
        Map<Direction, VoxelShape> footMap = ShapeUtil.createUniformDirectionMap(foot);


        EnumMap<SeatPart, Map<Direction, VoxelShape>> shapes = new EnumMap<>(SeatPart.class);

        shapes.put(SeatPart.HEAD, headMap);
        shapes.put(SeatPart.FOOT, footMap);

        setPartMap(shapes);
    }

    @Override
    public ColorContent getColor() {
        return color;
    }
}
