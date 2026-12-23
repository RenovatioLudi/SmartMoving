package gtnhqol.smartmoving.server;

import gtnhqol.smartmoving.Platform;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.smart.moving.SmartMovingPacketStream;
import net.smart.moving.SmartMovingServer;
import net.smart.moving.SmartMovingServerComm;
import net.smart.moving.config.SmartMovingConfig;

/** The server half's entry points, called by the loader. */
public final class ServerHooks {

    private ServerHooks() {
    }

    /** A dedicated server reads its own options file; a single player or LAN server uses the player's options. */
    public static void onServerStarting(MinecraftServer server) {
        SmartMovingConfig config = server.isDedicatedServer() || Platform.integratedServerConfig == null
                ? new SmartMovingConfig()
                : Platform.integratedServerConfig.get();
        SmartMovingServer.initialize(Platform.gameDir().toFile(), server.getDefaultGameType().getId(), config);
    }

    /** One packet from a client, on the server thread. */
    public static void onPacket(ServerPlayer player, byte[] data) {
        SmartMovingPacketStream.receivePacket(data, SmartMovingServerComm.instance, ServerPlayerFacade.of(player));
    }
}
