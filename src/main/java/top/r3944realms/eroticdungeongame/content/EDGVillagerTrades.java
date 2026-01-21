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

package top.r3944realms.eroticdungeongame.content;

import com.google.common.collect.ImmutableMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.content.register.EDGItems;
import top.r3944realms.eroticdungeongame.content.register.EDGVillagers;
import top.r3944realms.eroticdungeongame.util.WoodTypeHelper;
import top.r3944realms.lib39.util.villager.TradeBuilder;

import java.util.Map;

public class EDGVillagerTrades {
    public static void init(@NotNull Map<VillagerProfession, Int2ObjectMap<VillagerTrades.ItemListing[]>> trades) {
        trades.put(EDGVillagers.DUNGEON_CRAFTSMAN.get(),
                toIntMap(
                        ImmutableMap.of(
                                1, new VillagerTrades.ItemListing[]{
                                        TradeBuilder.createBuyItemTrade(EDGItems.IRON_CAGE_ITEM.get(), 10, 5, 20, 10),
                                        new SpanishDonkeyForEmeralds(10, 20, 10)
                                }
                        )
                )
        );
    }
    @Contract("_ -> new")
    private static @NotNull Int2ObjectMap<VillagerTrades.ItemListing[]> toIntMap(ImmutableMap<Integer, VillagerTrades.ItemListing[]> map) {
        return new Int2ObjectOpenHashMap<>(map);
    }

    public static class SpanishDonkeyForEmeralds implements VillagerTrades.ItemListing {

        private final int value;
        private final int maxUses;
        private final int villagerXp;

        public SpanishDonkeyForEmeralds(int value) {
            this(value, 12, 1);
        }

        public SpanishDonkeyForEmeralds(int value, int maxUses, int villagerXp) {

            this.value = value;
            this.maxUses = maxUses;
            this.villagerXp = villagerXp;
        }

        public MerchantOffer getOffer(@NotNull Entity trader, @NotNull RandomSource random) {
            ItemStack itemstack = new ItemStack(Items.EMERALD, this.value);
            ItemStack itemstack1 = new ItemStack(getRandomSpanishDonkey(random));

            return new MerchantOffer(itemstack, itemstack1, this.maxUses, this.villagerXp, 0.2F);
        }

        private static @NotNull Item getRandomSpanishDonkey(@NotNull RandomSource random) {
            return EDGItems.SPANISH_DONKEY_ITEMS.get(WoodTypeHelper.SUPPORTED_WOOD_TYPES[random.nextInt(0, WoodTypeHelper.SUPPORTED_WOOD_TYPES.length)]).get();
        }
    }
}
