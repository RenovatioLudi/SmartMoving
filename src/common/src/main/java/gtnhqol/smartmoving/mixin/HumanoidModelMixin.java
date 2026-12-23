package gtnhqol.smartmoving.mixin;

//#if <=1.21.1
import gtnhqol.smartmoving.client.render.Poses;
import gtnhqol.smartmoving.client.render.SmartPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Puts the frame's pose on the player model after the game's own animation. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {

    @Unique
    private static final String SMARTMOVING$SETUP = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V";

    @Unique
    private boolean smartmoving$posed;

    /** The game leaves some positions and the scales as they are, so a posed model is put back first. */
    @Inject(method = SMARTMOVING$SETUP, at = @At("HEAD"))
    private void smartmoving$restore(CallbackInfo ci) {
        if (!smartmoving$posed) return;
        smartmoving$posed = false;
        HumanoidModel<?> model = (HumanoidModel<?>) (Object) this;
        for (ModelPart part : new ModelPart[] {model.head, model.hat, model.body, model.rightArm, model.leftArm,
                model.rightLeg, model.leftLeg}) {
            part.resetPose();
            part.xScale = part.yScale = part.zScale = 1F;
        }
    }

    @Inject(method = SMARTMOVING$SETUP, at = @At("TAIL"))
    private void smartmoving$pose(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, CallbackInfo ci) {
        SmartPose pose = Poses.current;
        if (pose == null || entity != Poses.currentPlayer) return;
        Poses.apply((HumanoidModel<?>) (Object) this, pose, SmartPose.SKIN);
        smartmoving$posed = pose.own;
    }
}
//#else
import gtnhqol.smartmoving.client.render.ArmorKind;
import gtnhqol.smartmoving.client.render.PoseState;
import gtnhqol.smartmoving.client.render.Poses;
import gtnhqol.smartmoving.client.render.SmartPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Puts the frame's pose on the player model and its armor after the game's own animation. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin implements ArmorKind {

    @Unique
    private int smartmoving$kind = SmartPose.SKIN;

    @Override
    public void smartmoving$setKind(int kind) {
        smartmoving$kind = kind;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void smartmoving$pose(HumanoidRenderState state, CallbackInfo ci) {
        SmartPose pose = state instanceof PoseState holder ? holder.smartmoving$pose() : null;
        if (pose != null) Poses.apply((HumanoidModel<?>) (Object) this, pose, smartmoving$kind);
    }
}
//#endif
