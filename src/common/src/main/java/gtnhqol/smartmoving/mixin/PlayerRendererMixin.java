package gtnhqol.smartmoving.mixin;

//#if <=1.21.1
import com.mojang.blaze3d.vertex.PoseStack;
import gtnhqol.smartmoving.client.render.Poses;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The source's RenderPlayer: the pose of each frame and the small player's lower model. */
@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {

    @Unique
    private static final String SMARTMOVING$RENDER = "render(Lnet/minecraft/client/player/AbstractClientPlayer;FF"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @Inject(method = SMARTMOVING$RENDER, at = @At("HEAD"))
    private void smartmoving$pose(AbstractClientPlayer player, float yaw, float partialTicks, PoseStack poseStack,
            net.minecraft.client.renderer.MultiBufferSource buffers, int light, CallbackInfo ci) {
        // the angles as LivingEntityRenderer.render is about to work them out
        float bodyRot = Mth.rotLerp(partialTicks, player.yBodyRotO, player.yBodyRot);
        float headRot = Mth.rotLerp(partialTicks, player.yHeadRotO, player.yHeadRot);
        Poses.currentPlayer = player;
        Poses.current = Poses.compute(player, partialTicks, bodyRot, headRot - bodyRot,
                Mth.lerp(partialTicks, player.xRotO, player.getXRot()),
                player.walkAnimation.position(partialTicks), Math.min(player.walkAnimation.speed(partialTicks), 1F),
                player.tickCount + partialTicks, Poses.swing(player, partialTicks));
    }

    @Inject(method = SMARTMOVING$RENDER, at = @At("RETURN"))
    private void smartmoving$done(CallbackInfo ci) {
        Poses.current = null;
        Poses.currentPlayer = null;
    }

    @Inject(method = "getRenderOffset(Lnet/minecraft/client/player/AbstractClientPlayer;F)Lnet/minecraft/world/phys/Vec3;",
            at = @At("RETURN"), cancellable = true)
    private void smartmoving$lower(AbstractClientPlayer player, float partialTicks, CallbackInfoReturnable<Vec3> cir) {
        if (Poses.isSmall(player)) cir.setReturnValue(cir.getReturnValue().add(0.0, -1.0, 0.0));
    }

}
//#endif
