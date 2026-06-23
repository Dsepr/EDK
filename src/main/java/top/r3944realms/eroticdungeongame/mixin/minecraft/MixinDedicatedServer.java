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
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import top.r3944realms.eroticdungeongame.content.entity.npc.v1.NPCPlayerList;
import top.r3944realms.eroticdungeongame.util.IEDGMinecraftServer;

@Mixin(DedicatedServer.class)
public abstract class MixinDedicatedServer implements IEDGMinecraftServer {
    @WrapOperation(
            method = "initServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/dedicated/DedicatedServer;setPlayerList(Lnet/minecraft/server/players/PlayerList;)V"
            )
    )
    void edg$initServer$setNPCList(DedicatedServer instance, PlayerList playerList, Operation<Void> original) {
        original.call(instance, playerList);
        this.setNPCPlayerList(new NPCPlayerList(instance, instance.registries(), this.getNPCDataStorage()));

    }
}
