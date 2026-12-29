package gtnhqol.smartmoving.fabric;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.smartmoving.Packets;
import gtnhqol.smartmoving.Platform;
import gtnhqol.smartmoving.client.ClientHooks;
import gtnhqol.smartmoving.client.HudBars;
import gtnhqol.smartmoving.compat.KeyBinding;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
//#if <=1.21.1
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
//#else
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;
//#endif
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//#if <=1.20.1
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
//#endif
import net.minecraft.client.KeyMapping;

/** The client's entry point (fabric.mod.json, "client"). */
public final class FabricClient implements ClientModInitializer {

    //#if >=26.1.2
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Platform.MODID, "main"));
    //#endif

    @Override
    public void onInitializeClient() {
        for (KeyBinding key : ClientHooks.init()) register(key);

        //#if >=1.21.1
        ClientPlayNetworking.registerGlobalReceiver(Packets.ToClient.TYPE,
                (payload, context) -> ClientHooks.onPacket(payload.data()));
        Platform.toServer = data -> {
            if (ClientPlayNetworking.canSend(Packets.ToServer.TYPE)) {
                ClientPlayNetworking.send(new Packets.ToServer(data));
            }
        };
        //#else
        ClientPlayNetworking.registerGlobalReceiver(Packets.TO_CLIENT_ID, (client, handler, buf, sender) -> {
            byte[] data = buf.readByteArray();
            client.execute(() -> ClientHooks.onPacket(data));
        });
        Platform.toServer = data -> {
            if (!ClientPlayNetworking.canSend(Packets.TO_SERVER_ID)) return;
            FriendlyByteBuf buf = PacketByteBufs.create();
            buf.writeByteArray(data);
            ClientPlayNetworking.send(Packets.TO_SERVER_ID, buf);
        };
        //#endif

        // the source listened to both phases of the tick
        ClientTickEvents.START_CLIENT_TICK.register(mc -> ClientHooks.onTick());
        ClientTickEvents.END_CLIENT_TICK.register(mc -> ClientHooks.onTick());
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> !ClientHooks.onChat(message.getString()));
        // the source drew the bars from the sleep fade, under the chat; up to 1.21.1 GuiMixin does that
        //#if >=26.1.2
        HudElementRegistry.attachElementBefore(VanillaHudElements.SLEEP,
                Identifier.fromNamespaceAndPath(Platform.MODID, "bars"),
        //#endif
        //#if 26.1.2 26.2 26.3
                (graphics, delta) -> HudBars.render(graphics));
        //#elif >=26.4
                graphics -> HudBars.render(graphics));
        //#endif
    }

    private static void register(KeyBinding key) {
        int code = key.defaultKey > 0 ? key.defaultKey : InputConstants.UNKNOWN.getValue();
        //#if >=26.1.2
        KeyMapping.Category category = key.category.equals("key.categories.gameplay") ? KeyMapping.Category.GAMEPLAY
                : CATEGORY;
        //#else
        String category = key.category;
        //#endif
        //#if <=26.2
        KeyMapping mapping = new KeyMapping(key.name, InputConstants.Type.KEYSYM, code, category);
        //#else
        KeyMapping mapping = new KeyMapping(key.name, InputConstants.Type.KEYBOARD, code, category);
        //#endif
        //#if <=1.21.1
        key.mapping = KeyBindingHelper.registerKeyBinding(mapping);
        //#else
        key.mapping = KeyMappingHelper.registerKeyMapping(mapping);
        //#endif
    }
}
