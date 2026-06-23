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
import top.r3944realms.eroticdungeongame.content.block.multiply.vertical.VerticalDoubleSeatBlock;
import top.r3944realms.eroticdungeongame.content.block.part.SeatPart;
import top.r3944realms.lib39.util.shape.ShapeUtil;

import java.util.EnumMap;
import java.util.Map;

public class KneelDisplayRackBlock extends VerticalDoubleSeatBlock {

    public static final Properties PROPERTIES = Properties.of().strength(1.8F).sound(SoundType.STONE).ignitedByLava();
    public KneelDisplayRackBlock() {
        super(PROPERTIES);
    }

    @Override
    public void setupShape() {
        VoxelShape head = ShapeUtil.builder()
                .addPixelBox(7, 3, 11, 9, 8, 13)
                .addPixelBox(15, 7, 8, 19, 8, 9)
                .addPixelBox(19, 7, 3, 20, 8, 9)
                .addPixelBox(14, 7, 3, 15, 8, 9)
                .addPixelBox(15, 7, 3, 19, 8, 4)
                .addPixelBox(-3, 7, 8, 1, 8, 9)
                .addPixelBox(1, 7, 3, 2, 8, 9)
                .addPixelBox(-4, 7, 3, -3, 8, 9)
                .addPixelBox(-3, 7, 3, 1, 8, 4)
                .addPixelBox(12, 4.5, 1, 13, 5, 11)
                .addPixelBox(4, 4.5, 10, 12, 5, 11)
                .addPixelBox(4, 4.5, 1, 12, 5, 2)
                .addPixelBox(3, 4.5, 1, 4, 5, 11)
                .addPixelBox(-2, 7, 11, 0, 8, 13)
                .addPixelBox(16, 7, 11, 18, 8, 13)
                .addPixelBox(0, 7, 11, 7, 8, 13)
                .addPixelBox(11.575, 7.524999999999999, 11, 13.05, 8.225000000000001, 13)
                .addPixelBox(2.2, 7.600000000000001, 11, 3.675, 8.3, 13)
                .addPixelBox(-2, 7, 9, 0, 8, 11)
                .addPixelBox(16, 7, 9, 18, 8, 11)
                .addPixelBox(3, 8, 11, 12, 9, 13)
                .addPixelBox(9, 7, 11, 16, 8, 13)
                .build();

        VoxelShape foot = ShapeUtil.builder()
                .addPixelBox(7, 2, 9, 9, 16, 11)
                .addPixelBox(1, 0, 1, 15, 2, 15)
                .build();

        Map<Direction, VoxelShape> headMap = ShapeUtil.createUniformDirectionMap(head);
        Map<Direction, VoxelShape> footMap = ShapeUtil.createUniformDirectionMap(foot);

        EnumMap<SeatPart, Map<Direction, VoxelShape>> shapes = new EnumMap<>(SeatPart.class);

        shapes.put(SeatPart.HEAD, headMap);
        shapes.put(SeatPart.FOOT, footMap);

        setPartMap(shapes);
    }
}
