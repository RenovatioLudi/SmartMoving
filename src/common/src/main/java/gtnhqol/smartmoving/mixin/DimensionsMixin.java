package gtnhqol.smartmoving.mixin;

import gtnhqol.smartmoving.SmartMovingBody;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#if >=26.1.2
import net.minecraft.world.entity.Avatar;
//#else
import net.minecraft.world.entity.player.Player;
//#endif

/** A small Smart Moving player is 0.6 by 0.8 with the eye at 0.62, on both sides. */
//#if >=26.1.2
@Mixin(Avatar.class)
//#else
@Mixin(Player.class)
//#endif
public abstract class DimensionsMixin {

    //#if <=1.20.1
    @Inject(method = "getDimensions", at = @At("HEAD"), cancellable = true)
    private void smartmoving$dimensions(Pose pose, CallbackInfoReturnable<EntityDimensions> cir) {
        if (smartmoving$applies(pose)) cir.setReturnValue(EntityDimensions.scalable(0.6F, 0.8F));
    }

    @Inject(method = "getStandingEyeHeight", at = @At("HEAD"), cancellable = true)
    private void smartmoving$eyeHeight(Pose pose, EntityDimensions dimensions, CallbackInfoReturnable<Float> cir) {
        if (smartmoving$applies(pose)) cir.setReturnValue(0.62F);
    }
    //#else
    @Inject(method = "getDefaultDimensions", at = @At("HEAD"), cancellable = true)
    private void smartmoving$dimensions(Pose pose, CallbackInfoReturnable<EntityDimensions> cir) {
        if (smartmoving$applies(pose)) {
            cir.setReturnValue(EntityDimensions.scalable(0.6F, 0.8F).withEyeHeight(0.62F));
        }
    }
    //#endif

    @org.spongepowered.asm.mixin.Unique
    private boolean smartmoving$applies(Pose pose) {
        return (pose == Pose.STANDING || pose == Pose.CROUCHING)
                && (Object) this instanceof SmartMovingBody body && body.smartmoving$isSmall();
    }
}
