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

package top.r3944realms.eroticdungeongame.client.renderer.entity;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;

@OnlyIn(Dist.CLIENT)
public class EmptySeatRenderer extends EntityRenderer<SeatEntity> {

    public EmptySeatRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(@NotNull SeatEntity entity,
                                @NotNull Frustum frustum,
                                double camX, double camY, double camZ) {
        return false; // 永远不渲染
    }

    @SuppressWarnings("NullableProblems")
    @Override
    public ResourceLocation getTextureLocation(@NotNull SeatEntity entity) {
        return null;
    }
}
