package gtnhqol.smartmoving.mixin;

import gtnhqol.smartmoving.LocalControl;
import gtnhqol.smartmoving.client.SmartMovingPlayer;
import gtnhqol.smartmoving.compat.EntityPlayerSP;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.smart.moving.SmartMovingSelf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The calls PlayerAPI made into the source's SmartMovingPlayerBase. */
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin implements SmartMovingPlayer, LocalControl {

    @Unique
    private EntityPlayerSP smartmoving$facade;

    @Unique
    private boolean smartmoving$wasFlying;

    @Override
    public EntityPlayerSP smartmoving$facade() {
        return smartmoving$facade;
    }

    @Override
    public void smartmoving$setFacade(EntityPlayerSP facade) {
        smartmoving$facade = facade;
    }

    /** The state, with its fields brought up to date; call {@code smartmoving$facade.store()} after changing them. */
    @Unique
    private SmartMovingSelf smartmoving$load() {
        EntityPlayerSP sp = EntityPlayerSP.of((LocalPlayer) (Object) this);
        sp.load();
        sp.readInput();
        return sp.self();
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void smartmoving$beforeUpdate(CallbackInfo ci) {
        smartmoving$load().beforeOnUpdate();
        smartmoving$facade.store();
    }

    @Inject(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;sendPosition()V"))
    private void smartmoving$beforePosition(CallbackInfo ci) {
        SmartMovingSelf moving = smartmoving$load();
        // The server has to shrink its box first: the position that follows may not fit a standing player.
        if (moving.heightOffset != 0) moving.addToSendQueue();
        smartmoving$facade.store();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void smartmoving$afterUpdate(CallbackInfo ci) {
        SmartMovingSelf moving = smartmoving$load();
        moving.afterOnUpdate();
        smartmoving$facade.store();
    }

    @Inject(method = "aiStep", at = @At("HEAD"))
    private void smartmoving$beforeLivingUpdate(CallbackInfo ci) {
        smartmoving$wasFlying = ((LocalPlayer) (Object) this).getAbilities().flying;
        SmartMovingSelf moving = smartmoving$load();
        if (moving.isActive()) moving.beforeOnLivingUpdate();
        smartmoving$facade.store();
    }

    @Inject(method = "aiStep", at = @At("TAIL"))
    private void smartmoving$afterLivingUpdate(CallbackInfo ci) {
        SmartMovingSelf moving = smartmoving$load();
        if (moving.isActive()) moving.afterOnLivingUpdate();
        smartmoving$facade.store();
    }

    //#if >=26.1.2
    @Inject(method = "applyInput", at = @At("TAIL"))
    //#else
    @Inject(method = "serverAiStep", at = @At("TAIL"))
    //#endif
    private void smartmoving$actionState(CallbackInfo ci) {
        SmartMovingSelf moving = smartmoving$load();
        moving.tickEssential();
        if (moving.isActive()) moving.updateEntityActionState(false);
        smartmoving$facade.store();
    }

    @Inject(method = "isCrouching", at = @At("HEAD"), cancellable = true)
    private void smartmoving$notCrouching(CallbackInfoReturnable<Boolean> cir) {
        if (smartmoving$facade != null && smartmoving$facade.self().heightOffset != 0) cir.setReturnValue(false);
    }

    @Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
    private void smartmoving$noPushOut(double x, double z, CallbackInfo ci) {
        if (smartmoving$facade != null && !smartmoving$facade.self().mayPushOutOfBlocks()) ci.cancel();
    }

    @Override
    public boolean smartmoving$isActive() {
        return smartmoving$facade != null && smartmoving$facade.self() != null && smartmoving$facade.self().isActive();
    }

    @Override
    public void smartmoving$travel(Vec3 input) {
        LocalPlayer player = (LocalPlayer) (Object) this;
        float strafe = (float) input.x;
        float forward = (float) input.z;
        //#if >=26.1.2
        // the source's inputs are the signs of the keys, scaled as every living entity's are
        strafe *= 0.98F;
        forward *= 0.98F;
        //#endif
        SmartMovingSelf moving = smartmoving$load();
        moving.moveEntityWithHeading(strafe, forward);
        smartmoving$facade.store();
        smartmoving$moved();
        //#if <=1.21.1
        player.calculateEntityAnimation(false);
        //#endif
    }

    @Override
    public void smartmoving$moved() {
        if (smartmoving$facade == null) return;
        smartmoving$load();
        smartmoving$facade.statistics.calculateAllStats();
    }

    @Override
    public boolean smartmoving$jump() {
        smartmoving$facade.self().jump();
        return true;
    }

    @Override
    public boolean smartmoving$isSneaking() {
        return smartmoving$facade.self().isSneaking();
    }

    @Override
    public boolean smartmoving$isSwimming() {
        return smartmoving$facade.self().isSwimming;
    }

    @Override
    public boolean smartmoving$isClimbingLadderOrVine() {
        return smartmoving$facade.self().isOnLadderOrVine();
    }

    @Override
    public boolean smartmoving$mutesSteps() {
        SmartMovingSelf moving = smartmoving$facade.self();
        return moving.isSliding || moving.isCrawling || !moving.canTriggerWalking();
    }
}
