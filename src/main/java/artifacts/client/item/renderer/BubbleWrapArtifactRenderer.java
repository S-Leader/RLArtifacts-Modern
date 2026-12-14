package artifacts.client.item.renderer;

import artifacts.client.item.model.BubbleWrapModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

public class BubbleWrapArtifactRenderer extends SimpleArtifactRenderer {

    public BubbleWrapArtifactRenderer(BubbleWrapModel model) {
        super(getTextureId("bubble_wrap"), null, model);
    }

    @Override
    protected void transformPose(HumanoidRenderState state, PoseStack poseStack) {
        poseStack.scale(7F / 6F, 7F / 6F, 7F / 6F);
        poseStack.scale(1, 1, state.legsEquipment.isEmpty() ? 1.1F : 1.2F);
    }
}
