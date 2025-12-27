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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.content.block.AbstractSeatBlock;
import top.r3944realms.eroticdungeongame.content.block.ISeatBlock;
import top.r3944realms.eroticdungeongame.content.block.blockentity.SpanishDonkeyBlockEntity;
import top.r3944realms.eroticdungeongame.content.register.EDGBlockEntities;
import top.r3944realms.lib39.util.shape.ShapeUtil;

public class SpanishDonkeyBlock extends AbstractSeatBlock {
    private final WoodType woodType;
    private static final BlockBehaviour.Properties PROPERTIES = BlockBehaviour.Properties.of()
            .strength(2.0f)
            .explosionResistance(3.0f)
            .sound(SoundType.WOOD)
            .noOcclusion();
    public SpanishDonkeyBlock(WoodType woodType) {
        super(PROPERTIES);
        this.woodType = woodType;
    }
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level pLevel, @NotNull BlockState pState, @NotNull BlockEntityType<T> pBlockEntityType) {
        return pLevel.isClientSide() ? null : ISeatBlock.createTickerHelper(pBlockEntityType, EDGBlockEntities.SPANISH_DONKEY_BLOCK_ENTITY.get(), SpanishDonkeyBlockEntity::serverTick);
    }

    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return new SpanishDonkeyBlockEntity(blockPos, blockState);
    }

    @Override
    public @NotNull InteractionResult use(@NotNull BlockState blockState, @NotNull Level level, @NotNull BlockPos blockPos, @NotNull Player player, @NotNull InteractionHand hand, @NotNull BlockHitResult hitResult) {
        BlockEntity blockEntity = getBlockEntity(blockState, level, blockPos);
        if (player.isShiftKeyDown() && blockEntity instanceof SpanishDonkeyBlockEntity spanishDonkeyBlock) {
            if (!level.isClientSide()) { return InteractionResult.PASS; }
           // 00 01 10 11 R S
            if (spanishDonkeyBlock.isRoute() && spanishDonkeyBlock.isShock()) spanishDonkeyBlock.setShock(!spanishDonkeyBlock.isShock());
            else if ((!spanishDonkeyBlock.isRoute() && spanishDonkeyBlock.isShock()) || (spanishDonkeyBlock.isRoute() && !spanishDonkeyBlock.isShock())) spanishDonkeyBlock.toggleRoute();
            else spanishDonkeyBlock.setShock(!spanishDonkeyBlock.isShock());
        }
        return InteractionResult.SUCCESS;
    }

    public WoodType getWoodType() {
        return woodType;
    }

    @Override
    public void setupShape() {
        VoxelShape voxelShape = ShapeUtil.builder()
                .addPixelBox(0, 0, 0, 16, 16, 16)
                .build();
        shapeMap = ShapeUtil.createUniformDirectionMap(voxelShape);
    }
}
