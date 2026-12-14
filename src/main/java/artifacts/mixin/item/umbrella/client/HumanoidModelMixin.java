package artifacts.mixin.item.umbrella.client;

import artifacts.registry.ModItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {

    @Shadow
    @Final
    public ModelPart rightArm;
    @Shadow
    @Final
    public ModelPart leftArm;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("HEAD"))
    private void setUmbrellaArmPose(HumanoidRenderState state, CallbackInfo ci) {
        // THROW_TRIDENT is the target version's name for the original
        // THROW_SPEAR pose. The umbrella remains upright until used to block.
        if (isUpright(state, HumanoidArm.RIGHT)) state.rightArmPose = HumanoidModel.ArmPose.THROW_TRIDENT;
        if (isUpright(state, HumanoidArm.LEFT)) state.leftArmPose = HumanoidModel.ArmPose.THROW_TRIDENT;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
            at = @At(value = "FIELD", opcode = Opcodes.GETFIELD,
                    target = "Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;mainArm:Lnet/minecraft/world/entity/HumanoidArm;", ordinal = 0))
    private void reduceHandSwing(HumanoidRenderState state, CallbackInfo ci) {
        if (isUpright(state, HumanoidArm.RIGHT)) rightArm.xRot /= 8;
        if (isUpright(state, HumanoidArm.LEFT)) leftArm.xRot /= 8;
    }

    private static boolean isUpright(HumanoidRenderState state, HumanoidArm arm) {
        boolean usingArm = state.isUsingItem
                && (state.useItemHand == InteractionHand.MAIN_HAND) == (arm == state.mainArm);
        return state.getUseItemStackForArm(arm).is(ModItems.UMBRELLA) && !usingArm;
    }
}
