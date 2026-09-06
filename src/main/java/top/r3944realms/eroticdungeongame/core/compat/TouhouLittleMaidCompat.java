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

package top.r3944realms.eroticdungeongame.core.compat;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.core.compat.maid.gui.container.BindPlayerToDeviceTaskConfigContainer;
import top.r3944realms.eroticdungeongame.core.compat.maid.gui.screen.BindPlayerToDeviceConfigScreen;
import top.r3944realms.eroticdungeongame.core.compat.maid.network.SetFilterDataMessage;
import top.r3944realms.eroticdungeongame.core.compat.maid.network.UpdateFilterItem;
import top.r3944realms.eroticdungeongame.core.network.EDGNetworkHandler;
import top.r3944realms.eroticdungeongame.core.register.EDGCreativeTabs;
import top.r3944realms.eroticdungeongame.core.register.EDGItems;
import top.r3944realms.eroticdungeongame.core.register.EDGMenuTypes;
import top.r3944realms.lib39.core.compat.IForgeCompat;

public class TouhouLittleMaidCompat implements IForgeCompat {
    public static TouhouLittleMaidCompat INSTANCE = new TouhouLittleMaidCompat();
    public static ResourceLocation ID = EroticDungeon.rl("touhou_little_maid");
    public static RegistryObject<MenuType<BindPlayerToDeviceTaskConfigContainer>> BIND_PLAYER_TO_DEVICE_CONFIG;
    public boolean initialize = false;
    @Override
    public void setInitialize(boolean initialize) {
        this.initialize = initialize;
    }

    @Override
    public boolean isInitialized() {
        return initialize;
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public boolean isModLoaded() {
        return ModList.get().isLoaded("touhou_little_maid");
    }

    @Override
    public void initialize() {
        BIND_PLAYER_TO_DEVICE_CONFIG = EDGMenuTypes.MENUS.register("bind_player_to_device_config", () ->
                IForgeMenuType.create((id, inv, data) ->
                        new BindPlayerToDeviceTaskConfigContainer(id, inv, data.readInt())));
        EDGNetworkHandler.CHANNEL.messageBuilder(SetFilterDataMessage.class, EDGNetworkHandler.ID_SET_FILTER_DATA, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SetFilterDataMessage::encode)
                .decoder(SetFilterDataMessage::decode)
                .consumerMainThread(SetFilterDataMessage::handle)
                .add();
        EDGNetworkHandler.CHANNEL.messageBuilder(UpdateFilterItem.class, EDGNetworkHandler.ID_UPDATE_FILTER_ITEM, NetworkDirection.PLAY_TO_SERVER)
                .encoder(UpdateFilterItem::encode)
                .decoder(UpdateFilterItem::decode)
                .consumerMainThread(UpdateFilterItem::handle)
                .add();
    }

    @Override
    public void addCommonModListener(@NotNull IEventBus modBus) {
        modBus.addListener(this::addItemToCreativeTab);
    }

    @Override
    public void addClientModListener(@NotNull IEventBus modBus) {
        modBus.addListener(this::onFMLClientSetUp);
    }

    private void onFMLClientSetUp(@NotNull FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(BIND_PLAYER_TO_DEVICE_CONFIG.get(), BindPlayerToDeviceConfigScreen::new));
    }

    private void addItemToCreativeTab(@NotNull BuildCreativeModeTabContentsEvent event) {
        if (event.getTab().equals(EDGCreativeTabs.MAIN.get())) {
            event.accept(EDGItems.FILTER);
        }
    }
}
