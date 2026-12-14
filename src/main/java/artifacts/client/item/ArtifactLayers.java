package artifacts.client.item;

import artifacts.Artifacts;
import artifacts.client.hallowstar.HallowStarModel;
import artifacts.client.item.mesh.ArmsMeshDefinitions;
import artifacts.client.item.mesh.BeltMeshDefinitions;
import artifacts.client.item.mesh.BodyMeshDefinitions;
import artifacts.client.item.mesh.HeadMeshDefinitions;
import artifacts.client.item.model.BubbleWrapModel;
import artifacts.client.item.model.SacrificialAmuletModel;
import artifacts.client.item.model.StarCloakModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelType;

import java.util.function.Function;
import java.util.function.Supplier;

public class ArtifactLayers {

    public static final ModelLayerLocation AMULET = new ModelLayerLocation(Artifacts.id("sacrificial_amulet"), "main");
    public static final ModelLayerLocation BUBBLE_WRAP = new ModelLayerLocation(Artifacts.id("bubble_wrap"), "main");
    public static final ModelLayerLocation STAR_CLOAK = new ModelLayerLocation(Artifacts.id("star_cloak"), "main");
    public static final ModelLayerLocation ULTIMATE = new ModelLayerLocation(Artifacts.id("ultimate_pendant"), "main");

    public static final ModelLayerLocation
            DRINKING_HAT = createLayerLocation("drinking_hat"),

    PANIC_NECKLACE = createLayerLocation("panic_necklace"),
            PENDANT = createLayerLocation("pendant"),

    CLOUD_IN_A_BOTTLE = createLayerLocation("cloud_in_a_bottle"),
            ANTIDOTE_VESSEL = createLayerLocation("antidote_vessel"),

    WHOOPEE_CUSHION = createLayerLocation("whoopee_cushion");

    public static final ArmsModelSet<ModelLayerLocation>
            CLAWS = createArmsLayerLocation("claws"),
            GLOVE = createArmsLayerLocation("glove"),
            MECHANICAL_GLOVE = createArmsLayerLocation("mechanical_glove"),
            POCKET_PISTON = createArmsLayerLocation("pocket_piston");

    public static ModelLayerLocation createLayerLocation(String name) {
        return new ModelLayerLocation(Artifacts.id(name), name);
    }

    public static ArmsModelSet<ModelLayerLocation> createArmsLayerLocation(String name) {
        return new ArmsModelSet<>(
                createLayerLocation(name + "_left_wide"),
                createLayerLocation(name + "_right_wide"),
                createLayerLocation(name + "_left_slim"),
                createLayerLocation(name + "_right_slim")
        );
    }

    private static Supplier<LayerDefinition> layer(Supplier<MeshDefinition> mesh, int textureWidth, int textureHeight) {
        return () -> LayerDefinition.create(mesh.get(), textureWidth, textureHeight);
    }

    public static void register(LayerRegistration registration) {
        registration.register(AMULET, () -> LayerDefinition.create(SacrificialAmuletModel.createAmulet(), 32, 16));
        registration.register(BUBBLE_WRAP, () -> LayerDefinition.create(BubbleWrapModel.createBubbleWrap(), 32, 32));
        registration.register(STAR_CLOAK, () -> LayerDefinition.create(StarCloakModel.createStarCloak(), 64, 64));
        registration.register(HallowStarModel.LAYER_LOCATION, HallowStarModel::createLayer);
        registration.register(ULTIMATE, layer(BodyMeshDefinitions::createUltimatePendant, 64, 32));

        registration.register(DRINKING_HAT, layer(HeadMeshDefinitions::createDrinkingHat, 64, 32));

        registration.register(PANIC_NECKLACE, layer(BodyMeshDefinitions::createPanicNecklace, 64, 48));
        registration.register(PENDANT, layer(BodyMeshDefinitions::createPendant, 64, 48));

        registration.register(CLOUD_IN_A_BOTTLE, layer(BeltMeshDefinitions::createCloudInABottle, 32, 32));
        registration.register(ANTIDOTE_VESSEL, layer(BeltMeshDefinitions::createAntidoteVessel, 32, 32));

        registration.registerArms(CLAWS, ArmsMeshDefinitions::createClaws, 32, 16);
        registration.registerArms(GLOVE, ArmsMeshDefinitions::createGlove, 32, 32);
        registration.registerArms(MECHANICAL_GLOVE, ArmsMeshDefinitions::createMechanicalGlove, 64, 64);
        registration.registerArms(POCKET_PISTON, ArmsMeshDefinitions::createPocketPiston, 32, 16);

        registration.register(WHOOPEE_CUSHION, layer(HeadMeshDefinitions::createWhoopeeCushion, 32, 16));
    }

    @FunctionalInterface
    public interface LayerRegistration {

        void register(ModelLayerLocation layerLocation, Supplier<LayerDefinition> supplier);

        default void registerArms(ArmsModelSet<ModelLayerLocation> layerLocations, Function<Boolean, MeshDefinition> factory, int textureWidth, int textureHeight) {
            for (PlayerModelType modelType : PlayerModelType.values()) {
                for (HumanoidArm arm : HumanoidArm.values()) {
                    register(layerLocations.get(arm, modelType), layer(() -> ArmsMeshDefinitions.retainArm(factory.apply(modelType == PlayerModelType.SLIM), arm), textureWidth, textureHeight));
                }
            }
        }
    }
}
