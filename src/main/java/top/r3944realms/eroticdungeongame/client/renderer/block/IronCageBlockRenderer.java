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

package top.r3944realms.eroticdungeongame.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import top.r3944realms.eroticdungeongame.client.model.block.IronCageBlockModel;
import top.r3944realms.eroticdungeongame.content.block.blockentity.IronCageBlockEntity;

public class IronCageBlockRenderer extends GeoBlockRenderer<IronCageBlockEntity> {
    public IronCageBlockRenderer() {
        super(new IronCageBlockModel());
    }
    @Override
    protected void rotateBlock(Direction facing, PoseStack poseStack) {
        switch (facing) {
            case WEST -> poseStack.mulPose(Axis.YP.rotationDegrees(0));    // 西为基准，0度
            case NORTH -> poseStack.mulPose(Axis.YP.rotationDegrees(270));   // 北：西旋转90度
            case EAST -> poseStack.mulPose(Axis.YP.rotationDegrees(180));   // 东：西旋转180度
            case SOUTH -> poseStack.mulPose(Axis.YP.rotationDegrees(90));  // 南：西旋转270度
            case UP -> poseStack.mulPose(Axis.XP.rotationDegrees(90));
            case DOWN -> poseStack.mulPose(Axis.XN.rotationDegrees(90));
        }
    }

}
