package gtnhqol.smartmoving.compat;

import net.minecraft.util.Mth;

/** The 1.7.10 MathHelper calls the ported sources make. */
public final class MathHelper {

    private MathHelper() {
    }

    public static int floor_double(double value) {
        int i = (int) value;
        return value < i ? i - 1 : i;
    }

    public static int floor_float(float value) {
        return floor_double(value);
    }

    public static float sin(float value) {
        return Mth.sin(value);
    }

    public static float cos(float value) {
        return Mth.cos(value);
    }

    public static float sqrt_float(float value) {
        return (float) Math.sqrt(value);
    }

    public static float sqrt_double(double value) {
        return (float) Math.sqrt(value);
    }

    public static float abs(float value) {
        return Math.abs(value);
    }

    public static float clamp_float(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }
}
