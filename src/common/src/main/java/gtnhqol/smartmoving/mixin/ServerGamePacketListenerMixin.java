package gtnhqol.smartmoving.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import gtnhqol.smartmoving.server.ServerPlayerFacade;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerMixin {

    @Shadow
    public ServerPlayer player;

    /** Everything a movement packet costs (walking, jumping) is one batch the client's hunger value replaces. */
    @WrapMethod(method = "handleMovePlayer")
    private void smartmoving$movePacket(ServerboundMovePlayerPacket packet, Operation<Void> original) {
        // the network thread only hands the packet over to the server thread
        //#if >=26.1.2
        boolean onServerThread = player.level().getServer().isSameThread();
        //#else
        boolean onServerThread = player.server.isSameThread();
        //#endif
        if (!onServerThread) {
            original.call(packet);
            return;
        }
        ServerPlayerFacade facade = ServerPlayerFacade.of(player);
        facade.moving.beforeAddMovingHungerBatch();
        try {
            original.call(packet);
        } finally {
            facade.moving.afterAddMovingHungerBatch();
        }
    }
}
