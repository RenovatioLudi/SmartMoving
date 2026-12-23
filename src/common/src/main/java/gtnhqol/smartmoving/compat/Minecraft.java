package gtnhqol.smartmoving.compat;

import java.io.File;

import gtnhqol.smartmoving.Platform;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;

/** 1.7.10's Minecraft class, as much of it as the sources use. */
public final class Minecraft {

    private static Minecraft instance;

    public World theWorld;
    public EntityPlayerSP thePlayer;
    public boolean inGameHasFocus;
    public GameSettings gameSettings;
    public final File mcDataDir = Platform.gameDir().toFile();

    private Minecraft() {
    }

    public static Minecraft getMinecraft() {
        if (instance == null) instance = new Minecraft();
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc != null) instance.refresh(mc);
        return instance;
    }

    private void refresh(net.minecraft.client.Minecraft mc) {
        theWorld = mc.level == null ? null : World.of(mc.level);
        thePlayer = mc.player == null ? null : EntityPlayerSP.of(mc.player);
        // 1.7.10 read the keys while no screen was open (and behind the inventory, which let input through)
        inGameHasFocus = mc.isWindowActive() && (mc.screen == null
                || mc.screen instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen
                || mc.screen instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen);
        if (gameSettings == null && mc.options != null) gameSettings = new GameSettings(mc.options);
    }

    /** Whether the game is its own server (single player or opened to LAN). */
    public boolean isLocalServer() {
        return net.minecraft.client.Minecraft.getInstance().isLocalServer();
    }

    /** Whether a screen blocks movement input (the inventory screens let it through, as in 1.7.10). */
    public boolean isInputBlocked() {
        return net.minecraft.client.Minecraft.getInstance().screen != null && !isInventoryOpen()
                && !(net.minecraft.client.Minecraft.getInstance().screen
                        instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen);
    }

    public boolean isInventoryOpen() {
        return net.minecraft.client.Minecraft.getInstance().screen
                instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen;
    }

    /** The game mode (0 survival, 1 creative, 2 adventure, 3 spectator), or -1 outside a world. */
    public int getGameType() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.gameMode == null || mc.player == null) return -1;
        return mc.gameMode.getPlayerMode().getId();
    }

    /** Writes a translated chat line, replacing the last line of the same id (0: never replaced). */
    public void writeToChat(int id, String key, Object... parameters) {
        ChatLines.write(id, key, parameters);
    }

    static long windowHandle(net.minecraft.client.Minecraft mc) {
        //#if >=26.1.2
        return mc.getWindow().handle();
        //#else
        return mc.getWindow().getWindow();
        //#endif
    }

    /** The player facade of an entity, or null if it is not a player. */
    public EntityPlayer getPlayer(int entityId) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.level == null) return null;
        Entity entity = mc.level.getEntity(entityId);
        if (entity instanceof LocalPlayer local) return EntityPlayerSP.of(local);
        if (entity instanceof RemotePlayer remote) return new EntityOtherPlayerMP(remote);
        return null;
    }
}
