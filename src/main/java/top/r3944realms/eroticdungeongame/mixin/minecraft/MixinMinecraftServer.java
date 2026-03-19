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

package top.r3944realms.eroticdungeongame.mixin.minecraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.WorldData;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import top.r3944realms.eroticdungeongame.content.entity.npc.NPCPlayerList;
import top.r3944realms.eroticdungeongame.util.IEDGMinecraftServer;

@Mixin(MinecraftServer.class)
public class MixinMinecraftServer implements IEDGMinecraftServer {

    @Unique
    private NPCPlayerList edg$npcPlayerList;

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public NPCPlayerList getNPCPlayerList() {
        return edg$npcPlayerList;
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public void setNPCPlayerList(NPCPlayerList playerList) {
        this.edg$npcPlayerList = playerList;
    }
    @WrapOperation(
            method = "saveEverything",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/players/PlayerList;saveAll()V"
            )
    )
    void edg$saveEverything$saveAll(PlayerList instance, @NotNull Operation<Void> original) {
        original.call(instance);
        edg$npcPlayerList.saveAll();
    }
    @WrapOperation(
            method = "stopServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/players/PlayerList;saveAll()V"
            )
    )
    void edg$stopServer$saveAll(PlayerList instance, @NotNull Operation<Void> original) {
        original.call(instance);
        edg$npcPlayerList.saveAll();
        edg$npcPlayerList.removeAll();
    }

    @WrapOperation(
            method = "lambda$reloadResources$26",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/players/PlayerList;reloadResources()V"
            )
    )
    void edg$reloadResources$saveAll(PlayerList instance, @NotNull Operation<Void> original) {
        original.call(instance);
        edg$npcPlayerList.saveAll();
        edg$npcPlayerList.removeAll();
    }

}
