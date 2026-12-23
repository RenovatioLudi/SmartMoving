package gtnhqol.smartmoving.mixin;

//#if <=1.20.1
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//#endif
import gtnhqol.smartmoving.LocalControl;
import gtnhqol.smartmoving.SmartMovingBody;
import gtnhqol.smartmoving.server.ServerPlayerFacade;
import gtnhqol.smartmoving.server.SmartMovingServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerMixin implements SmartMovingBody {

    @Unique
    private boolean smartmoving$small;

    @Override
    public boolean smartmoving$isSmall() {
        return smartmoving$small;
    }

    @Override
    public void smartmoving$setSmall(boolean small) {
        if (small == smartmoving$small) return;
        smartmoving$small = small;
        ((Player) (Object) this).refreshDimensions();
    }

    //#if <=1.20.1
    @WrapMethod(method = "checkMovementStatistics(DDD)V")
    private void smartmoving$movementStats(double x, double y, double z, Operation<Void> original) {
        if (!((Object) this instanceof SmartMovingServerPlayer server)) {
            original.call(x, y, z);
            return;
        }
        ServerPlayerFacade facade = server.smartmoving$facade();
        facade.moving.beforeAddMovingHungerBatch();
        try {
            original.call(x, y, z);
        } finally {
            facade.moving.afterAddMovementStat();
        }
    }
    //#endif

    /** Smart Moving's own crawl, swim and dive replace the game's swimming and crawling poses. */
    @Inject(method = "updatePlayerPose", at = @At("HEAD"), cancellable = true)
    private void smartmoving$pose(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        boolean active = self instanceof LocalControl local && local.smartmoving$isActive();
        if (!smartmoving$small && !active) return;
        if (self.isSpectator() || self.isSleeping() || self.isAutoSpinAttack() || self.isFallFlying()) return;
        boolean crouch = !smartmoving$small && self.isShiftKeyDown() && !self.getAbilities().flying;
        self.setPose(crouch ? Pose.CROUCHING : Pose.STANDING);
        ci.cancel();
    }

    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void smartmoving$travel(Vec3 input, CallbackInfo ci) {
        if ((Object) this instanceof LocalControl local && local.smartmoving$isActive()) {
            local.smartmoving$travel(input);
            ci.cancel();
        }
    }

    /** The end of vanilla's travel, which the local player only reaches when Smart Moving is not moving them. */
    @Inject(method = "travel", at = @At("TAIL"))
    private void smartmoving$travelled(Vec3 input, CallbackInfo ci) {
        if ((Object) this instanceof LocalControl local) local.smartmoving$moved();
    }

    @Inject(method = "isStayingOnGroundSurface", at = @At("HEAD"), cancellable = true)
    private void smartmoving$edge(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LocalControl local && local.smartmoving$isActive()) {
            cir.setReturnValue(local.smartmoving$isSneaking());
        }
    }

    @Inject(method = "isPushedByFluid", at = @At("HEAD"), cancellable = true)
    private void smartmoving$flow(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LocalControl local && local.smartmoving$isActive() && local.smartmoving$isSwimming()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "updateSwimming", at = @At("HEAD"), cancellable = true)
    private void smartmoving$noVanillaSwimming(CallbackInfo ci) {
        if ((Object) this instanceof LocalControl local && local.smartmoving$isActive()) {
            ((Player) (Object) this).setSwimming(false);
            ci.cancel();
        }
    }

    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void smartmoving$muteSteps(BlockPos pos, BlockState state, CallbackInfo ci) {
        if ((Object) this instanceof LocalControl local && local.smartmoving$isActive() && local.smartmoving$mutesSteps()) {
            ci.cancel();
        }
    }

    /** The server drops the game's movement exhaustion: the client reports what Smart Moving makes of it. */
    @Inject(method = "causeFoodExhaustion", at = @At("HEAD"), cancellable = true)
    private void smartmoving$exhaustion(float exhaustion, CallbackInfo ci) {
        if ((Object) this instanceof SmartMovingServerPlayer server) {
            ServerPlayerFacade facade = server.smartmoving$facade();
            if (!facade.passesExhaustion() && facade.moving.isAddExhaustionDisabled()) ci.cancel();
        }
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void smartmoving$beforeLivingUpdate(CallbackInfo ci) {
        if ((Object) this instanceof SmartMovingServerPlayer server) {
            server.smartmoving$facade().moving.beforeOnLivingUpdate();
        }
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void smartmoving$afterLivingUpdate(CallbackInfo ci) {
        if ((Object) this instanceof SmartMovingServerPlayer server) {
            server.smartmoving$facade().moving.afterOnLivingUpdate();
        }
    }
}
