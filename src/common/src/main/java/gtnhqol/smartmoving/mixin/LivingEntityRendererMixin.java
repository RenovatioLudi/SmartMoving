package gtnhqol.smartmoving.mixin;

//#if <=1.21.1
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import gtnhqol.smartmoving.client.render.Poses;
import gtnhqol.smartmoving.client.render.SmartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Turns the whole player model, and everything drawn on it, as the pose's outer node says. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/model/EntityModel;prepareMobModel(Lnet/minecraft/world/entity/Entity;FFF)V"))
    private void smartmoving$turn(CallbackInfo ci, @Local(argsOnly = true) LivingEntity entity,
            @Local(argsOnly = true) PoseStack poseStack) {
        SmartPose pose = Poses.current;
        if (pose == null || entity != Poses.currentPlayer) return;
        Poses.turn(poseStack, pose);
    }

    @ModifyExpressionValue(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isDiscrete()Z"))
    private boolean smartmoving$nameDistance(boolean discrete, @Local(argsOnly = true) LivingEntity entity) {
        Boolean sneaking = entity instanceof AbstractClientPlayer player ? Poses.sneakingName(player) : null;
        return sneaking == null ? discrete : sneaking;
    }
}
//#else
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import gtnhqol.smartmoving.client.render.PoseState;
import gtnhqol.smartmoving.client.render.Poses;
import gtnhqol.smartmoving.client.render.SmartPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Turns the whole player model, and everything drawn on it, as the pose's outer node says. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    // the second translate of the method, right before the model is handed over to be drawn
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;"
            + "Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V", ordinal = 1,
                    shift = At.Shift.AFTER))
    private void smartmoving$turn(CallbackInfo ci, @Local(argsOnly = true) LivingEntityRenderState state,
            @Local(argsOnly = true) PoseStack poseStack) {
        SmartPose pose = state instanceof PoseState holder ? holder.smartmoving$pose() : null;
        if (pose == null) return;
        Poses.turn(poseStack, pose);
    }

    @ModifyExpressionValue(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isDiscrete()Z"))
    private boolean smartmoving$nameDistance(boolean discrete, @Local(argsOnly = true) LivingEntity entity) {
        Boolean sneaking = entity instanceof AbstractClientPlayer player ? Poses.sneakingName(player) : null;
        return sneaking == null ? discrete : sneaking;
    }
}
//#endif
