package gtnhqol.smartmoving.mixin;

//#if <=1.20.1
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import gtnhqol.smartmoving.client.render.Poses;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The name stays where the small box puts it, a little lower, though the model is drawn a block down. */
@Mixin(PlayerRenderer.class)
public abstract class NameTagMixin {

    @Unique
    private static final String SMARTMOVING$NAME = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;"
            + "Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @Unique
    private boolean smartmoving$raised;

    @Inject(method = SMARTMOVING$NAME, at = @At("HEAD"))
    private void smartmoving$raise(CallbackInfo ci, @Local(argsOnly = true) AbstractClientPlayer player,
            @Local(argsOnly = true) PoseStack poseStack) {
        smartmoving$raised = Poses.isSmall(player);
        if (smartmoving$raised) {
            poseStack.pushPose();
            poseStack.translate(0F, 0.8F, 0F);
        }
    }

    @Inject(method = SMARTMOVING$NAME, at = @At("RETURN"))
    private void smartmoving$done(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        if (smartmoving$raised) poseStack.popPose();
        smartmoving$raised = false;
    }
}
//#elif <=1.21.1
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import gtnhqol.smartmoving.client.render.Poses;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The name stays where the small box puts it, a little lower, though the model is drawn a block down. */
@Mixin(PlayerRenderer.class)
public abstract class NameTagMixin {

    @Unique
    private static final String SMARTMOVING$NAME = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;"
            + "Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;IF)V";

    @Unique
    private boolean smartmoving$raised;

    @Inject(method = SMARTMOVING$NAME, at = @At("HEAD"))
    private void smartmoving$raise(CallbackInfo ci, @Local(argsOnly = true) AbstractClientPlayer player,
            @Local(argsOnly = true) PoseStack poseStack) {
        smartmoving$raised = Poses.isSmall(player);
        if (smartmoving$raised) {
            poseStack.pushPose();
            poseStack.translate(0F, 0.8F, 0F);
        }
    }

    @Inject(method = SMARTMOVING$NAME, at = @At("RETURN"))
    private void smartmoving$done(CallbackInfo ci, @Local(argsOnly = true) PoseStack poseStack) {
        if (smartmoving$raised) poseStack.popPose();
        smartmoving$raised = false;
    }
}
//#endif
