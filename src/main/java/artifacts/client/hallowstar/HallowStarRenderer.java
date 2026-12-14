package artifacts.client.hallowstar;

import artifacts.Artifacts;
import artifacts.entity.HallowStarEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;

public class HallowStarRenderer extends EntityRenderer<HallowStarEntity, EntityRenderState> {
    private static final Identifier TEXTURE = Artifacts.id("textures/entity/hallow_star/hallow_star.png");
    private final HallowStarModel model;

    public HallowStarRenderer(EntityRendererProvider.Context context) {
        super(context);
        model = new HallowStarModel(context.bakeLayer(HallowStarModel.LAYER_LOCATION));
        shadowRadius = 0.3F;
    }

    @Override
    public EntityRenderState createRenderState() {
        return new EntityRenderState();
    }

    @Override
    public void submit(EntityRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        collector.submitModel(model, state, pose, RenderTypes.entityCutout(TEXTURE),
                LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        super.submit(state, pose, collector, camera);
    }
}
