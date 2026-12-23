package gtnhqol.smartmoving.mixin;

//#if >=26.1.2
import gtnhqol.smartmoving.client.render.PoseState;
import gtnhqol.smartmoving.client.render.Poses;
import gtnhqol.smartmoving.client.render.SmartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The source's RenderPlayer: the pose of each frame, the small player's lower model and its name tag. */
@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;"
            + "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void smartmoving$pose(Avatar avatar, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        PoseState holder = (PoseState) state;
        holder.smartmoving$setPose(null);
        holder.smartmoving$setSmall(false);
        if (!(avatar instanceof AbstractClientPlayer player)) return;
        holder.smartmoving$setPose(Poses.compute(player, partialTicks, state.bodyRot, state.yRot, state.xRot,
                state.walkAnimationPos, state.walkAnimationSpeed, state.ageInTicks, Poses.swing(player, partialTicks)));

        SmartPose pose = holder.smartmoving$pose();
        if (pose != null) {
            // the game draws the cape out by this angle; the source held it back as the body leans over
            float out = 6F + state.capeLean / 2F + state.capeFlap;
            if (out > pose.capeLimit) state.capeFlap -= out - pose.capeLimit;
        }

        Boolean sneakingName = Poses.sneakingName(player);
        if (sneakingName != null) state.isDiscrete = sneakingName;
        holder.smartmoving$setSmall(Poses.isSmall(player));
        // the name stays where the small box puts it, a little lower, though the model is drawn a block down
        if (holder.smartmoving$isSmall() && state.nameTagAttachment != null) {
            state.nameTagAttachment = state.nameTagAttachment.add(0.0, 0.8, 0.0);
        }
    }

    @Inject(method = "getRenderOffset(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)"
            + "Lnet/minecraft/world/phys/Vec3;", at = @At("RETURN"), cancellable = true)
    private void smartmoving$lower(AvatarRenderState state, CallbackInfoReturnable<Vec3> cir) {
        if (((PoseState) state).smartmoving$isSmall()) cir.setReturnValue(cir.getReturnValue().add(0.0, -1.0, 0.0));
    }
}
//#endif
