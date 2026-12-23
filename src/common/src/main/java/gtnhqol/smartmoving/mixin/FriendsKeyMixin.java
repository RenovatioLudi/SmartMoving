package gtnhqol.smartmoving.mixin;

//#if >=26.2
import gtnhqol.smartmoving.LocalControl;
import gtnhqol.smartmoving.compat.KeyBinding;
import net.minecraft.client.KeyMapping;
import net.smart.moving.SmartMovingContext;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#endif
import org.spongepowered.asm.mixin.Mixin;

/**
 * 26.2 put the Friends screen on O, which is Smart Moving's "faster" key. While the speed keys work (creative mode by
 * default), the press stays with them; otherwise the game keeps it.
 */
@Mixin(net.minecraft.client.Minecraft.class)
public abstract class FriendsKeyMixin {

    //#if >=26.2
    @Inject(method = "toggleFriendsScreen", at = @At("HEAD"), cancellable = true)
    private void smartmoving$leaveTheSpeedKey(CallbackInfoReturnable<Boolean> cir) {
        net.minecraft.client.Minecraft mc = (net.minecraft.client.Minecraft) (Object) this;
        // the speed keys are not read while Smart Moving steps aside (elytra, riptide, spectator, riding)
        if (!(mc.player instanceof LocalControl player) || !player.smartmoving$isActive()
            || !gtnhqol.smartmoving.compat.Minecraft.getMinecraft().inGameHasFocus
            || !SmartMovingContext.Config.isUserSpeedEnabled() || SmartMovingContext.Config.isUserSpeedAlwaysDefault())
            return;
        KeyMapping friends = mc.options.keyFriends;
        if (smartmoving$sameKey(SmartMovingContext.Options.keyBindSpeedIncrease, friends)
            || smartmoving$sameKey(SmartMovingContext.Options.keyBindSpeedDecrease, friends))
            cir.setReturnValue(false);
    }

    private static boolean smartmoving$sameKey(KeyBinding ours, KeyMapping theirs) {
        return ours != null && ours.mapping != null && !ours.mapping.isUnbound()
            && ((KeyMappingAccessor) ours.mapping).smartmoving$getKey().equals(((KeyMappingAccessor) theirs).smartmoving$getKey());
    }
    //#endif
}
