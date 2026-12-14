package artifacts.client.item.renderer;

import artifacts.client.item.model.StarCloakModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HappyGhastRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

public class StarCloakArtifactRenderer extends SimpleArtifactRenderer {

    private final StarCloakModel ghastModel;

    public StarCloakArtifactRenderer(StarCloakModel humanoidModel, StarCloakModel ghastModel) {
        super(getTextureId("star_cloak", "star_cloak"), getTextureId("star_cloak", "star_cloak_overlay"), humanoidModel);
        this.ghastModel = ghastModel;
    }

    @Override
    public void render(ItemStack stack, LivingEntityRenderState state, EntityModel<?> entityModel, int slotIndex,
                       PoseStack poseStack, SubmitNodeCollector collector, int light) {
        boolean happyGhast = state.entityType == EntityType.HAPPY_GHAST;
        if (state.entityType != EntityType.GHAST && !happyGhast) {
            super.render(stack, state, entityModel, slotIndex, poseStack, collector, light);
            return;
        }

        // The ghast has no humanoid pose. Keep it separate from player renders,
        // including the state consumed later by the deferred model renderer.
        HumanoidRenderState cloakState = new HumanoidRenderState();
        cloakState.entityType = state.entityType;
        cloakState.ageInTicks = state.ageInTicks;
        cloakState.outlineColor = state.outlineColor;
        if (state instanceof HappyGhastRenderState happyGhastState) {
            // A harness covers the head, so use the same folded hood as a player's helmet.
            cloakState.headEquipment = happyGhastState.bodyItem;
        }
        poseStack.pushPose();
        // GhastRenderer now bakes its 4.5 scale and height correction into the
        // model root. Layers no longer inherit them from the renderer's pose.
        entityModel.root().translateAndRotate(poseStack);
        // The Happy Ghast's body pivot is 1.6 model pixels above the Ghast's.
        poseStack.translate(0, (happyGhast ? 24.1F : 25.7F) / 16F, 0);
        poseStack.scale(1.8F, 1.8F, 1.8F);
        renderModelWithFoil(ghastModel, cloakState, poseStack, collector, getTexture(cloakState), light, false);
        renderModelWithFoil(ghastModel, cloakState, poseStack, collector, getFullBrightOverlayTexture(cloakState), LightCoordsUtil.FULL_BRIGHT, false);
        poseStack.popPose();
    }
}
