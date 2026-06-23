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

package top.r3944realms.eroticdungeongame.content.entity.npc.v2;

import dev.kosmx.playerAnim.impl.IAnimatedPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.lib39.util.nbt.NBTReader;
import top.r3944realms.lib39.util.nbt.NBTWriter;

@SuppressWarnings("UnstableApiUsage")
public abstract class AbstractNPC extends PathfinderMob implements IAnimatedPlayer, IPlayerModelEntity {

    public static final String SKIN_KEY = "skin";
    public static final String SKIN_TEXTURE_KEY = "skinTexture";
    public static final String MODEL_TYPE_KEY = "modelType";

    private static final ResourceLocation _DEFAULT_SKIN_TEXTURE = EroticDungeon.rl("skins/default.png");;
    private static final String _DEFAULT_MODEL_TYPE = "wide";

    @Nullable
    private ResourceLocation skinTexture;

    @Nullable
    private String modelType;

    protected AbstractNPC(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        NBTReader.of(compound)
                .compound(SKIN_KEY,
                        p -> NBTReader.of(p)
                                .string(SKIN_TEXTURE_KEY, str -> this.setSkinTexture(ResourceLocation.tryParse(str)))
                                .string(MODEL_TYPE_KEY, this::setModelType)
                );
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        NBTWriter.of(compound)
                .compound(SKIN_KEY,
                        writer ->
                                writer
                                        .string(SKIN_TEXTURE_KEY, getSkinTexture().toString())
                                        .string(MODEL_TYPE_KEY, getModelType())
                        );
    }

    @Override
    public @NotNull ResourceLocation getSkinTexture() {
        return skinTexture == null ? _DEFAULT_SKIN_TEXTURE : skinTexture;
    }

    public void setSkinTexture(@Nullable ResourceLocation skinTexture) {
        this.skinTexture = skinTexture;
    }

    public @NotNull String getModelType() {
        return modelType == null ? _DEFAULT_MODEL_TYPE : modelType;
    }

    public void setModelType(@NotNull String modelType) {
        this.modelType = modelType;
    }

}
