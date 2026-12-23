package gtnhqol.smartmoving.client.render;

import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** How one player is to be drawn this frame. */
public final class SmartPose {

    /** The parts of the game's player model, in the order of {@link #parts}. */
    public static final int HEAD = 0, BODY = 1, RIGHT_ARM = 2, LEFT_ARM = 3, RIGHT_LEG = 4, LEFT_LEG = 5;

    /** The models a pose differs for: armor moves a squashed limb where the skin scales it. */
    public static final int SKIN = 0, ARMOR = 1, LEGGINGS = 2;

    /** Where the whole model is turned and moved, applied just before the model is drawn. */
    public final Quaternionf outerTurn = new Quaternionf();
    public float outerX, outerY, outerZ;

    /** Smart Moving's own animation: {@link #parts} replace the game's. */
    public boolean own;
    /** The head's turn against the turned body, when the game's animation stays. */
    public float headTurn;
    /** How far the cape may swing out, in degrees: less, the further the player leans over. */
    public float capeLimit;
    /** Each variant's parts: x, y, z in pixels, the Z, Y, X angles and the scales. */
    public final float[][][] parts = new float[3][6][9];
    /** The body's place in the model, for the cape that hangs from it. */
    public final Matrix4f body = new Matrix4f();

    /** Takes a part's place from its node, as it lies inside the turned model. */
    public void set(int variant, int part, Matrix4f inModel) {
        float[] p = parts[variant][part];
        float scaleX = length(inModel.m00(), inModel.m01(), inModel.m02());
        float scaleY = length(inModel.m10(), inModel.m11(), inModel.m12());
        float scaleZ = length(inModel.m20(), inModel.m21(), inModel.m22());
        p[0] = inModel.m30() * 16F;
        p[1] = inModel.m31() * 16F;
        p[2] = inModel.m32() * 16F;
        // the game turns a part by Z, then Y, then X
        float r20 = scaleX == 0F ? 0F : inModel.m02() / scaleX;
        if (Math.abs(r20) < 0.9999F) {
            p[3] = (float) Math.atan2(inModel.m12() / scaleY, inModel.m22() / scaleZ);
            p[4] = (float) Math.asin(-r20);
            p[5] = (float) Math.atan2(inModel.m01() / scaleX, inModel.m00() / scaleX);
        } else {
            // looking along the Y axis, X and Z turn about the same line: all of it goes to X
            float r01 = inModel.m10() / scaleY;
            float r11 = inModel.m11() / scaleY;
            p[3] = (float) (r20 < 0F ? Math.atan2(r01, r11) : Math.atan2(-r01, r11));
            p[4] = (float) (r20 < 0F ? Math.PI / 2 : -Math.PI / 2);
            p[5] = 0F;
        }
        p[6] = scaleX;
        p[7] = scaleY;
        p[8] = scaleZ;
    }

    private static float length(float x, float y, float z) {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    public static void apply(ModelPart target, float[] p) {
        target.x = p[0];
        target.y = p[1];
        target.z = p[2];
        target.xRot = p[3];
        target.yRot = p[4];
        target.zRot = p[5];
        target.xScale = p[6];
        target.yScale = p[7];
        target.zScale = p[8];
    }
}
