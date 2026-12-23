package gtnhqol.smartmoving.mixin;

import gtnhqol.smartmoving.LocalControl;
import gtnhqol.smartmoving.server.SmartMovingServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

    @Inject(method = "jumpFromGround", at = @At("HEAD"), cancellable = true)
    private void smartmoving$jump(CallbackInfo ci) {
        if ((Object) this instanceof LocalControl local && local.smartmoving$isActive() && local.smartmoving$jump()) {
            ci.cancel();
        }
    }

    @Inject(method = "onClimbable", at = @At("HEAD"), cancellable = true)
    private void smartmoving$climbable(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LocalControl local && local.smartmoving$isActive()
                && !local.smartmoving$vanillaClimbing()) {
            cir.setReturnValue(local.smartmoving$isClimbingLadderOrVine());
        }
    }

    /** Smart Moving's diving sinks by itself. */
    @Inject(method = "goDownInWater", at = @At("HEAD"), cancellable = true)
    private void smartmoving$noSink(CallbackInfo ci) {
        if ((Object) this instanceof LocalControl local && local.smartmoving$isActive()) ci.cancel();
    }

    /** No suffocation for the half second after crawling, while the box grows back. */
    @Inject(method = "isInWall", at = @At("HEAD"), cancellable = true)
    private void smartmoving$inWall(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof SmartMovingServerPlayer server
                && server.smartmoving$facade().moving.crawlingCooldown > 0) {
            cir.setReturnValue(false);
        }
    }
}
