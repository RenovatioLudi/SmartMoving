package gtnhqol.smartmoving.mixin;

//#if <=1.21.1
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import gtnhqol.smartmoving.client.render.Poses;
import gtnhqol.smartmoving.client.render.SmartPose;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The cape hangs from the body, wherever Smart Moving's animation puts it. */
@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin {

    @Unique
    private static final String SMARTMOVING$RENDER = "render(Lcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/client/player/AbstractClientPlayer;FFFFFF)V";

    @Unique
    private boolean smartmoving$pushed;

    @Inject(method = SMARTMOVING$RENDER, at = @At("HEAD"))
    private void smartmoving$follow(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        SmartPose pose = Poses.current;
        smartmoving$pushed = pose != null && pose.own;
        if (!smartmoving$pushed) return;
        poseStack.pushPose();
        poseStack.translate(pose.body.m30(), pose.body.m31(), pose.body.m32());
        poseStack.mulPose(pose.body.getNormalizedRotation(new Quaternionf()));
    }

    @WrapOperation(method = SMARTMOVING$RENDER, at = @At(value = "INVOKE",
            target = "Lcom/mojang/math/Axis;rotationDegrees(F)Lorg/joml/Quaternionf;", ordinal = 0))
    private Quaternionf smartmoving$limit(Axis axis, float degrees, Operation<Quaternionf> original) {
        SmartPose pose = Poses.current;
        return original.call(axis, pose == null ? degrees : Math.min(degrees, pose.capeLimit));
    }

    @Inject(method = SMARTMOVING$RENDER, at = @At("RETURN"))
    private void smartmoving$done(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        if (smartmoving$pushed) poseStack.popPose();
        smartmoving$pushed = false;
    }
}
//#endif
