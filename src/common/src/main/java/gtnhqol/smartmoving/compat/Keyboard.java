package gtnhqol.smartmoving.compat;

import java.util.HashMap;
import java.util.Map;

/** Key names as the options file writes them (LWJGL 2's: "F9", "LCONTROL", "O"), with GLFW key codes. */
public final class Keyboard {

    private static final Map<String, Integer> CODES = new HashMap<>();
    private static final Map<Integer, String> NAMES = new HashMap<>();

    private static void add(String name, int code) {
        CODES.put(name, code);
        NAMES.put(code, name);
    }

    static {
        for (char c = 'A'; c <= 'Z'; c++) add(String.valueOf(c), c);
        for (char c = '0'; c <= '9'; c++) add(String.valueOf(c), c);
        for (int i = 1; i <= 25; i++) add("F" + i, 289 + i);
        for (int i = 0; i <= 9; i++) add("NUMPAD" + i, 320 + i);
        String[] names = {"SPACE", "APOSTROPHE", "COMMA", "MINUS", "PERIOD", "SLASH", "SEMICOLON", "EQUALS",
                "LBRACKET", "BACKSLASH", "RBRACKET", "GRAVE", "ESCAPE", "RETURN", "TAB", "BACK", "INSERT", "DELETE",
                "RIGHT", "LEFT", "DOWN", "UP", "PRIOR", "NEXT", "HOME", "END", "CAPITAL", "SCROLL", "NUMLOCK", "SYSRQ",
                "PAUSE", "DECIMAL", "DIVIDE", "MULTIPLY", "SUBTRACT", "ADD", "NUMPADENTER", "NUMPADEQUALS", "LSHIFT",
                "LCONTROL", "LMENU", "LMETA", "RSHIFT", "RCONTROL", "RMENU", "RMETA"};
        int[] codes = {32, 39, 44, 45, 46, 47, 59, 61, 91, 92, 93, 96, 256, 257, 258, 259, 260, 261, 262, 263, 264,
                265, 266, 267, 268, 269, 280, 281, 282, 283, 284, 330, 331, 332, 333, 334, 335, 336, 340, 341, 342,
                343, 344, 345, 346, 347};
        for (int i = 0; i < names.length; i++) add(names[i], codes[i]);
    }

    private Keyboard() {
    }

    /** The key code of a name, or 0 (no key). */
    public static int getKeyIndex(String name) {
        return CODES.getOrDefault(name, 0);
    }

    public static String getKeyName(int code) {
        return NAMES.getOrDefault(code, "NONE");
    }
}
