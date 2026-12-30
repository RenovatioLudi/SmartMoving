package gtnhqol.smartmoving.client;

import gtnhqol.smartmoving.LocalControl;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * In 1.7.10 a key has one binding, and Grab, registered after the game's Sprint, takes Left Ctrl from it: holding it
 * is only Smart Moving's own sprint. Modern loaders hand the key to both, so the game's half is silenced.
 */
public final class SprintKey {

    private SprintKey() {}

    public static boolean takenByGrab(KeyMapping key) {
        Minecraft mc = Minecraft.getInstance();
        if (key != mc.options.keySprint) return false;
        if (!(mc.player instanceof LocalControl local) || !local.smartmoving$isActive()) return false;
        for (KeyMapping other : mc.options.keyMappings) {
            if (other.getName().equals("key.climb") && !other.isUnbound() && other.same(key)) return true;
        }
        return false;
    }
}
