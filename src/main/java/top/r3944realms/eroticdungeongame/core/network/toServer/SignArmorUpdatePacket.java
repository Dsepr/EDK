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

package top.r3944realms.eroticdungeongame.core.network.toServer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.server.network.TextFilter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.content.item.SignArmorItem;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.stream.Stream;

public record SignArmorUpdatePacket(UUID entityUUID, int slotId, String line1, String line2, String line3, String line4) {
    private static final int MAX_STRING_LENGTH = 384;

    public SignArmorUpdatePacket(@NotNull FriendlyByteBuf buf) {
        this(buf.readUUID(), buf.readInt(),  buf.readUtf(MAX_STRING_LENGTH), buf.readUtf(MAX_STRING_LENGTH), buf.readUtf(MAX_STRING_LENGTH), buf.readUtf(MAX_STRING_LENGTH));
    }

    public void encode(@NotNull FriendlyByteBuf buf) {
        buf.writeUUID(entityUUID);
        buf.writeInt(slotId);
        buf.writeUtf(line1);
        buf.writeUtf(line2);
        buf.writeUtf(line3);
        buf.writeUtf(line4);
    }

    public void handle(@NotNull Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            List<String> list = Stream.of(line1, line2, line3, line4).map(ChatFormatting::stripFormatting).toList();
            ServerPlayer sender = context.getSender();
            if (sender != null) {
                filterTextPacket(
                        sender, list
               ).thenAcceptAsync(
                       filteredText -> this.updateSignText(sender, filteredText)
                );
            }
        });
        context.setPacketHandled(true);
    }
    private void updateSignText(@NotNull ServerPlayer sender, List<FilteredText> filteredText) {
        sender.resetLastActionTime();
        ServerLevel serverlevel = sender.serverLevel();

        // 获取被编辑的 SignArmorItem 和对应的 ItemStack
        SignArmorItem signArmorItem;
        ItemStack targetStack;

        if (slotId == -1) {
            Entity entity = serverlevel.getEntity(entityUUID);
            if (entity instanceof LivingEntity living) {
                ItemStack itemStack = living.getItemBySlot(EquipmentSlot.CHEST);
                if (!itemStack.isEmpty() && itemStack.getItem() instanceof SignArmorItem item) {
                    signArmorItem = item;
                    targetStack = itemStack;
                } else {
                    EroticDungeon.LOGGER.warn("Can't find SignArmorItem on entity {}", entityUUID);
                    return;
                }
            } else {
                EroticDungeon.LOGGER.warn("Entity {} not found or not a LivingEntity", entityUUID);
                return;
            }
        } else if (slotId == -2) {
            Entity entity = serverlevel.getEntity(entityUUID);
            if (entity instanceof LivingEntity living) {
                ItemStack main = living.getItemBySlot(EquipmentSlot.MAINHAND);
                ItemStack off = living.getItemBySlot(EquipmentSlot.OFFHAND);
                if (!main.isEmpty() && main.getItem() instanceof SignArmorItem item) {
                    signArmorItem = item;
                    targetStack = main;
                } else if (off.isEmpty() && off.getItem() instanceof SignArmorItem item) {
                    signArmorItem = item;
                    targetStack = off;

                } else {
                    EroticDungeon.LOGGER.warn("Can't find SignArmorItem on entity {}", entityUUID);
                    return;
                }
            } else {
                EroticDungeon.LOGGER.warn("Entity {} not found or not a LivingEntity", entityUUID);
                return;
            }
        } else {
            ItemStack bySlot = sender.containerMenu.getSlot(slotId).getItem();
            if (bySlot.getItem() instanceof SignArmorItem item) {
                signArmorItem = item;
                targetStack = bySlot;
            } else {
                ItemStack inv = sender.inventoryMenu.getSlot(slotId).getItem();
                if (inv.getItem() instanceof SignArmorItem item){
                   signArmorItem = item;
                   targetStack = inv;
                } else {
                    EroticDungeon.LOGGER.warn("Can't find valid armor item from sender {}", sender.getUUID());
                    return;
                }
            }
        }

        // 核心验证逻辑
        if (targetStack.isEmpty()) {
            EroticDungeon.LOGGER.warn("SignArmorItem not found for editing");
            return;
        }

        // 1. 检查牌子是否被涂蜡
        if (signArmorItem.isWaxed(targetStack)) {
            EroticDungeon.LOGGER.warn("Player {} tried to edit waxed sign armor", sender.getUUID());
            sender.displayClientMessage(
                    Component.translatable("item.eroticdungeongame.sign_armor.cannot_edit")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        // 2. 获取允许编辑的玩家UUID
        UUID allowedEditor = signArmorItem.getPlayerWhoMayEdit(targetStack);

        // 3. 验证权限
        boolean isOwner = sender.getUUID().equals(entityUUID);
        boolean isAllowedEditor = allowedEditor != null && sender.getUUID().equals(allowedEditor);
        boolean isOperator = sender.hasPermissions(2); // OP权限

        if (isOwner || isAllowedEditor || isOperator) {
            // 有权限，执行更新
            signArmorItem.updateSignText(targetStack, sender, filteredText);

            // 更新成功后，清除临时的编辑者权限（一次性编辑）
            if (!isOwner && !isOperator) {
                signArmorItem.setAllowedPlayerEditor(targetStack, null);
            }
        } else {
            // 无权限，拒绝编辑
            EroticDungeon.LOGGER.warn(
                    "Player {} (UUID: {}) tried to edit sign armor owned by entity {} without permission",
                    sender.getName().getString(),
                    sender.getUUID(),
                    entityUUID
            );

            sender.displayClientMessage(
                    Component.translatable("item.eroticdungeongame.sign_armor.cannot_edit")
                            .withStyle(ChatFormatting.RED),
                    true
            );
        }
    }

    private <T, R> CompletableFuture<R> filterTextPacket(@NotNull ServerPlayer sender, T message, @NotNull BiFunction<TextFilter, T, CompletableFuture<R>> processor) {
        return processor.apply(sender.getTextFilter(), message).thenApply((message1) -> {
            if (!sender.connection.isAcceptingMessages()) {
                EroticDungeon.LOGGER.debug("Ignoring packet due to disconnection");
                throw new CancellationException("disconnected");
            } else {
                return message1;
            }
        });
    }
    private CompletableFuture<FilteredText> filterTextPacket(ServerPlayer sender,String text) {
        return this.filterTextPacket(sender, text, TextFilter::processStreamMessage);
    }

    private CompletableFuture<List<FilteredText>> filterTextPacket(ServerPlayer sender,List<String> texts) {
        return this.filterTextPacket(sender, texts, TextFilter::processMessageBundle);
    }
}
