package gtnhqol.smartmoving.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.smartmoving.Packets;
import gtnhqol.smartmoving.Platform;
import gtnhqol.smartmoving.client.ClientHooks;
import gtnhqol.smartmoving.client.HudBars;
import gtnhqol.smartmoving.compat.KeyBinding;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
//#if >=26.1.2
import net.minecraft.resources.Identifier;
//#else
import net.minecraft.resources.ResourceLocation;
//#endif
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
//#if <=26.3
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
//#else
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
//#endif
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
//#if >=26.1.2
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
//#else
import net.neoforged.neoforge.network.PacketDistributor;
//#endif
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;

/** The NeoForge client entry point. */
@Mod(value = Platform.MODID, dist = Dist.CLIENT)
public final class NeoForgeClient {

    //#if >=26.1.2
    private static final KeyMapping.Category CATEGORY =
            new KeyMapping.Category(Identifier.fromNamespaceAndPath(Platform.MODID, "main"));
    //#endif

    public NeoForgeClient(IEventBus modBus) {
        List<KeyBinding> keys = ClientHooks.init();
        for (KeyBinding key : keys) key.mapping = mapping(key);
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            //#if >=26.1.2
            e.registerCategory(CATEGORY);
            //#endif
            for (KeyBinding key : keys) e.register(key.mapping);
        });
        // the source drew the bars from the sleep fade: under the chat, not over it.
        // NeoForge 26.4.0.6 renamed its GUI layers to HUD layers
        //#if <=26.3
        modBus.addListener((RegisterGuiLayersEvent e) -> e.registerBelow(VanillaGuiLayers.SLEEP_OVERLAY,
        //#else
        modBus.addListener((RegisterHudLayersEvent e) -> e.registerBelow(VanillaHudLayers.SLEEP_OVERLAY,
        //#endif
                //#if >=26.1.2
                Identifier.fromNamespaceAndPath(Platform.MODID, "bars"),
                //#else
                ResourceLocation.fromNamespaceAndPath(Platform.MODID, "bars"),
                //#endif
                //#if <=26.3
                (graphics, delta) -> HudBars.render(graphics)));
                //#else
                graphics -> HudBars.render(graphics)));
                //#endif

        Platform.toServer = data -> {
            var connection = Minecraft.getInstance().getConnection();
            //#if >=26.1.2
            if (connection != null && connection.hasChannel(Packets.ToServer.TYPE)) {
                ClientPacketDistributor.sendToServer(new Packets.ToServer(data));
            }
            //#else
            if (connection != null && connection.hasChannel(Packets.ToServer.TYPE.id())) {
                PacketDistributor.sendToServer(new Packets.ToServer(data));
            }
            //#endif
        };

        // the source listened to both phases of the tick
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Pre e) -> ClientHooks.onTick());
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> ClientHooks.onTick());
        NeoForge.EVENT_BUS.addListener((ClientChatReceivedEvent e) -> {
            if (ClientHooks.onChat(e.getMessage().getString())) e.setCanceled(true);
        });
    }

    private static KeyMapping mapping(KeyBinding key) {
        int code = key.defaultKey > 0 ? key.defaultKey : InputConstants.UNKNOWN.getValue();
        //#if >=26.1.2
        KeyMapping.Category category = key.category.equals("key.categories.gameplay") ? KeyMapping.Category.GAMEPLAY
                : CATEGORY;
        //#else
        String category = key.category;
        //#endif
        //#if <=26.2
        return new KeyMapping(key.name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, code, category);
        //#else
        return new KeyMapping(key.name, KeyConflictContext.IN_GAME, InputConstants.Type.KEYBOARD, code, category);
        //#endif
    }
}
