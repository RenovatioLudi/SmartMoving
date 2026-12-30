package gtnhqol.smartmoving.mixin;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.Pose;
import net.minecraft.tags.BlockTags;
import gtnhqol.smartmoving.LocalControl;
import gtnhqol.smartmoving.client.SmartMovingPlayer;
import gtnhqol.smartmoving.compat.EntityPlayerSP;
import net.minecraft.client.player.LocalPlayer;
//#if <=1.21.1
import gtnhqol.smartmoving.client.SprintKey;
import net.minecraft.client.KeyMapping;
//#endif
import net.minecraft.world.phys.Vec3;
import net.smart.moving.SmartMovingSelf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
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

    // from 26.3 the game sends the position after all entities have ticked, not from the player's own tick
    //#if <=26.2
    @Inject(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;sendPosition()V"))
    //#else
    @Inject(method = "sendChanges", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;sendPosition()V"))
    //#endif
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
        // a sleeper gets no input ticks, so the mod has to be stood down from here
        if (((LocalPlayer) (Object) this).isSleeping()) moving.tickEssential();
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
        LocalPlayer player = (LocalPlayer) (Object) this;
        // 1.7.10's scaled-down sneaking input ends the game's sprint, before Smart Moving decides its own
        if (moving.isActive() && player.isShiftKeyDown() && player.isSprinting()) player.setSprinting(false);
        if (moving.isActive()) moving.updateEntityActionState(false);
        smartmoving$facade.store();
    }

    /** The game's sneak-to-sink, which 1.7.10 did not have: Smart Moving's swimming and diving sink by themselves. */
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;isAffectedByFluids()Z"), require = 0)
    private boolean smartmoving$noSneakSink(LocalPlayer player, Operation<Boolean> original) {
        return !smartmoving$isActive() && original.call(player);
    }

    //#if <=1.21.1
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z"), require = 0)
    private boolean smartmoving$grabTakesSprint(KeyMapping key, Operation<Boolean> original) {
        return original.call(key) && !SprintKey.takenByGrab(key);
    }
    //#endif

    @Inject(method = "isCrouching", at = @At("HEAD"), cancellable = true)
    private void smartmoving$notCrouching(CallbackInfoReturnable<Boolean> cir) {
        if (smartmoving$facade == null) return;
        SmartMovingSelf moving = smartmoving$facade.self();
        LocalPlayer player = (LocalPlayer) (Object) this;
        if (moving.heightOffset != 0) {
            cir.setReturnValue(false);
        } else if (moving.isActive() && !player.isPassenger()) {
            cir.setReturnValue(player.getPose() == Pose.CROUCHING);
        }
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
    public boolean smartmoving$vanillaClimbing() {
        SmartMovingSelf moving = smartmoving$facade.self();
        // while the player is small or in water the mod's own travel has to run, which is what ends those states
        if (moving.heightOffset != 0 || moving.isSwimming || moving.isDiving || moving.isDipping) return false;
        if (moving.isClimbing || moving.isCrawlClimbing || moving.isCeilingClimbing) return false;
        LocalPlayer player = (LocalPlayer) (Object) this;
        BlockState state = player.level().getBlockState(player.blockPosition());
        return state.is(Blocks.POWDER_SNOW) || state.is(BlockTags.CLIMBABLE)
                && !(state.getBlock() instanceof LadderBlock) && !(state.getBlock() instanceof VineBlock);
    }

    @Override
    public boolean smartmoving$mutesSteps() {
        SmartMovingSelf moving = smartmoving$facade.self();
        return moving.isSliding || moving.isCrawling || !moving.canTriggerWalking();
    }
}
