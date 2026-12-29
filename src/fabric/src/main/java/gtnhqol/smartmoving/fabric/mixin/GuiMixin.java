package gtnhqol.smartmoving.fabric.mixin;

//#if <=1.21.1
import gtnhqol.smartmoving.client.HudBars;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#endif
//#if 1.21.1
import net.minecraft.client.DeltaTracker;
//#endif
import org.spongepowered.asm.mixin.Mixin;

/**
 * The bars are drawn where the source drew them, from the sleep fade, so the chat goes over them. Fabric's HUD callback
 * comes after the chat here; later versions register a HUD element instead.
 */
@Mixin(net.minecraft.client.gui.Gui.class)
public abstract class GuiMixin {

    //#if 1.20.1
    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;getSleepTimer()I", ordinal = 0))
    private void smartmoving$bars(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
        HudBars.render(graphics);
    }
    //#elif 1.21.1
    @Inject(method = "renderSleepOverlay", at = @At("HEAD"))
    private void smartmoving$bars(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        HudBars.render(graphics);
    }
    //#endif
}
