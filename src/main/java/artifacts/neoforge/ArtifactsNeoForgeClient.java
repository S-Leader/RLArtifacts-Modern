package artifacts.neoforge;

import artifacts.Artifacts;
import artifacts.ArtifactsClient;
import artifacts.client.CooldownOverlayRenderer;
import artifacts.client.item.ArtifactRenderers;
import artifacts.client.mimic.MimicRenderer;
import artifacts.integration.ModCompat;
import artifacts.neoforge.client.ArmRenderHandler;
import artifacts.neoforge.integration.curios.CuriosCompatClient;
import artifacts.registry.ModEntityTypes;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

public class ArtifactsNeoForgeClient {

    public ArtifactsNeoForgeClient(IEventBus modBus) {
        ArtifactsClient.setup();

        modBus.addListener(this::onClientSetup);
        modBus.addListener(this::registerGuiLayers);
        modBus.addListener(this::registerLayerDefinitions);
        modBus.addListener(this::registerEntityRenderers);

        if (ModCompat.CURIOS.isLoaded()) {
            ArmRenderHandler.setup();
        }
        if (ModCompat.CURIOS.isLoaded()) {
            CuriosCompatClient.setup(modBus);
        }

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post _) -> ArtifactsClient.onClientTick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener(this::onPlayerLoggingOut);
    }

    private void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(
                () -> {
                    ArtifactRenderers.register();
                    ArtifactsClient.onClientStarted();
                }
        );
    }

    private void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.HOTBAR, Artifacts.id("artifact_cooldowns"), CooldownOverlayRenderer::render);
    }

    private void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        ArtifactsClient.registerLayerDefinitions(event::registerLayerDefinition);
    }

    private void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.MIMIC.get(), MimicRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.HALLOW_STAR.get(), artifacts.client.hallowstar.HallowStarRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.ELECTRIC_SPARK.get(), net.minecraft.client.renderer.entity.NoopRenderer::new);
    }

    private void onPlayerLoggingOut(ClientPlayerNetworkEvent.LoggingOut ignored) {
        Artifacts.onClientDisconnect();
    }
}
