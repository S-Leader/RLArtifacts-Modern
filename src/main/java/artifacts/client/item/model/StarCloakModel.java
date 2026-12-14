package artifacts.client.item.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class StarCloakModel extends HumanoidModel<HumanoidRenderState> {
    public StarCloakModel(ModelPart root) {
        super(root, RenderTypes::entityCutout);
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        boolean hoodUp = state.headEquipment.isEmpty()
                && !artifacts.client.item.EquipmentRenderState.from(state).wearingDrinkingHat;
        head.getChild("hood_up").visible = hoodUp;
        body.getChild("hood_down").visible = !hoodUp;
    }

    public static MeshDefinition createStarCloak() {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        PartDefinition root = mesh.getRoot();

        // HumanoidModel.createMesh includes full player body cubes. Rendering
        // those cubes with the cloak texture creates the blue sheet in front of
        // the player, so replace the two rendered base parts with empty pivots.
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        head.clearRecursively();
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);

        // Keep the original 1.12 hierarchy and pivots exactly. Flattening these
        // pieces changes both the collar position and the three cloak panels.
        PartDefinition cloak = body.addOrReplaceChild(
                "cloak",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0.0F, 0.4F, 2.96F, 0.0436F, 0.0F, 0.0F)
        );
        cloak.addOrReplaceChild(
                "neck",
                CubeListBuilder.create().texOffs(32, 6).addBox(-5.5F, -24.8F, 2.5F, 11.0F, 4.0F, 5.0F),
                PartPose.offsetAndRotation(0.0F, 23.6F, -8.96F, -0.0436F, 0.0F, 0.0F)
        );
        cloak.addOrReplaceChild(
                "cloak_left",
                CubeListBuilder.create().texOffs(14, 0).addBox(-6.6F, -9.6F, -0.38F, 6.0F, 20.0F, 1.0F),
                PartPose.offsetAndRotation(0.0F, 10.0F, -0.18F, 0.0F, -0.0436F, 0.1309F)
        );
        cloak.addOrReplaceChild(
                "cloak_right",
                CubeListBuilder.create().texOffs(13, 21).addBox(-3.0F, -10.0F, -0.5F, 6.0F, 20.0F, 1.0F),
                PartPose.offsetAndRotation(3.6F, 9.9F, -0.06F, 0.0F, 0.0436F, -0.1309F)
        );
        cloak.addOrReplaceChild(
                "cloak_center",
                CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, 0.0F, -1.0F, 5.0F, 20.0F, 2.0F),
                PartPose.offsetAndRotation(0.0F, 0.1F, -0.31F, 0.0436F, 0.0F, 0.0F)
        );
        body.addOrReplaceChild(
                "hood_down",
                CubeListBuilder.create().texOffs(38, 0).addBox(-5.0F, -24.5F, 3.0F, 10.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F)
        );
        head.addOrReplaceChild(
                "hood_up",
                CubeListBuilder.create().texOffs(0, 44).addBox(-5.0F, -33.5F, -5.0F, 10.0F, 10.0F, 10.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F)
        );
        for (String part : new String[]{"left_arm", "right_arm", "left_leg", "right_leg"}) {
            root.clearChild(part).clearRecursively();
        }
        return mesh;
    }
}
