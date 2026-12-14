package artifacts.client.item.mesh;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.world.entity.HumanoidArm;

import java.util.Set;

public final class ArmsMeshDefinitions {

    private ArmsMeshDefinitions() {
    }

    public static MeshDefinition retainArm(MeshDefinition mesh, HumanoidArm arm) {
        mesh.getRoot().retainPartsAndChildren(Set.of(arm == HumanoidArm.LEFT ? "left_arm" : "right_arm"));
        return mesh;
    }

    private static MeshDefinition createEmptyArms(CubeListBuilder leftArm, CubeListBuilder rightArm, boolean hasSlimArms) {
        MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);

        mesh.getRoot().addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        mesh.getRoot().addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));

        float armWidth = hasSlimArms ? 3 : 4;
        mesh.getRoot().getChild("left_arm").addOrReplaceChild(
                "artifact",
                leftArm,
                PartPose.offset(-1 + armWidth / 2, 10, 0)
        );
        mesh.getRoot().getChild("right_arm").addOrReplaceChild(
                "artifact",
                rightArm,
                PartPose.offset(1 - armWidth / 2, 10, 0)
        );

        return mesh;
    }

    private static MeshDefinition createArms(CubeListBuilder leftArm, CubeListBuilder rightArm, boolean hasSlimArms) {
        float armWidth = hasSlimArms ? 3 : 4;

        leftArm.texOffs(0, 0);
        leftArm.addBox(-armWidth / 2, -12, -2, armWidth, 12, 4, new CubeDeformation(0.5F));
        rightArm.texOffs(16, 0);
        rightArm.addBox(-armWidth / 2, -12, -2, armWidth, 12, 4, new CubeDeformation(0.5F));

        return createEmptyArms(leftArm, rightArm, hasSlimArms);
    }

    private static MeshDefinition createSleevedArms(CubeListBuilder leftArm, CubeListBuilder rightArm, boolean hasSlimArms) {
        float armWidth = hasSlimArms ? 3 : 4;

        leftArm.texOffs(0, 16);
        leftArm.addBox(-armWidth / 2, -12, -2, armWidth, 12, 4, new CubeDeformation(0.75F));
        rightArm.texOffs(16, 16);
        rightArm.addBox(-armWidth / 2, -12, -2, armWidth, 12, 4, new CubeDeformation(0.75F));

        return createArms(leftArm, rightArm, hasSlimArms);
    }

    public static MeshDefinition createGlove(boolean hasSlimArms) {
        return createSleevedArms(CubeListBuilder.create(), CubeListBuilder.create(), hasSlimArms);
    }

    public static MeshDefinition createMechanicalGlove(boolean hasSlimArms) {
        float armWidth = hasSlimArms ? 3 : 4;
        CubeListBuilder leftArm = CubeListBuilder.create()
                .texOffs(32, 48).mirror()
                .addBox(-armWidth / 2, -12, -2, armWidth, 12, 4, new CubeDeformation(0.01F))
                .texOffs(48, 48).mirror()
                .addBox(-armWidth / 2, -12, -2, armWidth, 12, 4, new CubeDeformation(0.26F));
        CubeListBuilder rightArm = CubeListBuilder.create()
                .texOffs(40, 16)
                .addBox(-armWidth / 2, -12, -2, armWidth, 12, 4, new CubeDeformation(0.01F))
                .texOffs(40, 32)
                .addBox(-armWidth / 2, -12, -2, armWidth, 12, 4, new CubeDeformation(0.26F));
        return createEmptyArms(leftArm, rightArm, hasSlimArms);
    }

    public static MeshDefinition createClaws(boolean hasSlimArms) {
        CubeListBuilder leftArm = CubeListBuilder.create();
        CubeListBuilder rightArm = CubeListBuilder.create();

        // claw 1 lower
        leftArm.texOffs(0, 0);
        leftArm.addBox(hasSlimArms ? -2 : -1.5F, 0, -1.5F, 3, 5, 1);
        rightArm.texOffs(8, 0);
        rightArm.addBox(hasSlimArms ? -1 : -1.5F, 0, -1.5F, 3, 5, 1);

        // claw 2 lower
        leftArm.texOffs(0, 6);
        leftArm.addBox(hasSlimArms ? -2 : -1.5F, 0, 0.5F, 3, 5, 1);
        rightArm.texOffs(8, 6);
        rightArm.addBox(hasSlimArms ? -1 : -1.5F, 0, 0.5F, 3, 5, 1);

        // claw 1 upper
        leftArm.texOffs(16, 0);
        leftArm.addBox(hasSlimArms ? 1 : 1.5F, 0, -1.5F, 1, 4, 1);
        rightArm.texOffs(20, 0);
        rightArm.addBox(hasSlimArms ? -2 : -2.5F, 0, -1.5F, 1, 4, 1);

        // claw 2 upper
        leftArm.texOffs(16, 6);
        leftArm.addBox(hasSlimArms ? 1 : 1.5F, 0, 0.5F, 1, 4, 1);
        rightArm.texOffs(20, 6);
        rightArm.addBox(hasSlimArms ? -2 : -2.5F, 0, 0.5F, 1, 4, 1);

        return createEmptyArms(leftArm, rightArm, hasSlimArms);
    }

    public static MeshDefinition createPocketPiston(boolean hasSlimArms) {
        CubeListBuilder leftArm = CubeListBuilder.create();
        CubeListBuilder rightArm = CubeListBuilder.create();
        CubeListBuilder leftPistonHead = CubeListBuilder.create();
        CubeListBuilder rightPistonHead = CubeListBuilder.create();

        float armWidth = hasSlimArms ? 3 : 4;
        float armDepth = 4;
        float d = 0.5F / 4 + 0.01F;

        // piston base
        CubeDeformation baseDeformation = new CubeDeformation(d * armWidth, d * 3, d * armDepth);
        leftArm.texOffs(0, 0);
        leftArm.addBox(-armWidth / 2, -3, -armDepth / 2, armWidth, 3, armDepth, baseDeformation);
        rightArm.texOffs(16, 0);
        rightArm.addBox(-armWidth / 2, -3, -armDepth / 2, armWidth, 3, armDepth, baseDeformation);

        // piston rod
        CubeDeformation rodDeformation = new CubeDeformation(d * armWidth / 2, 0, d * armDepth / 2);
        leftPistonHead.texOffs(0, 12);
        leftPistonHead.addBox(-(armWidth - 2) / 2, -2 + d * 3, -(armDepth - 2) / 2, armWidth - 2, 2, armDepth - 2, rodDeformation);
        rightPistonHead.texOffs(16, 12);
        rightPistonHead.addBox(-(armWidth - 2) / 2, -2 + d * 3, -(armDepth - 2) / 2, armWidth - 2, 2, armDepth - 2, rodDeformation);

        // piston head
        CubeDeformation headDeformation = new CubeDeformation(d * armWidth, d, d * armDepth);
        leftPistonHead.texOffs(0, 7);
        leftPistonHead.addBox(-armWidth / 2, d * 3 + d, -armDepth / 2, armWidth, 1, armDepth, headDeformation);
        rightPistonHead.texOffs(16, 7);
        rightPistonHead.addBox(-armWidth / 2, d * 3 + d, -armDepth / 2, armWidth, 1, armDepth, headDeformation);

        MeshDefinition mesh = ArmsMeshDefinitions.createEmptyArms(leftArm, rightArm, hasSlimArms);
        mesh.getRoot()
                .getChild("left_arm")
                .getChild("artifact")
                .addOrReplaceChild("piston_head", leftPistonHead, PartPose.ZERO);
        mesh.getRoot()
                .getChild("right_arm")
                .getChild("artifact")
                .addOrReplaceChild("piston_head", rightPistonHead, PartPose.ZERO);

        return mesh;
    }
}
