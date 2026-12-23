package gtnhqol.smartmoving.forge;

import gtnhqol.smartmoving.Packets;
import gtnhqol.smartmoving.Platform;
import gtnhqol.smartmoving.server.ServerHooks;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ICustomPacket;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.event.EventNetworkChannel;
import org.apache.commons.lang3.tuple.Pair;

/**
 * The packets on Forge 1.20.1: one event channel each way, named as on Fabric. Every channel accepts any remote version
 * and a missing channel too.
 */
final class ForgeNet {

    private static final String PROTOCOL = "1";
    static final EventNetworkChannel TO_SERVER = channel(Packets.TO_SERVER_ID);
    static final EventNetworkChannel TO_CLIENT = channel(Packets.TO_CLIENT_ID);

    private ForgeNet() {
    }

    private static EventNetworkChannel channel(ResourceLocation id) {
        return NetworkRegistry.newEventChannel(id, () -> PROTOCOL, v -> true, v -> true);
    }

    static void register() {
        TO_SERVER.addListener((NetworkEvent.ClientCustomPayloadEvent event) -> {
            NetworkEvent.Context context = event.getSource().get();
            context.setPacketHandled(true);
            ServerPlayer player = context.getSender();
            if (player == null) return;
            byte[] data = event.getPayload().readByteArray(); // read now: the buffer is released after this call
            context.enqueueWork(() -> ServerHooks.onPacket(player, data));
        });
        Platform.toPlayer = (player, data) -> {
            if (!TO_CLIENT.isRemotePresent(player.connection.connection)) return;
            player.connection.send(build(NetworkDirection.PLAY_TO_CLIENT, Packets.TO_CLIENT_ID, data));
        };
    }

    static Packet<?> build(NetworkDirection direction, ResourceLocation id, byte[] data) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeByteArray(data);
        ICustomPacket<Packet<?>> custom = direction.buildPacket(Pair.of(buf, 0), id);
        return custom.getThis();
    }
}
