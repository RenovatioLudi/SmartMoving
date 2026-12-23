package gtnhqol.smartmoving.client;

import gtnhqol.smartmoving.Platform;
import gtnhqol.smartmoving.compat.EntityPlayerSP;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.FluidTags;
import net.smart.moving.SmartMovingContext;
import net.smart.moving.SmartMovingSelf;
//#if >=26.1.2
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
//#else
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
//#endif

/** The exhaustion and jump charge bars above the hotbar (the source's SmartMovingRender.renderGuiIngame). */
public final class HudBars extends SmartMovingContext {

    //#if >=26.1.2
    private static final Identifier ICONS = Identifier.fromNamespaceAndPath(Platform.MODID, "gui/icons.png");
    private static GuiGraphicsExtractor graphics;
    //#elif >=1.21.1
    private static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath(Platform.MODID, "gui/icons.png");
    private static GuiGraphics graphics;
    //#else
    private static final ResourceLocation ICONS = new ResourceLocation(Platform.MODID, "gui/icons.png");
    private static GuiGraphics graphics;
    //#endif

    private static int iOffset, jOffset;

    //#if >=26.1.2
    public static void render(GuiGraphicsExtractor gui) {
    //#else
    public static void render(GuiGraphics gui) {
    //#endif
        if (!Client.getNativeUserInterfaceDrawing()) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return;
        //#if <=26.1.2
        if (mc.options.hideGui) return;
        //#else
        if (mc.gui.hud.isHidden()) return;
        //#endif
        if (!Config.enabled || !(Options._displayExhaustionBar.value || Options._displayJumpChargeBar.value)) return;
        SmartMovingSelf moving = EntityPlayerSP.of(player).self();
        graphics = gui;
        int width = gui.guiWidth();
        int height = gui.guiHeight();

        float maxExhaustion = Client.getMaximumExhaustion();
        float exhaustion = Math.min(moving.exhaustion, maxExhaustion);
        boolean drawExhaustion = exhaustion > 0 && exhaustion <= maxExhaustion;

        float maxStillJumpCharge = Config._jumpChargeMaximum.value;
        float stillJumpCharge = Math.min(moving.jumpCharge, maxStillJumpCharge);

        float maxRunJumpCharge = Config._headJumpChargeMaximum.value;
        float runJumpCharge = Math.min(moving.headJumpCharge, maxRunJumpCharge);

        boolean drawJumpCharge = stillJumpCharge > 0 || runJumpCharge > 0;
        float maxJumpCharge = stillJumpCharge > runJumpCharge ? maxStillJumpCharge : maxRunJumpCharge;
        float jumpCharge = Math.max(stillJumpCharge, runJumpCharge);

        if (drawExhaustion) {
            float maxExhaustionForAction = Math.min(moving.maxExhaustionForAction, maxExhaustion);
            float maxExhaustionToStartAction = Math.min(moving.maxExhaustionToStartAction, maxExhaustion);

            float fitness = maxExhaustion - exhaustion;
            float minFitnessForAction = Float.isNaN(maxExhaustionForAction) ? 0 : maxExhaustion - maxExhaustionForAction;
            float minFitnessToStartAction = Float.isNaN(maxExhaustionToStartAction) ? 0 : maxExhaustion - maxExhaustionToStartAction;

            float maxFitnessDrawn = Math.max(Math.max(minFitnessToStartAction, fitness), minFitnessForAction);

            int halfs = (int) Math.floor(maxFitnessDrawn / maxExhaustion * 21F);
            int fulls = halfs / 2;
            int half = halfs % 2;

            int fitnessHalfs = (int) Math.floor(fitness / maxExhaustion * 21F);
            int fitnessFulls = fitnessHalfs / 2;
            int fitnessHalf = fitnessHalfs % 2;

            int minFitnessForActionHalfs = (int) Math.floor(minFitnessForAction / maxExhaustion * 21F);
            int minFitnessForActionFulls = minFitnessForActionHalfs / 2;
            int minFitnessForActionHalf = minFitnessForActionHalfs % 2;

            int minFitnessToStartActionHalfs = (int) Math.floor(minFitnessToStartAction / maxExhaustion * 21F);
            int minFitnessToStartActionFulls = minFitnessToStartActionHalfs / 2;

            jOffset = height - 39 - 10 - (player.isEyeInFluid(FluidTags.WATER) ? 10 : 0);
            for (int i = 0; i < Math.min(fulls + half, 10); i++) {
                iOffset = (width / 2 + 90) - (i + 1) * 8;
                if (i < fitnessFulls) {
                    if (i < minFitnessForActionFulls)
                        drawIcon(2, 2);
                    else if (i == minFitnessForActionFulls && minFitnessForActionHalf > 0)
                        drawIcon(3, 2);
                    else
                        drawIcon(0, 0);
                } else if (i == fitnessFulls && fitnessHalf > 0) {
                    if (i < minFitnessForActionFulls)
                        drawIcon(1, 2);
                    else if (i == minFitnessForActionFulls && minFitnessForActionHalf > 0)
                        if (i < minFitnessToStartActionFulls)
                            drawIcon(3, 1);
                        else
                            drawIcon(4, 2);
                    else if (i < minFitnessToStartActionFulls)
                        drawIcon(1, 1);
                    else
                        drawIcon(1, 0);
                } else {
                    if (i < minFitnessForActionFulls)
                        drawIcon(0, 2);
                    else if (i == minFitnessForActionFulls && minFitnessForActionHalf > 0)
                        if (i < minFitnessToStartActionFulls)
                            drawIcon(2, 1);
                        else
                            drawIcon(5, 2);
                    else if (i < minFitnessToStartActionFulls)
                        drawIcon(0, 1);
                    else
                        drawIcon(4, 1);
                }
            }
        }

        if (drawJumpCharge) {
            boolean max = jumpCharge == maxJumpCharge;
            int fulls = max ? 10 : (int) Math.ceil(((jumpCharge - 2) * 10D) / maxJumpCharge);
            int half = max ? 0 : (int) Math.ceil((jumpCharge * 10D) / maxJumpCharge) - fulls;

            jOffset = height - 39 - 10 - (player.getArmorValue() > 0 ? 10 : 0);
            for (int i = 0; i < fulls + half; i++) {
                iOffset = (width / 2 - 91) + i * 8;
                drawIcon(i < fulls ? 2 : 3, 0);
            }
        }
        graphics = null;
    }

    private static void drawIcon(int x, int y) {
        //#if >=26.4
        graphics.blit(net.minecraft.client.gui.GuiPipeline.TEXTURED, ICONS, iOffset, jOffset, x * 9, y * 9, 9, 9, 256, 256);
        //#elif >=26.1.2
        graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, ICONS, iOffset, jOffset, x * 9, y * 9, 9, 9, 256, 256);
        //#else
        graphics.blit(ICONS, iOffset, jOffset, x * 9, y * 9, 9, 9);
        //#endif
    }
}
