package gtnhqol.smartmoving.fabric;

import gtnhqol.smartmoving.Packets;
import gtnhqol.smartmoving.Platform;
import gtnhqol.smartmoving.server.ServerHooks;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
//#if >=1.21.1
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
//#else
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
//#endif
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

/** The entry point on both sides: the packets and the server half. */
public final class FabricEntry implements ModInitializer {

    @Override
    public void onInitialize() {
        Platform.configRoot = FabricLoader.getInstance().getGameDir();
        ServerLifecycleEvents.SERVER_STARTING.register(ServerHooks::onServerStarting);

        //#if >=26.1.2
        PayloadTypeRegistry.serverboundPlay().register(Packets.ToServer.TYPE, Packets.ToServer.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(Packets.ToClient.TYPE, Packets.ToClient.CODEC);
        //#elif >=1.21.1
        PayloadTypeRegistry.playC2S().register(Packets.ToServer.TYPE, Packets.ToServer.CODEC);
        PayloadTypeRegistry.playS2C().register(Packets.ToClient.TYPE, Packets.ToClient.CODEC);
        //#endif

        //#if >=1.21.1
        ServerPlayNetworking.registerGlobalReceiver(Packets.ToServer.TYPE,
                (payload, context) -> ServerHooks.onPacket(context.player(), payload.data()));
        Platform.toPlayer = (player, data) -> {
            if (ServerPlayNetworking.canSend(player, Packets.ToClient.TYPE)) {
                ServerPlayNetworking.send(player, new Packets.ToClient(data));
            }
        };
        //#else
        ServerPlayNetworking.registerGlobalReceiver(Packets.TO_SERVER_ID, (server, player, handler, buf, sender) -> {
            byte[] data = buf.readByteArray(); // read now: the buffer is released after this call
            server.execute(() -> ServerHooks.onPacket(player, data));
        });
        Platform.toPlayer = (player, data) -> {
            if (!ServerPlayNetworking.canSend(player, Packets.TO_CLIENT_ID)) return;
            FriendlyByteBuf buf = PacketByteBufs.create();
            buf.writeByteArray(data);
            ServerPlayNetworking.send(player, Packets.TO_CLIENT_ID, buf);
        };
        //#endif
    }
}
