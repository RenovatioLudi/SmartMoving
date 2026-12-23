package gtnhqol.smartmoving.client;

import gtnhqol.smartmoving.compat.EntityPlayerSP;
import gtnhqol.smartmoving.mixin.CameraAccessor;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

/** Implemented on the local player by a mixin: where its Smart Moving state lives. */
public interface SmartMovingPlayer {

    EntityPlayerSP smartmoving$facade();

    void smartmoving$setFacade(EntityPlayerSP facade);

    /** Moves the camera to the new eye height at once: the source switched height without a glide. */
    static void resetCamera(LocalPlayer player) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getCameraEntity() != player) return;
        //#if <=26.1.2
        Camera camera = mc.gameRenderer.getMainCamera();
        //#else
        Camera camera = mc.gameRenderer.mainCamera();
        //#endif
        ((CameraAccessor) camera).smartmoving$setEyeHeight(player.getEyeHeight());
        ((CameraAccessor) camera).smartmoving$setEyeHeightOld(player.getEyeHeight());
    }
}
