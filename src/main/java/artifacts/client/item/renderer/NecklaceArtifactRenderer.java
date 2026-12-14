package artifacts.client.item.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

public class NecklaceArtifactRenderer extends SimpleArtifactRenderer {

    public NecklaceArtifactRenderer(String name, HumanoidModel<HumanoidRenderState> model) {
        super(getTextureId(name), null, model);
    }

    @Override
    protected void transformPose(HumanoidRenderState state, PoseStack poseStack) {
        if (state.isCrouching) {
            poseStack.translate(0, 0.2, 0);
        }
    }
}
