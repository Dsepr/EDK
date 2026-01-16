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

package top.r3944realms.eroticdungeongame.content.block.multiply;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public interface IHasPrimaryPart<T extends Enum<T> & StringRepresentable> {
    EnumProperty<T> getPartProperty();
    /**
     * 获取主部件
     */
    T getPrimaryPart();
    void setPartMap(Map<T, Map<Direction, VoxelShape>> map);

    default BlockEntity createPrimaryBlockEntity(@NotNull BlockPos blockPos, @NotNull BlockState blockState) {
        return null;
    }
    default InteractionResult useOnPrimaryPart(@NotNull BlockState useBlockState, @NotNull Level level,
                                               @NotNull BlockPos primaryBlockPos, @NotNull Player player,
                                               @NotNull InteractionHand hand, @NotNull BlockHitResult hitResult) {
        return InteractionResult.SUCCESS;
    }

    default void removeIfSameBlock(@NotNull Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() == this) {
            level.removeBlock(pos, false);
        }
    }
    BlockPos[] getAllPartPos(@NotNull Level level, @NotNull BlockPos pos);

    BlockPos getPrimaryPartPos(BlockState blockState, BlockPos blockPos);

    /**
     * 设置为主部件
     */
    default BlockState setPrimaryStatePart(@NotNull BlockState currentState) {
        return setStatePart(currentState, getPrimaryPart());
    }

    /**
     * 设置为部件
     */
    default BlockState setStatePart(@NotNull BlockState currentState, T property) {
        return currentState.setValue(getPartProperty(), property);
    }

    /**
     * 是否是主要部位
     */
    default boolean isPrimary(@NotNull BlockState currentState) {
        return currentState.getValue(getPartProperty()) == getPrimaryPart();
    }


    /**
     * 是否是主要部位
     */
    default boolean isPrimary(@NotNull T part) {
        return part == getPrimaryPart();
    }

}
