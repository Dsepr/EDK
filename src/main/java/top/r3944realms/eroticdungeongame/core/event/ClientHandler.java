/*
 * *
 *  * Copyright (c) 2026 R3944Realms. All rights reserved.
 *  *
 *  * This work is licensed under the Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License.
 *  * To view a copy of this license, visit http://creativecommons.org/licenses/by-nc-sa/4.0/
 *  * or send a letter to Creative Commons, PO Box 1866, Mountain View, CA 94042, USA.
 *  *
 *  * 本作品采用知识共享署名-非商业性使用-相同方式共享 4.0 国际许可协议进行许可。
 *
 */

package top.r3944realms.eroticdungeongame.core.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.NotNull;
import top.r3944realms.eroticdungeongame.EroticDungeon;
import top.r3944realms.eroticdungeongame.client.gui.screens.DungeonCraftingScreen;
import top.r3944realms.eroticdungeongame.client.model.EDGArmPose;
import top.r3944realms.eroticdungeongame.client.renderer.block.IronCageBlockRenderer;
import top.r3944realms.eroticdungeongame.client.renderer.block.SpanishDonkeyBlockRenderer;
import top.r3944realms.eroticdungeongame.client.renderer.entity.EmptySeatRenderer;
import top.r3944realms.eroticdungeongame.content.block.blockentity.SpanishDonkeyBlockEntity;
import top.r3944realms.eroticdungeongame.content.block.type.SpanishDonkeyBlock;
import top.r3944realms.eroticdungeongame.content.particle.VerticalWhipSweepParticle;
import top.r3944realms.eroticdungeongame.content.particle.WhipScarParticle;
import top.r3944realms.eroticdungeongame.content.register.EDGBlockEntities;
import top.r3944realms.eroticdungeongame.content.register.EDGEntities;
import top.r3944realms.eroticdungeongame.content.register.EDGMenuTypes;
import top.r3944realms.eroticdungeongame.content.register.EDGParticleTypes;
import top.r3944realms.eroticdungeongame.util.WoodTypeHelper;

import java.util.HashMap;
import java.util.Map;

public class ClientHandler {
    public static class Game extends ClientHandler { }
    @net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = EroticDungeon.MOD_ID, bus = net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class Mod extends ClientHandler {
        @SubscribeEvent
        public static void onFMLClientSetUp (FMLClientSetupEvent event) {
//            event.enqueueWork(AnimationLayers::initialize);
            event.enqueueWork(() -> {
                MenuScreens.register(EDGMenuTypes.DUNGEON_CRAFTING_MENU.get(), DungeonCraftingScreen::new);
                EDGArmPose.init();
            });
        }
        private static final Map<WoodType, SpanishDonkeyBlockRenderer> SPANISH_DONKEY_RENDERERS = new HashMap<>();
        @SubscribeEvent
        public static void onRegisterRenderer (EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(EDGBlockEntities.IRON_CAGE_SEAT_BLOCK_ENTITY.get(), context -> new IronCageBlockRenderer());
            for (WoodType woodType : WoodTypeHelper.SUPPORTED_WOOD_TYPES) {
                SpanishDonkeyBlockRenderer renderer = new SpanishDonkeyBlockRenderer(woodType);
                SPANISH_DONKEY_RENDERERS.put(woodType, renderer);
            }
            event.registerBlockEntityRenderer(
                    EDGBlockEntities.SPANISH_DONKEY_BLOCK_ENTITY.get(),
                    new BlockEntityRendererProvider<>() {
                        @Override
                        public @NotNull BlockEntityRenderer<SpanishDonkeyBlockEntity> create(@NotNull Context context) {
                            return new BlockEntityRenderer<>() {
                                private final Map<WoodType, SpanishDonkeyBlockRenderer> renderers = SPANISH_DONKEY_RENDERERS;

                                @Override
                                public void render(@NotNull SpanishDonkeyBlockEntity blockEntity, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource multiBufferSource, int packedLight, int packedOverlay) {
                                    BlockState state = blockEntity.getBlockState();
                                    // 从方块状态获取WoodType
                                    WoodType woodType;
                                    if (state.getBlock() instanceof SpanishDonkeyBlock spanishDonkeyBlock) {
                                        woodType = spanishDonkeyBlock.getWoodType();
                                    } else throw new RuntimeException("Unknown blockType: " + state.getBlock().getClass());
                                    SpanishDonkeyBlockRenderer renderer = renderers.get(woodType);
                                    if (renderer != null) {
                                        renderer.render(blockEntity, partialTick, poseStack, multiBufferSource, packedLight, packedOverlay);
                                    }
                                }
                            };

                        }
                    }
            );
            event.registerEntityRenderer(EDGEntities.SEAT.get(), EmptySeatRenderer::new);
        }
        @SubscribeEvent
        public static void onRegisterParticles (RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(
                    EDGParticleTypes.VERTICAL_WHIP_SWEEP.get(),
                    VerticalWhipSweepParticle.Provider::new
            );
            event.registerSpriteSet(
                    EDGParticleTypes.WHIP_SCAR.get(),
                    WhipScarParticle.Provider::new
            );
        }
    }
}
