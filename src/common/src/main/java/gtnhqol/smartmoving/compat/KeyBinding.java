package gtnhqol.smartmoving.compat;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.smartmoving.mixin.KeyMappingAccessor;
import net.minecraft.client.KeyMapping;

/**
 * A key as the ported sources use it: read from the physical key state, so Grab (Left Ctrl) works although vanilla's
 * sprint key is on it too.
 */
public final class KeyBinding {

    public final String name;
    public final int defaultKey;
    public final String category;
    /** The mapping the loader registered, or a vanilla one. */
    public KeyMapping mapping;

    /** A Smart Moving key: the loader creates and registers its mapping. */
    public KeyBinding(String name, int defaultKey, String category) {
        this.name = name;
        this.defaultKey = defaultKey;
        this.category = category;
    }

    public KeyBinding(KeyMapping mapping) {
        this(mapping.getName(), -1, null);
        this.mapping = mapping;
    }

    public boolean isKeyDown() {
        if (mapping == null || mapping.isUnbound()) return false;
        InputConstants.Key key = ((KeyMappingAccessor) mapping).smartmoving$getKey();
        //#if <=1.21.1
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (key.getType() == InputConstants.Type.MOUSE) {
            return org.lwjgl.glfw.GLFW.glfwGetMouseButton(Minecraft.windowHandle(mc), key.getValue()) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
        }
        return InputConstants.isKeyDown(mc.getWindow().getWindow(), key.getValue());
        //#elif <=26.2
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (key.getType() == InputConstants.Type.MOUSE) {
            return org.lwjgl.glfw.GLFW.glfwGetMouseButton(Minecraft.windowHandle(mc), key.getValue()) == org.lwjgl.glfw.GLFW.GLFW_PRESS;
        }
        return InputConstants.isKeyDown(mc.getWindow(), key.getValue());
        //#else
        // a mouse button: the game's own mapping state (26.x keeps every mapping of a key)
        if (key.getType() == InputConstants.Type.MOUSE) return mapping.isDown();
        return InputConstants.isKeyDown(key.getValue());
        //#endif
    }
}
