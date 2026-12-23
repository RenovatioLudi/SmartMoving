package gtnhqol.smartmoving.neoforge;

import gtnhqol.smartmoving.Packets;
import gtnhqol.smartmoving.Platform;
import gtnhqol.smartmoving.server.ServerHooks;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * The entry point on both sides: the packets and the server half. The packets are optional, so a client or a server
 * without the mod can still connect.
 */
@Mod(Platform.MODID)
public final class NeoForgeEntry {

    public NeoForgeEntry(IEventBus modBus) {
        Platform.configRoot = FMLPaths.GAMEDIR.get();
        Platform.livingJump = CommonHooks::onLivingJump;
        Platform.toPlayer = (player, data) -> {
            //#if >=26.1.2
            if (player.connection.hasChannel(Packets.ToClient.TYPE)) {
            //#else
            if (player.connection.hasChannel(Packets.ToClient.TYPE.id())) {
            //#endif
                PacketDistributor.sendToPlayer(player, new Packets.ToClient(data));
            }
        };
        NeoForge.EVENT_BUS.addListener((ServerStartingEvent e) -> ServerHooks.onServerStarting(e.getServer()));
        modBus.addListener(NeoForgeEntry::registerPayloads);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playToServer(Packets.ToServer.TYPE, Packets.ToServer.CODEC, (payload, context) -> {
            if (context.player() instanceof ServerPlayer player) ServerHooks.onPacket(player, payload.data());
        });
        registrar.playToClient(Packets.ToClient.TYPE, Packets.ToClient.CODEC,
                (payload, context) -> ClientHandlers.packet(payload));
    }
}
