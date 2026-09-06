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

package top.r3944realms.eroticdungeongame.core.compat.maid.network;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.item.FilterItem;
import top.r3944realms.eroticdungeongame.core.compat.maid.data.FilterTaskData;
import top.r3944realms.eroticdungeongame.core.register.EDGItems;

import java.util.function.Supplier;

public record UpdateFilterItem(int entityId, FilterTaskData data) {
    public static void encode(@NotNull UpdateFilterItem msg, @NotNull FriendlyByteBuf buf) {
        buf.writeInt(msg.entityId);
        buf.writeJsonWithCodec(FilterTaskData.CODEC, msg.data);
    }

    public static @NotNull UpdateFilterItem decode(@NotNull FriendlyByteBuf buf) {
        int id = buf.readInt();
        FilterTaskData data = buf.readJsonWithCodec(FilterTaskData.CODEC);
        return new UpdateFilterItem(id, data);
    }

    public static void handle(UpdateFilterItem msg, @NotNull Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        if (context.getDirection().getReceptionSide().isServer()) {
            context.enqueueWork(() -> {
                ServerPlayer sender = context.getSender();
                if (sender == null) return;
                Entity entity = sender.serverLevel().getEntity(msg.entityId);
                if (entity instanceof EntityMaid maid && maid.isOwnedBy(sender)) {
                    ItemStackHandler taskInv = maid.getTaskInv();
                    ItemStack stackInSlot = taskInv.getStackInSlot(0);
                    if (stackInSlot.is(EDGItems.FILTER.get())) {
                        taskInv.setStackInSlot(0, ItemStack.EMPTY);
                        sender.getInventory().placeItemBackInInventory( FilterItem.createFilter(msg.data), true);
                    }
                }
            });
        }
        context.setPacketHandled(true);
    }
}
