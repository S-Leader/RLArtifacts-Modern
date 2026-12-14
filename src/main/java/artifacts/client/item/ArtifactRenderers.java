package artifacts.client.item;

import artifacts.client.item.model.*;
import artifacts.client.item.renderer.*;
import artifacts.equipment.client.EquipmentRenderingManager;
import artifacts.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public class ArtifactRenderers {

    public static void register() {
        // head
        register(ModItems.PLASTIC_DRINKING_HAT.value(), () -> SimpleArtifactRenderer.create("plastic_drinking_hat", new HumanoidModel<>(bakeLayer(ArtifactLayers.DRINKING_HAT), RenderTypes::entityCutout)));

        // necklace
        register(ModItems.PANIC_NECKLACE.value(), () -> new NecklaceArtifactRenderer("panic_necklace", new NecklaceModel(bakeLayer(ArtifactLayers.PANIC_NECKLACE))));
        register(ModItems.SHOCK_PENDANT.value(), () -> new NecklaceArtifactRenderer("shock_pendant", new NecklaceModel(bakeLayer(ArtifactLayers.PENDANT))));
        register(ModItems.FLAME_PENDANT.value(), () -> new NecklaceArtifactRenderer("flame_pendant", new NecklaceModel(bakeLayer(ArtifactLayers.PENDANT))));
        register(ModItems.THORN_PENDANT.value(), () -> new NecklaceArtifactRenderer("thorn_pendant", new NecklaceModel(bakeLayer(ArtifactLayers.PENDANT))));
        register(ModItems.ULTIMATE_PENDANT.value(), () -> new NecklaceArtifactRenderer("ultimate_pendant", new NecklaceModel(bakeLayer(ArtifactLayers.ULTIMATE))));
        register(ModItems.SACRIFICIAL_AMULET.value(), () -> new SacrificialAmuletArtifactRenderer(new SacrificialAmuletModel(bakeLayer(ArtifactLayers.AMULET))));

        // belt
        register(ModItems.CLOUD_IN_A_BOTTLE.value(), () -> BeltArtifactRenderer.create("cloud_in_a_bottle", CloudInABottleModel.create(ArtifactRenderers.bakeLayer(ArtifactLayers.CLOUD_IN_A_BOTTLE), RenderTypes::entityTranslucent, CharmPose.CLOUD_IN_A_BOTTLE)));
        register(ModItems.BOTTLED_FART.value(), () -> BeltArtifactRenderer.create("bottled_fart", CloudInABottleModel.create(bakeLayer(ArtifactLayers.CLOUD_IN_A_BOTTLE), RenderTypes::entityTranslucent, CharmPose.CLOUD_IN_A_BOTTLE)));
        register(ModItems.ANTIDOTE_VESSEL.value(), () -> BeltArtifactRenderer.create("antidote_vessel", BeltModel.create(ArtifactRenderers.bakeLayer(ArtifactLayers.ANTIDOTE_VESSEL), CharmPose.ANTIDOTE_VESSEL)));
        register(ModItems.BUBBLE_WRAP.value(), () -> new BubbleWrapArtifactRenderer(new BubbleWrapModel(bakeLayer(ArtifactLayers.BUBBLE_WRAP))));
        register(ModItems.WHOOPEE_CUSHION.value(), () -> SimpleArtifactRenderer.create("whoopee_cushion", new HumanoidModel<>(bakeLayer(ArtifactLayers.WHOOPEE_CUSHION), RenderTypes::entityCutout)));

        // hands
        register(ModItems.FERAL_CLAWS.value(), () -> GloveArtifactRenderer.create("feral_claws", "feral_claws", ArmsModelSet.bake(ArtifactLayers.CLAWS)));
        register(ModItems.POWER_GLOVE.value(), () -> GloveArtifactRenderer.create("power_glove", ArmsModelSet.bake(ArtifactLayers.GLOVE)));
        register(ModItems.MECHANICAL_GLOVE.value(), () -> GloveArtifactRenderer.create("mechanical_glove", ArmsModelSet.bake(ArtifactLayers.MECHANICAL_GLOVE)));
        register(ModItems.FIRE_GAUNTLET.value(), () -> GloveArtifactRenderer.createGlowing("fire_gauntlet", ArmsModelSet.bake(ArtifactLayers.GLOVE)));
        register(ModItems.POCKET_PISTON.value(), () -> GloveArtifactRenderer.create("pocket_piston", ArmsModelSet.bake(ArtifactLayers.POCKET_PISTON, PocketPistonModel::new)));
        register(ModItems.VAMPIRIC_GLOVE.value(), () -> GloveArtifactRenderer.create("vampiric_glove", ArmsModelSet.bake(ArtifactLayers.GLOVE)));
        register(ModItems.ELECTRIC_SHOCK_GLOVE.value(), () -> GloveArtifactRenderer.create("electric_shock_glove", ArmsModelSet.bake(ArtifactLayers.GLOVE)));
        register(ModItems.MAGMA_STONE.value(), () -> artifacts.client.item.renderer.MagmaStoneRenderer.create());

        // body
        register(ModItems.STAR_CLOAK.value(), () -> new StarCloakArtifactRenderer(new StarCloakModel(bakeLayer(ArtifactLayers.STAR_CLOAK)), new StarCloakModel(bakeLayer(ArtifactLayers.STAR_CLOAK))));
    }

    public static ModelPart bakeLayer(ModelLayerLocation layerLocation) {
        return Minecraft.getInstance().getEntityModels().bakeLayer(layerLocation);
    }

    public static void register(Item item, Supplier<ArtifactRenderer> rendererFactory) {
        EquipmentRenderingManager.registerArtifactRenderer(item, rendererFactory);
    }
}
