package artifacts.client.item.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class BubbleWrapModel extends HumanoidModel<HumanoidRenderState> {
    public BubbleWrapModel(ModelPart root) {
        super(root, RenderTypes::entityTranslucent);
    }

    public static MeshDefinition createBubbleWrap() {
        MeshDefinition mesh = createMesh(CubeDeformation.NONE, 0.0F);
        mesh.getRoot().addOrReplaceChild(
                "body",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-5.0F, 3.0F, -3.0F, 10.0F, 8.0F, 6.0F),
                PartPose.ZERO
        );
        for (String part : new String[]{"head", "left_arm", "right_arm", "left_leg", "right_leg"}) {
            mesh.getRoot().clearChild(part).clearRecursively();
        }
        return mesh;
    }
}
