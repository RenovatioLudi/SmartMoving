package gtnhqol.smartmoving.compat;

import java.util.LinkedHashMap;
import java.util.Map;

import com.mojang.blaze3d.platform.InputConstants;

/**
 * Key names as the options file writes them (LWJGL 2's: "F9", "LCONTROL", "O"), with the game's key codes (GLFW's up
 * to 26.2, SDL's from 26.3).
 */
public final class Keyboard {

    /** LWJGL 2 name to the game's key name. */
    private static final Map<String, String> NAMES = new LinkedHashMap<>();

    static {
        for (char c = 'A'; c <= 'Z'; c++) NAMES.put(String.valueOf(c), String.valueOf(Character.toLowerCase(c)));
        for (char c = '0'; c <= '9'; c++) NAMES.put(String.valueOf(c), String.valueOf(c));
        for (int i = 1; i <= 24; i++) NAMES.put("F" + i, "f" + i);
        for (int i = 0; i <= 9; i++) NAMES.put("NUMPAD" + i, "keypad." + i);
        String[] names = {"SPACE", "space", "APOSTROPHE", "apostrophe", "COMMA", "comma", "MINUS", "minus", "PERIOD",
                "period", "SLASH", "slash", "SEMICOLON", "semicolon", "EQUALS", "equal", "LBRACKET", "left.bracket",
                "BACKSLASH", "backslash", "RBRACKET", "right.bracket", "GRAVE", "grave.accent", "ESCAPE", "escape",
                "RETURN", "enter", "TAB", "tab", "BACK", "backspace", "INSERT", "insert", "DELETE", "delete", "RIGHT",
                "right", "LEFT", "left", "DOWN", "down", "UP", "up", "PRIOR", "page.up", "NEXT", "page.down", "HOME",
                "home", "END", "end", "CAPITAL", "caps.lock", "SCROLL", "scroll.lock", "NUMLOCK", "num.lock", "PAUSE",
                "pause", "DECIMAL", "keypad.decimal", "DIVIDE", "keypad.divide", "MULTIPLY", "keypad.multiply",
                "SUBTRACT", "keypad.subtract", "ADD", "keypad.add", "NUMPADENTER", "keypad.enter", "NUMPADEQUALS",
                "keypad.equal", "LSHIFT", "left.shift", "LCONTROL", "left.control", "LMENU", "left.alt", "LMETA",
                "left.win", "RSHIFT", "right.shift", "RCONTROL", "right.control", "RMENU", "right.alt", "RMETA",
                "right.win"};
        for (int i = 0; i < names.length; i += 2) NAMES.put(names[i], names[i + 1]);
    }

    private Keyboard() {
    }

    private static int code(String gameName) {
        try {
            return InputConstants.getKey("key.keyboard." + gameName).getValue();
        } catch (IllegalArgumentException unknown) {
            return 0;
        }
    }

    /** The key code of a name, or 0 (no key). */
    public static int getKeyIndex(String name) {
        String gameName = NAMES.get(name);
        return gameName == null ? 0 : code(gameName);
    }

    public static String getKeyName(int code) {
        for (Map.Entry<String, String> entry : NAMES.entrySet()) {
            if (code != 0 && code(entry.getValue()) == code) return entry.getKey();
        }
        return "NONE";
    }
}
