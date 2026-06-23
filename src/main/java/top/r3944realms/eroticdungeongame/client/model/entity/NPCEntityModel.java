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

package top.r3944realms.eroticdungeongame.client.model.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.kosmx.playerAnim.core.impl.AnimationProcessor;
import dev.kosmx.playerAnim.core.util.SetableSupplier;
import dev.kosmx.playerAnim.impl.IMutableModel;
import dev.kosmx.playerAnim.impl.IUpperPartHelper;
import dev.kosmx.playerAnim.impl.animation.IBendHelper;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.entity.npc.v2.AbstractNPC;

@SuppressWarnings("UnstableApiUsage")
public class NPCEntityModel extends PlayerModel<AbstractNPC> implements IMutableModel {
    private boolean bendyLibInitialized = false;
    private final SetableSupplier<AnimationProcessor> emoteSupplier = new SetableSupplier<>();

    public NPCEntityModel(ModelPart root, boolean slim) {
        super(root, slim);
        this.initBendyLib(root);
    }

    private void initBendyLib(ModelPart root) {
        if (this.bendyLibInitialized) {
            return;
        }
        try {
            if (IBendHelper.INSTANCE == null) {
                return;
            }
            IBendHelper.INSTANCE.initBend(root.getChild("body"), Direction.DOWN);
            IBendHelper.INSTANCE.initBend(root.getChild("right_arm"), Direction.UP);
            IBendHelper.INSTANCE.initBend(root.getChild("left_arm"), Direction.UP);
            IBendHelper.INSTANCE.initBend(root.getChild("right_leg"), Direction.UP);
            IBendHelper.INSTANCE.initBend(root.getChild("left_leg"), Direction.UP);
            IUpperPartHelper.class.cast(this.rightArm).setUpperPart(true);
            IUpperPartHelper.class.cast(this.leftArm).setUpperPart(true);
            IUpperPartHelper.class.cast(this.head).setUpperPart(true);
            IUpperPartHelper.class.cast(this.hat).setUpperPart(true);
            this.bendyLibInitialized = true;
        }
        catch (Exception e) {
            EroticDungeon.getLogger().error("[NPC-Model] bendy-lib initialization failed", e);
        }
    }


    @Override
    public void setEmoteSupplier(SetableSupplier<AnimationProcessor> setableSupplier) {

    }

    @Override
    public SetableSupplier<AnimationProcessor> getEmoteSupplier() {
        return null;
    }


    @Override
    public void setupAnim(@NotNull AbstractNPC entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
    }

    @Override
    public void renderToBuffer(@NotNull PoseStack poseStack, @NotNull VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        super.renderToBuffer(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
    @SuppressWarnings("DataFlowIssue")
    private void renderWithBend(PoseStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        for (ModelPart part : this.headParts()) {
            IUpperPartHelper part1 = IUpperPartHelper.class.cast(part);
            if (part1.isUpperPart()) continue;
            part.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        }
        for (ModelPart part : this.bodyParts()) {
            IUpperPartHelper part1 = IUpperPartHelper.class.cast(part);
            if (part1.isUpperPart()) continue;
            part.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        }
        matrices.pushPose();
        IBendHelper.rotateMatrixStack(matrices, this.emoteSupplier.get().getBend("body"));
        for (ModelPart part : this.headParts()) {
            IUpperPartHelper part1 = IUpperPartHelper.class.cast(part);
            if (part1.isUpperPart()) continue;
            part.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        }
        for (ModelPart part : this.bodyParts()) {
            IUpperPartHelper part1 = IUpperPartHelper.class.cast(part);
            if (part1.isUpperPart()) continue;
            part.render(matrices, vertices, light, overlay, red, green, blue, alpha);
        }
        matrices.popPose();
    }
}
