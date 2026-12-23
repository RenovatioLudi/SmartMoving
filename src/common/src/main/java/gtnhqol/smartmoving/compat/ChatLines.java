package gtnhqol.smartmoving.compat;

import java.util.HashMap;
import java.util.Map;

import gtnhqol.smartmoving.mixin.ChatComponentAccessor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;

/** 1.7.10's chat lines with a deletion id: a new line of the same kind replaces the previous one. */
final class ChatLines {

    private static final Map<Integer, Component> LAST = new HashMap<>();

    private ChatLines() {
    }

    static void write(int id, String key, Object... parameters) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        //#if <=26.1.2
        ChatComponent chat = mc.gui.getChat();
        //#else
        ChatComponent chat = mc.gui.hud.getChat();
        //#endif
        Object[] args = new Object[parameters == null ? 0 : parameters.length];
        for (int i = 0; i < args.length; i++) args[i] = String.valueOf(parameters[i]);
        Component message = Component.translatable(key, args);
        Component previous = id == 0 ? null : LAST.get(id);
        if (previous != null) {
            ChatComponentAccessor accessor = (ChatComponentAccessor) chat;
            if (accessor.smartmoving$getAllMessages().removeIf(line -> line.content() == previous)) {
                accessor.smartmoving$refresh();
            }
        }
        if (id != 0) LAST.put(id, message);
        //#if >=26.1.2
        chat.addClientSystemMessage(message);
        //#else
        chat.addMessage(message);
        //#endif
    }
}
