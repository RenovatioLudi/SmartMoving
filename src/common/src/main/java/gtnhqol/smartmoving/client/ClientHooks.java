package gtnhqol.smartmoving.client;

import java.util.List;

import gtnhqol.smartmoving.Platform;
import gtnhqol.smartmoving.compat.KeyBinding;
import gtnhqol.smartmoving.compat.Minecraft;
import net.smart.moving.LocalUserNameProvider;
import net.smart.moving.SmartMovingComm;
import net.smart.moving.SmartMovingContext;
import net.smart.moving.SmartMovingFactory;
import net.smart.moving.SmartMovingInfo;
import net.smart.moving.SmartMovingPacketStream;
import net.smart.moving.SmartMovingServerComm;

/** The client half's entry points, called by the loader. */
public final class ClientHooks {

    private ClientHooks() {
    }

    /** Loads the options and returns the keys to register; the loader sets each one's mapping. */
    public static List<KeyBinding> init() {
        System.out.println(SmartMovingInfo.ModComMessage);
        SmartMovingFactory.initialize();
        SmartMovingServerComm.localUserNameProvider = new LocalUserNameProvider();
        Platform.integratedServerConfig = () -> SmartMovingContext.Options;
        Platform.isLocalServer = () -> net.minecraft.client.Minecraft.getInstance().isLocalServer();
        return List.of(SmartMovingContext.Options.keyBindGrab, SmartMovingContext.Options.keyBindConfigToggle,
                SmartMovingContext.Options.keyBindSpeedIncrease, SmartMovingContext.Options.keyBindSpeedDecrease);
    }

    /** At the start of every client tick (the source's onTickInGame). */
    public static void onTick() {
        if (net.minecraft.client.Minecraft.getInstance().level == null) {
            SmartMovingContext.Options.resetForNewGame();
            SmartMovingContext.Config = SmartMovingContext.Options;
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        SmartMovingFactory.handleMultiPlayerTick(minecraft);
        SmartMovingContext.Options.initializeForGameIfNeccessary();
    }

    /** One packet from the server, on the client thread. */
    public static void onPacket(byte[] data) {
        SmartMovingPacketStream.receivePacket(data, SmartMovingComm.instance, null);
    }

    /** A server's chat line; true if it was a Smart Moving code and is not to be shown. */
    public static boolean onChat(String text) {
        return SmartMovingComm.processBlockCode(text);
    }
}
