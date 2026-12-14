package artifacts.client.item.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class NecklaceModel extends HumanoidModel<HumanoidRenderState> {

    public NecklaceModel(ModelPart root) {
        super(root, RenderTypes::entityTranslucent);
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        // In 1.20.1 the scale surrounded body.render, including the body's
        // animation pivot. A scale on the body part itself leaves that pivot
        // unscaled and moves necklaces too far down when crouching.
        root().xScale = root().yScale = root().zScale = 0.51F;
    }
}
