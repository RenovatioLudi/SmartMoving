package gtnhqol.smartmoving.mixin;

import gtnhqol.smartmoving.client.render.Poses;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#if >=26.1.2
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#endif

/** The player pictured in a screen keeps the game's pose, as the source left it. */
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {

    //#if <=1.21.1
    @Inject(method = "renderEntityInInventory", at = @At("HEAD"))
    private static void smartmoving$start(CallbackInfo ci) {
        Poses.inScreen = true;
    }

    @Inject(method = "renderEntityInInventory", at = @At("RETURN"))
    private static void smartmoving$end(CallbackInfo ci) {
        Poses.inScreen = false;
    }
    //#else
    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private static void smartmoving$start(CallbackInfoReturnable<EntityRenderState> cir) {
        Poses.inScreen = true;
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private static void smartmoving$end(CallbackInfoReturnable<EntityRenderState> cir) {
        Poses.inScreen = false;
    }
    //#endif
}
