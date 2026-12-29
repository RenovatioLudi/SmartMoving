package gtnhqol.smartmoving.forge;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.smartmoving.Packets;
import gtnhqol.smartmoving.Platform;
import gtnhqol.smartmoving.client.ClientHooks;
import gtnhqol.smartmoving.client.HudBars;
import gtnhqol.smartmoving.compat.KeyBinding;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

/** The client half of the entry point; only {@link ForgeEntry} calls it, and only on the client. */
final class ForgeClient {

    private ForgeClient() {
    }

    static void init(IEventBus modBus) {
        List<KeyBinding> keys = ClientHooks.init();
        for (KeyBinding key : keys) {
            int code = key.defaultKey > 0 ? key.defaultKey : InputConstants.UNKNOWN.getValue();
            key.mapping = new KeyMapping(key.name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, code,
                    key.category);
        }
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            for (KeyBinding key : keys) e.register(key.mapping);
        });
        // the source drew the bars from the sleep fade: under the chat, not over it
        modBus.addListener((RegisterGuiOverlaysEvent e) -> e.registerBelow(VanillaGuiOverlay.SLEEP_FADE.id(), "bars",
                (gui, graphics, partialTick, width, height) -> {
                    if (!Minecraft.getInstance().options.hideGui) HudBars.render(graphics);
                }));

        ForgeNet.TO_CLIENT.addListener((NetworkEvent.ServerCustomPayloadEvent event) -> {
            NetworkEvent.Context context = event.getSource().get();
            context.setPacketHandled(true);
            byte[] data = event.getPayload().readByteArray();
            context.enqueueWork(() -> ClientHooks.onPacket(data));
        });
        Platform.toServer = data -> {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection == null || !ForgeNet.TO_SERVER.isRemotePresent(connection.getConnection())) return;
            connection.send(ForgeNet.build(NetworkDirection.PLAY_TO_SERVER, Packets.TO_SERVER_ID, data));
        };

        // the source listened to both phases of the tick
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> ClientHooks.onTick());
        MinecraftForge.EVENT_BUS.addListener((ClientChatReceivedEvent e) -> {
            if (ClientHooks.onChat(e.getMessage().getString())) e.setCanceled(true);
        });
    }
}
