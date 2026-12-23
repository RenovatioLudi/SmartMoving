package gtnhqol.smartmoving.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import gtnhqol.smartmoving.client.SmartMovingPlayer;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {

    /** The source computed the field of view from its own faded movement speed. */
    @ModifyExpressionValue(method = "getFieldOfViewModifier", at = @At(value = "INVOKE",
            //#if <=1.20.1
            target = "Lnet/minecraft/client/player/AbstractClientPlayer;getAttributeValue(Lnet/minecraft/world/entity/ai/attributes/Attribute;)D"))
            //#else
            target = "Lnet/minecraft/client/player/AbstractClientPlayer;getAttributeValue(Lnet/minecraft/core/Holder;)D"))
            //#endif
    private double smartmoving$fovSpeed(double speed) {
        if ((Object) this instanceof SmartMovingPlayer player && player.smartmoving$facade() != null) {
            return player.smartmoving$facade().self().getFOVSpeed((float) speed);
        }
        return speed;
    }
}
