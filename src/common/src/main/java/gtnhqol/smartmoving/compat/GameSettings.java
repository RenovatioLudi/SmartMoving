package gtnhqol.smartmoving.compat;

/** The vanilla keys the sources read. */
public final class GameSettings {

    public final KeyBinding keyBindForward;
    public final KeyBinding keyBindBack;
    public final KeyBinding keyBindLeft;
    public final KeyBinding keyBindRight;
    public final KeyBinding keyBindSprint;

    GameSettings(net.minecraft.client.Options options) {
        keyBindForward = new KeyBinding(options.keyUp);
        keyBindBack = new KeyBinding(options.keyDown);
        keyBindLeft = new KeyBinding(options.keyLeft);
        keyBindRight = new KeyBinding(options.keyRight);
        keyBindSprint = new KeyBinding(options.keySprint);
    }
}
