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

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.block.IColorBlock;
import top.r3944realms.eroticdungeongame.content.block.blockentity.KneelDisplayRackBlockEntity;
import top.r3944realms.eroticdungeongame.content.block.multiply.vertical.VerticalDoubleSeatBlock;
import top.r3944realms.eroticdungeongame.content.block.part.SeatPart;
import top.r3944realms.eroticdungeongame.core.register.EDGBlockEntities;
import top.r3944realms.eroticdungeongame.util.ColorContent;
import top.r3944realms.lib39.util.shape.ShapeUtil;

import java.util.EnumMap;
import java.util.Map;

public class KneelDisplayRackBlock extends VerticalDoubleSeatBlock implements IColorBlock {

    public static final Properties PROPERTIES = Properties.of().strength(1.8F).sound(SoundType.STONE).ignitedByLava();

    public final ColorContent color;

    @Override
    public ColorContent getColor() {
        return color;
    }

    public KneelDisplayRackBlock(ColorContent color) {
        super(PROPERTIES);
        this.color = color;
    }

    @Override
    public void setupShape() {
        VoxelShape head = ShapeUtil.builder()
                .addShape(
                        ShapeUtil.builder()
                                .addPixelBox(7, -1, 11, 9, 4, 13)
                                .build()
                )
                .addShape(
                        ShapeUtil.builder()
                                .addPixelBox(15, 3, 8, 19, 4, 9)
                                .addPixelBox(19, 3, 3, 20, 4, 9)
                                .addPixelBox(14, 3, 3, 15, 4, 9)
                                .addPixelBox(15, 3, 3, 19, 4, 4)
                                .build()
                )
                .addShape(
                        ShapeUtil.builder()
                                .addPixelBox(-3, 3, 8, 1, 4, 9)
                                .addPixelBox(1, 3, 3, 2, 4, 9)
                                .addPixelBox(-4, 3, 3, -3, 4, 9)
                                .addPixelBox(-3, 3, 3, 1, 4, 4)
                                .build()
                )
                .addShape(
                        ShapeUtil.builder()
                                .addPixelBox(12, 4.5, 1, 13, 5, 11)
                                .addPixelBox(4, 4.5, 10, 12, 5, 11)
                                .addPixelBox(4, 4.5, 1, 12, 5, 2)
                                .addPixelBox(3, 4.5, 1, 4, 5, 11)
                                .build()
                )
                .addShape(
                        ShapeUtil.builder()
                                .addPixelBox(-2, 3, 11, 0, 4, 13)
                                .addPixelBox(16, 3, 11, 18, 4, 13)
                                .addPixelBox(0, 3, 11, 7, 4, 13)
                                .addPixelBox(11.575, 3.5249999999999986, 10.98, 13.05, 4.225000000000001, 12.98)
                                .addPixelBox(2.2, 3.6000000000000014, 10.98, 3.675, 4.300000000000001, 12.98)
                                .addPixelBox(-2, 3, 9, 0, 4, 11)
                                .addPixelBox(16, 3, 9, 18, 4, 11)
                                .addPixelBox(3, 4, 11, 12, 5, 13)
                                .addPixelBox(9, 3, 11, 16, 4, 13)
                                .build()
                )
                .build();

        VoxelShape foot = ShapeUtil.builder()
                .addPixelBox(1, 0, 1, 15, 2, 15)
                .addPixelBox(7, 2, 9, 9, 12, 11)
                .addPixelBox(7, 12, 9, 9, 13, 11)
                .addPixelBox(7, 14, 12, 9, 15, 13)
                .addPixelBox(6.98, 12.125, 10.6, 8.99, 14.95, 11.6)
                .addPixelBox(7, 12.524999999999999, 9.2, 9, 13.524999999999999, 12.1)
                .addPixelBox(7, 13, 10.35, 9, 14, 12)
                .addPixelBox(7, 14, 11, 9, 15, 12.65)
                .build();

        Map<Direction, VoxelShape> headMap = ShapeUtil.createUniformDirectionMap(head);
        Map<Direction, VoxelShape> footMap = ShapeUtil.createUniformDirectionMap(foot);

        EnumMap<SeatPart, Map<Direction, VoxelShape>> shapes = new EnumMap<>(SeatPart.class);

        shapes.put(SeatPart.HEAD, headMap);
        shapes.put(SeatPart.FOOT, footMap);

        setPartMap(shapes);
    }

    @Override
    public BlockEntity createPrimaryBlockEntity(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return EDGBlockEntities.KNEEL_DISPLAY_RACK.get().create(blockPos, blockState);
    }
}
