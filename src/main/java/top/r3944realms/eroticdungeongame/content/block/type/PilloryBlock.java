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

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.block.multiply.vertical.VerticalDoubleSeatBlock;
import top.r3944realms.eroticdungeongame.content.block.part.SeatPart;
import top.r3944realms.lib39.util.lang.Pair;
import top.r3944realms.lib39.util.shape.ShapeUtil;

import java.util.HashMap;
import java.util.Map;

public class PilloryBlock extends VerticalDoubleSeatBlock {
    private final WoodType woodType;
    protected Map<Pair<SeatPart, Boolean>, Map<Direction, VoxelShape>> shapeMap;
    public static final BooleanProperty CLOSED = BooleanProperty.create("closed");
    private static final BlockBehaviour.Properties PROPERTIES = BlockBehaviour.Properties.of()
            .strength(2.0f)
            .explosionResistance(3.0f)
            .sound(SoundType.WOOD)
            .noOcclusion();

    public PilloryBlock(WoodType woodType) {
        super(PROPERTIES);
        this.woodType = woodType;
        registerDefaultState(
                setPrimaryStatePart(
                        getStateDefinition().any()
                                .setValue(PART, getPrimaryPart())
                                .setValue(FACING, Direction.NORTH)
                                .setValue(OCCUPIED, false)
                                .setValue(FLIPPED, false)
                                .setValue(WATERLOGGED, false)
                                .setValue(CLOSED, Boolean.FALSE)
                )
        );
    }

    public WoodType getWoodType() {
        return woodType;
    }

    public void setClosed(Level level, BlockPos pos, BlockState state, boolean v) {
        level.setBlock(pos, state.setValue(CLOSED, v), UPDATE_NEIGHBORS);
    }

    public boolean getClosed(BlockState state) {
        return state.getValue(CLOSED);
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState blockState, @NotNull Level level, @NotNull BlockPos blockPos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hitResult) {
        if (!player.isCrouching() && !level.isClientSide && blockState.getValue(PART) == SeatPart.HEAD) {
            boolean value = !getClosed(blockState);
            //TODO: 声音
            level.setBlock(blockPos, blockState.setValue(CLOSED, value),UPDATE_ALL_IMMEDIATE);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult useOnPrimaryPart(@NotNull BlockState useBlockState, @NotNull Level level, @NotNull BlockPos primaryBlockPos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hitResult) {
       return super.useOnPrimaryPart(useBlockState, level, primaryBlockPos, player, hand, hitResult);
    }

    @Override
    public void setupShape() {
        VoxelShape head_open = ShapeUtil.builder()
                .addPixelBox(16 * -0.0625, 0, 16 * 0.375, 16 * 0.125, 16 * 0.5625, 16 * 0.625)
                .addPixelBox(16 * 0.875, 0, 16 * 0.375, 16 * 1.0625, 16 * 0.5625, 16 * 0.625)
                .addPixelBox(16 * 0.125, 16 * 0.1875, 16 * 0.4375, 16 * 0.875, 16 * 0.5, 16 * 0.5625)
                .build();

        VoxelShape head_close = ShapeUtil.builder()
                .addPixelBox(16 * -0.0625, 0, 16 * 0.375, 16 * 0.125, 16 * 0.5625, 16 * 0.625)
                .addPixelBox(16 * 0.875, 0, 16 * 0.375, 16 * 1.0625, 16 * 0.5625, 16 * 0.625)
                .addPixelBox(16 * 0.125, 0, 16 * 0.4375, 16 * 0.875, 16 * 0.25, 16 * 0.5625)
                .build();
        VoxelShape foot = ShapeUtil.builder()
                .addPixelBox(16 * -0.0625, 0, 16 * 0.375, 16 * 0.125, 16, 16 * 0.625)
                .addPixelBox(16 * 0.875, 0, 16 * 0.375, 16 * 1.0625, 16, 16 * 0.625)
                .addPixelBox(16 * 0.125, 16 * 0.625, 16 * 0.4375, 16 * 0.875, 16 * 0.9375, 16 * 0.5625)
                .build();
        Map<Pair<SeatPart, Boolean>, Map<Direction, VoxelShape>> shapes = new HashMap<>();
        shapes.put(Pair.of(SeatPart.HEAD, false), ShapeUtil.createUniformDirectionMap(head_open));
        shapes.put(Pair.of(SeatPart.HEAD, true), ShapeUtil.createUniformDirectionMap(head_close));
        Map<Direction, VoxelShape> uniformDirectionMap = ShapeUtil.createUniformDirectionMap(foot);
        shapes.put(Pair.of(SeatPart.FOOT, true), uniformDirectionMap);
        shapes.put(Pair.of(SeatPart.FOOT, false), uniformDirectionMap);
        this.shapeMap = shapes;
    }
    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState blockState, @NotNull BlockGetter blockGetter,
                                        @NotNull BlockPos blockPos, @NotNull CollisionContext collisionContext) {
        SeatPart part = blockState.getValue(PART);
        Boolean state = blockState.getValue(CLOSED);
        Direction facing = blockState.getValue(FACING);

        if (shapeMap != null) {
            Pair<SeatPart, Boolean> key = Pair.of(part, state);
            if (shapeMap.containsKey(key) && shapeMap.get(key).containsKey(facing)) {
                return shapeMap.get(key).get(facing);
            }
        }
        return super.getShape(blockState, blockGetter, blockPos, collisionContext);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CLOSED);
    }

}
