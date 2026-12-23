package gtnhqol.smartmoving.mixin;

import gtnhqol.smartmoving.client.SmartMovingPlayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

    /** A teleport: the source re-checks whether the player has to crawl where they landed. */
    @Inject(method = "handleMovePlayer", at = @At("TAIL"))
    private void smartmoving$teleported(ClientboundPlayerPositionPacket packet, CallbackInfo ci) {
        if (Minecraft.getInstance().player instanceof SmartMovingPlayer player && player.smartmoving$facade() != null) {
            player.smartmoving$facade().load();
            player.smartmoving$facade().self().beforeSetPositionAndRotation();
        }
    }
}
