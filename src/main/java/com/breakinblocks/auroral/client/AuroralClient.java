package com.breakinblocks.auroral.client;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.client.footprint.SnowFootprintManager;
import com.breakinblocks.auroral.client.gui.ColdBrewingStandScreen;
import com.breakinblocks.auroral.client.model.AuroralNautilusArmorModel;
import com.breakinblocks.auroral.client.model.AuroralNautilusModel;
import com.breakinblocks.auroral.client.particle.AuroraSparkleParticle;
import com.breakinblocks.auroral.client.particle.ShimmerParticle;
import com.breakinblocks.auroral.client.renderer.AuroraSkyRenderer;
import com.breakinblocks.auroral.client.renderer.AuroralNautilusRenderer;
import com.breakinblocks.auroral.client.renderer.AuroralSnowletteRenderer;
import com.breakinblocks.auroral.client.renderer.ShimmerweaveVisorLayer;
import com.breakinblocks.auroral.client.renderer.StarShotRenderer;
import com.breakinblocks.auroral.client.renderer.ThrownShimmerSpearRenderer;
import com.breakinblocks.auroral.registry.ModEntities;
import com.breakinblocks.auroral.registry.ModMenuTypes;
import com.breakinblocks.auroral.registry.ModParticles;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

@EventBusSubscriber(modid = Auroral.MOD_ID, value = Dist.CLIENT)
public class AuroralClient {

    public static void init(IEventBus eventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory) ConfigurationScreen::new);
        eventBus.addListener(AuroralClient::registerLayerDefinitions);
        registerRenderers(eventBus);
        registerParticleProviders(eventBus);
        registerMenuScreens(eventBus);
        eventBus.addListener(AuroralClient::addEntityLayers);

        Auroral.LOGGER.debug("Auroral client initialized");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void addEntityLayers(EntityRenderersEvent.AddLayers event) {
        var modelSet = event.getContext().getModelSet();
        for (var skin : event.getSkins()) {
            AvatarRenderer<?> playerRenderer = event.getPlayerRenderer(skin);
            if (playerRenderer != null) {
                playerRenderer.addLayer(new ShimmerweaveVisorLayer(playerRenderer, modelSet));
            }
            AvatarRenderer<?> mannequinRenderer = event.getMannequinRenderer(skin);
            if (mannequinRenderer != null) {
                mannequinRenderer.addLayer(new ShimmerweaveVisorLayer(mannequinRenderer, modelSet));
            }
        }
        for (EntityType<?> type : event.getEntityTypes()) {
            EntityRenderer<?, ?> renderer = event.getRenderer(type);
            if (renderer instanceof LivingEntityRenderer livingRenderer
                    && livingRenderer.getModel() instanceof HumanoidModel) {
                livingRenderer.addLayer(new ShimmerweaveVisorLayer(livingRenderer, modelSet));
            }
        }
    }

    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(AuroralNautilusModel.LAYER_LOCATION, AuroralNautilusModel::createBodyLayer);
        event.registerLayerDefinition(AuroralNautilusArmorModel.LAYER_LOCATION, AuroralNautilusArmorModel::createBodyLayer);
    }

    private static void registerRenderers(IEventBus eventBus) {
        var renderers = DependentDeferredRegister.createEntityRenderers(Auroral.MOD_ID);
        renderers.registerRenderer(ModEntities.AURORAL_NAUTILUS, AuroralNautilusRenderer::new);
        renderers.registerRenderer(ModEntities.THROWN_SHIMMER_SPEAR, ThrownShimmerSpearRenderer::new);
        renderers.registerRenderer(ModEntities.STAR_SHOT, StarShotRenderer::new);
        renderers.registerRenderer(ModEntities.AURORAL_SNOWLETTE, AuroralSnowletteRenderer::new);
        renderers.register(eventBus);
    }

    private static void registerParticleProviders(IEventBus eventBus) {
        var particles = DependentDeferredRegister.createParticleProviders(Auroral.MOD_ID);
        particles.registerSpriteRegistration(ModParticles.AURORA_SPARKLE, AuroraSparkleParticle.Provider::new);
        particles.registerSpriteRegistration(ModParticles.BASIN_INFUSE, ShimmerParticle.BasinInfuseProvider::new);
        particles.registerSpriteRegistration(ModParticles.STAR_TRAIL, ShimmerParticle.StarTrailProvider::new);
        particles.registerSpriteRegistration(ModParticles.FROST, ShimmerParticle.FrostProvider::new);
        particles.registerSpriteRegistration(ModParticles.SHIMMER, ShimmerParticle.ShimmerProvider::new);
        particles.register(eventBus);
    }

    private static void registerMenuScreens(IEventBus eventBus) {
        var screens = DependentDeferredRegister.createMenuScreens(Auroral.MOD_ID);
        screens.registerScreen(ModMenuTypes.COLD_BREWING_STAND, ColdBrewingStandScreen::new);
        screens.register(eventBus);
    }

    @SubscribeEvent
    public static void onClientDisconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientAuroraState.reset();
        SnowFootprintManager.clear();
        AuroraMusicHandler.forceStop();
        AuroraSkyRenderer.reset();
    }
}
