package gtnhqol.smartmoving.mixin;

import java.util.List;

//#if >=26.1.2
import net.minecraft.client.multiplayer.chat.GuiMessage;
//#else
import net.minecraft.client.GuiMessage;
//#endif
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ChatComponent.class)
public interface ChatComponentAccessor {

    @Accessor("allMessages")
    List<GuiMessage> smartmoving$getAllMessages();

    //#if <=1.20.1
    @Invoker("refreshTrimmedMessage")
    //#else
    @Invoker("refreshTrimmedMessages")
    //#endif
    void smartmoving$refresh();
}
