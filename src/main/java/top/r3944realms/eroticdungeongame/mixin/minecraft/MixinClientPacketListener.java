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

import com.google.common.collect.Maps;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketUtils;
import net.minecraft.network.protocol.game.ClientboundAddPlayerPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import top.r3944realms.eroticdungeongame.client.EDGKeyBindings;
import top.r3944realms.eroticdungeongame.content.entity.SeatEntity;
import top.r3944realms.eroticdungeongame.content.entity.npc.NPCRemotePlayer;
import top.r3944realms.eroticdungeongame.util.IEDGClientPacketListener;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mixin(ClientPacketListener.class)
public abstract class MixinClientPacketListener implements IEDGClientPacketListener {
    @Unique
    private final Map<UUID, PlayerInfo> edg$npcPlayerInfoMap = Maps.newHashMap();
    @Unique
    private final Set<PlayerInfo> edg$listedNPCPlayers = new ReferenceOpenHashSet<>();
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow @Nullable public abstract PlayerInfo getPlayerInfo(String name);

    @Shadow @Nullable public abstract PlayerInfo getPlayerInfo(UUID uniqueId);

    @Shadow @Final private Set<PlayerInfo> listedPlayers;
    @Shadow private ClientLevel level;
    @Unique
    private Entity edg$cachedMount = null;

    @Inject(method = "handleSetEntityPassengersPacket", locals = LocalCapture.CAPTURE_FAILEXCEPTION,
            at = @At(value = "INVOKE_ASSIGN", ordinal = 0, shift = At.Shift.AFTER, target = "Lnet/minecraft/client/multiplayer/ClientLevel;getEntity(I)Lnet/minecraft/world/entity/Entity;"))
    private void edg$cacheMountedEntity(ClientboundSetPassengersPacket packet, CallbackInfo ci, Entity mounted) {
        edg$cachedMount = mounted;
    }

    @ModifyVariable(method = "handleSetEntityPassengersPacket", index = 9,
            at = @At(value = "INVOKE_ASSIGN", ordinal = 0, shift = At.Shift.AFTER, target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"))
    private Component edg$modifyMountMessage(Component old) {
        if(edg$cachedMount != null && edg$cachedMount instanceof SeatEntity) {
            return Component.translatable("mount.eroticdungeongame.seat.onboard", EDGKeyBindings.KEY_QUIT.getTranslatedKeyMessage());
        } else return old;
    }
    @WrapMethod(
            method = "handleAddPlayer"
    )
    private void edg$handleAddPlayer(ClientboundAddPlayerPacket packet, Operation<Void> original){
        PacketUtils.ensureRunningOnSameThread(packet, ClientPacketListener.class.cast(this), this.minecraft);
        PlayerInfo playerinfo = this.getPlayerInfo(packet.getPlayerId());
        if (playerinfo == null) {
            PlayerInfo npcPlayerInfo = getNPCPlayerInfo(packet.getPlayerId());
            if (npcPlayerInfo == null) {
                original.call(packet);
            } else {
                double d0 = packet.getX();
                double d1 = packet.getY();
                double d2 = packet.getZ();
                float f = (float)(packet.getyRot() * 360) / 256.0F;
                float f1 = (float)(packet.getxRot() * 360) / 256.0F;
                int i = packet.getEntityId();
                assert this.minecraft.level != null;
                NPCRemotePlayer npcRemotePlayer = new NPCRemotePlayer(this.minecraft.level, npcPlayerInfo.getProfile());
                npcRemotePlayer.setUUID(packet.getPlayerId());
                npcRemotePlayer.setId(i);
                npcRemotePlayer.syncPacketPositionCodec(d0, d1, d2);
                npcRemotePlayer.absMoveTo(d0, d1, d2, f, f1);
                npcRemotePlayer.setOldPosAndRot();
                this.level.addPlayer(i, npcRemotePlayer);
            }
        } else original.call(packet);
    }

    @SuppressWarnings({"unchecked", "SuspiciousMethodCalls"})
    @WrapOperation(
            method = "handlePlayerInfoUpdate",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"
            )
    )
    private<V> V edg$handlePlayerInfoUpdate(Map<?,?> instance, Object object, @NotNull Operation<V> original) {
        V call = original.call(instance, object);
        if (call == null) {
           call = (V) getNPCPlayerInfoMap().get(object);
        }
        return call;
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public Map<UUID, PlayerInfo> getNPCPlayerInfoMap() {
        return edg$npcPlayerInfoMap;
    }

    @SuppressWarnings("AddedMixinMembersNamePattern")
    @Override
    public Set<PlayerInfo> getListedNPCPlayers() {
        return listedPlayers;
    }
}
