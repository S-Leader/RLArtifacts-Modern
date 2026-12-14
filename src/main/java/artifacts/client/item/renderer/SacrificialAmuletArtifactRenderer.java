package artifacts.client.item.renderer;

import artifacts.client.item.model.SacrificialAmuletModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

public class SacrificialAmuletArtifactRenderer extends SimpleArtifactRenderer {

    public SacrificialAmuletArtifactRenderer(SacrificialAmuletModel model) {
        super(getTextureId("sacrificial_amulet"), null, model);
    }

    @Override
    protected void transformPose(HumanoidRenderState state, PoseStack poseStack) {
        poseStack.translate(0, -0.02, 0);
        poseStack.scale(7F / 6F, 7F / 6F, 7F / 6F);
    }
}
