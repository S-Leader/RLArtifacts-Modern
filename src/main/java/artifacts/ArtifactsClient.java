package artifacts;

import artifacts.client.CloudInABottleInputHandler;
import artifacts.client.item.ArtifactLayers;
import artifacts.client.mimic.MimicModel;
import artifacts.registry.ModItems;
import net.minecraft.client.Minecraft;

public class ArtifactsClient {

    public static void setup() {
    }

    public static boolean isConnectedToRemoteServer() {
        return !Minecraft.getInstance().hasSingleplayerServer()
                && Minecraft.getInstance().getConnection() != null;
    }

    public static void onClientTick(Minecraft instance) {
        CloudInABottleInputHandler.onClientTick(instance);
    }

    public static void onClientStarted() {
        if (!ModItems.PLASTIC_DRINKING_HAT.isBound()) {
            Artifacts.LOGGER.error("Detected broken mod state, skipping input registration");
        }

    }

    public static void registerLayerDefinitions(ArtifactLayers.LayerRegistration registration) {
        ArtifactLayers.register(registration);
        registration.register(MimicModel.LAYER_LOCATION, MimicModel::createLayer);
        registration.register(MimicModel.CHEST_LAYER_LOCATION, MimicModel::createChestLayer);
    }

}
