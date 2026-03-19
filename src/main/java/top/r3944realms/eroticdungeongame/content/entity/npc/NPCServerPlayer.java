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

package top.r3944realms.eroticdungeongame.content.entity.npc;

import com.mojang.authlib.GameProfile;
import dev.dubhe.curtain.utils.Messenger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.core.network.NPCEmptyClientConnection;

import java.util.Iterator;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

public class NPCServerPlayer extends ServerPlayer implements INPCPlayer {
    public Runnable fixStartingPosition = () -> {
    };
    public NPCServerPlayer(MinecraftServer server, ServerLevel level, GameProfile gameProfile) {
        super(server, level, gameProfile);
    }

    public static @Nullable NPCServerPlayer createNPC(String username, @NotNull MinecraftServer server, double x, double y, double z, double yaw, double pitch, ResourceKey<Level> dimensionId, GameType gamemode, boolean isflying) {
        ServerLevel worldIn = server.getLevel(dimensionId);
            if (worldIn != null) {
                GameProfileCache.setUsesAuthentication(false);
                GameProfile gameProfile = null;
                try {
                    GameProfileCache profileCache = server.getProfileCache();
                    if (profileCache != null) {
                        gameProfile = profileCache.get(username).orElse(null);
                    }
                } finally {
                    GameProfileCache.setUsesAuthentication(server.isDedicatedServer() && server.usesAuthentication());
                }
                try {
                    if (gameProfile == null) {
                        gameProfile = new GameProfile(UUIDUtil.createOfflinePlayerUUID(username), username);
                    }

                    if (gameProfile.getProperties().containsKey("textures")) {
                        AtomicReference<GameProfile> result = new AtomicReference<>();
                        Objects.requireNonNull(result);
                        SkullBlockEntity.updateGameprofile(gameProfile, result::set);
                        gameProfile = result.get();
                    }
                    NPCServerPlayer instance = new NPCServerPlayer(server, worldIn, gameProfile);
                    instance.fixStartingPosition = () -> {
                        instance.moveTo(x, y, z, (float) yaw, (float) pitch);
                    };
                    server.getPlayerList().placeNewPlayer(new NPCEmptyClientConnection(PacketFlow.SERVERBOUND), instance);
                    instance.teleportTo(worldIn, x, y, z, (float) yaw, (float) pitch);
                    instance.setHealth(20.0F);
                    instance.unsetRemoved();
                    instance.setMaxUpStep(0.6F);
                    instance.gameMode.changeGameModeForPlayer(gamemode);
                    server.getPlayerList().broadcastAll(new ClientboundRotateHeadPacket(instance, (byte)((int)(instance.yHeadRot * 256.0F / 360.0F))), dimensionId);
                    server.getPlayerList().broadcastAll(new ClientboundTeleportEntityPacket(instance), dimensionId);
                    instance.entityData.set(DATA_PLAYER_MODE_CUSTOMISATION, (byte)127);
                    instance.getAbilities().flying = isflying;
                    return instance;
                } catch (Exception e) {
                    EroticDungeon.getLogger().error("Failed to create NPC", e);
                }
            } else EroticDungeon.getLogger().error("Failed to create NPC because server({}) is null!", dimensionId);
            return null;
    }


    public void onEquipItem(EquipmentSlot p_238393_, ItemStack p_238394_, ItemStack p_238395_) {
        if (!this.isUsingItem()) {
            super.onEquipItem(p_238393_, p_238394_, p_238395_);
        }

    }

    public void kill() {
        this.kill(Messenger.s("Killed"));
    }

    public void kill(Component reason) {
        this.shakeOff();
        this.server.tell(new TickTask(this.server.getTickCount(), () -> {
            this.connection.onDisconnect(reason);
        }));
    }

    private void shakeOff() {
        if (this.getVehicle() instanceof Player) {
            this.stopRiding();
        }

        Iterator var1 = this.getIndirectPassengers().iterator();

        while(var1.hasNext()) {
            Entity passenger = (Entity)var1.next();
            if (passenger instanceof Player) {
                passenger.stopRiding();
            }
        }

    }

    public void die(@NotNull DamageSource damageSource) {
        this.shakeOff();
        super.die(damageSource);
        this.setHealth(20.0F);
        this.foodData = new FoodData();
        this.kill(this.getCombatTracker().getDeathMessage());
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        super.addAdditionalSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compound) {
        super.readAdditionalSaveData(compound);
    }

    @Override
    public @NotNull String getIpAddress() {
        return "127.0.0.1";
    }

    @Override
    public @NotNull Component getName() {
        return Component.literal("[NPC]").append(super.getName());
    }

    @Override
    public void tick() {
        if (this.getServer() != null && this.getServer().getTickCount() % 10 == 0) {
            this.connection.resetPosition();
            ((ServerLevel)this.level()).getChunkSource().move(this);
        }

        try {
            super.tick();
            this.doTick();
        } catch (NullPointerException ignored) {
        }

    }

    public Entity changeDimension(@NotNull ServerLevel level) {
        super.changeDimension(level);
        if (this.wonGame) {
            ServerboundClientCommandPacket packet = new ServerboundClientCommandPacket(net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action.PERFORM_RESPAWN);
            this.connection.handleClientCommand(packet);
        }

        if (this.connection.player.isChangingDimension()) {
            this.connection.player.hasChangedDimension();
        }

        return this.connection.player;
    }

    protected void checkFallDamage(double y, boolean onGround, @NotNull BlockState state, @NotNull BlockPos pos) {
        this.doCheckFallDamage(this.getX(), y, this.getZ(), onGround);
    }

}
