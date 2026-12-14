package artifacts.client.item.renderer;

import artifacts.client.item.ArmsModelSet;
import artifacts.client.item.ArtifactLayers;
import net.minecraft.util.LightCoordsUtil;

/**
 * The original stone uses only the Fire Gauntlet emissive arm overlay.
 */
public final class MagmaStoneRenderer extends GloveArtifactRenderer {
    private MagmaStoneRenderer() {
        super(getTextureId("fire_gauntlet/fire_gauntlet_wide_overlay"),
                getTextureId("fire_gauntlet/fire_gauntlet_slim_overlay"),
                null, null,
                ArmsModelSet.bake(ArtifactLayers.GLOVE));
    }

    public static MagmaStoneRenderer create() {
        return new MagmaStoneRenderer();
    }

    @Override
    protected int getLight(int packedLight) {
        return LightCoordsUtil.FULL_BRIGHT;
    }
}
