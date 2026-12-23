package gtnhqol.smartmoving.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import gtnhqol.smartmoving.compat.Block;
import gtnhqol.smartmoving.compat.EntityPlayer;
import gtnhqol.smartmoving.compat.EntityPlayerSP;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.CrossbowItem;
import net.smart.moving.SmartMoving;
import net.smart.moving.SmartMovingContext;
import net.smart.moving.SmartMovingFactory;
import net.smart.moving.render.SmartMovingModel;
import net.smart.render.ModelRotationRenderer;
import net.smart.render.RendererData;
import net.smart.render.SmartRenderModel;
import net.smart.render.statistics.SmartStatistics;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Works out a player's pose: what the source's SmartRenderRender and SmartMovingRender did around each frame. */
public final class Poses extends SmartMovingContext {

    private static final float DEGREES = 180F / (float) Math.PI;

    /** Set while a screen draws a player as a picture: the source left those as the game draws them. */
    public static boolean inScreen;

    /** Up to 1.21.1: the pose of the player being drawn, for the model, armor and cape of that one drawing. */
    public static SmartPose current;
    public static Object currentPlayer;

    private static final Map<AbstractClientPlayer, Memory> memories = new WeakHashMap<>();

    private static final SmartMovingModel skin = model(SmartMovingModel.Scale, SmartMovingModel.Scale);
    private static final SmartMovingModel armor = model(SmartMovingModel.NoScaleStart, SmartMovingModel.NoScaleEnd);
    private static final SmartMovingModel leggings = model(SmartMovingModel.NoScaleStart, SmartMovingModel.Scale);
    /** In the order of {@link SmartPose#SKIN}, {@link SmartPose#ARMOR} and {@link SmartPose#LEGGINGS}. */
    private static final SmartMovingModel[] models = {skin, armor, leggings};

    private static final class Memory {
        final RendererData outer = new RendererData();
        float horizontalAngle = Float.NaN;
    }

    private static SmartMovingModel model(int armScales, int legScales) {
        SmartMovingModel model = new SmartMovingModel();
        model.scaleArmType = armScales;
        model.scaleLegType = legScales;
        return model;
    }

    private Poses() {
    }

    /**
     * The pose for this frame, or null to draw the player as the game does. The angles are the game's own for the
     * frame, in degrees; {@code swing} is the arm swing's progress.
     */
    public static SmartPose compute(AbstractClientPlayer player, float partialTicks, float bodyRot, float netHeadYaw,
            float pitch, float limbSwing, float limbSwingAmount, float ageInTicks, float swing) {
        if (inScreen || player.isSpectator() || player.isPassenger() || player.isSleeping() || player.isAutoSpinAttack()
                || player.isFallFlying() || player.deathTime > 0 || player.getSwimAmount(partialTicks) > 0F) {
            return null;
        }

        SmartMoving moving;
        if (player instanceof LocalPlayer local) {
            EntityPlayerSP sp = EntityPlayerSP.of(local);
            moving = sp.self();
        } else {
            moving = SmartMovingFactory.getOtherSmartMoving(player.getId());
        }
        if (moving == null) return null;

        Memory memory = memories.computeIfAbsent(player, p -> new Memory());
        EntityPlayer sp = moving.sp;
        boolean local = player instanceof LocalPlayer;

        float forwardRotation = Mth.lerp(partialTicks, player.yRotO, player.getYRot());
        float headYaw = bodyRot + netHeadYaw;
        float actualRotation = bodyRot;
        if (moving.isClimbing || moving.isClimbCrawling || moving.isCrawlClimbing || moving.isFlying || moving.isSwimming
                || moving.isDiving || moving.isCeilingClimbing || moving.isHeadJumping || moving.isSliding
                || moving.isAngleJumping()) {
            actualRotation = forwardRotation;
        }
        float viewYaw = headYaw - actualRotation;
        // the arm that swings or aims: the source turned it by the look direction, its own player by the body's
        float workingYaw = local ? viewYaw + memory.outer.rotateAngleY * DEGREES : actualRotation + viewYaw;

        double xDiff = player.getX() - player.xo;
        double yDiff = player.getY() - player.yo;
        double zDiff = player.getZ() - player.zo;
        double horizontalDistance = Math.sqrt(xDiff * xDiff + zDiff * zDiff);
        float cameraAngle = player.getYRot() / DEGREES;
        float verticalAngle = (float) Math.atan(yDiff / horizontalDistance);
        if (Float.isNaN(verticalAngle)) verticalAngle = SmartMovingModel.Quarter;
        float horizontalAngle = (float) -Math.atan(xDiff / zDiff);
        if (Float.isNaN(horizontalAngle)) {
            horizontalAngle = Float.isNaN(memory.horizontalAngle) ? cameraAngle : memory.horizontalAngle;
        } else if (zDiff < 0) {
            horizontalAngle += SmartMovingModel.Half;
        }
        memory.horizontalAngle = horizontalAngle;

        SmartStatistics statistics = sp.statistics;
        float flattened = statistics.getCurrentHorizontalSpeedFlattened(partialTicks, -1);
        boolean isCrawlClimb = moving.isCrawlClimbing || (moving.isClimbing && moving.isCrawling);
        float overGroundHeight = isCrawlClimb || moving.isHeadJumping ? (float) moving.getOverGroundHeight(5D) : 0F;
        Block overGroundBlock = moving.isHeadJumping && overGroundHeight < 5F
                ? moving.getOverGroundBlockId(overGroundHeight) : null;

        boolean leftSwing = player.getMainArm() == HumanoidArm.LEFT ^ swingsOffHand(player);
        boolean mainRight = player.getMainArm() == HumanoidArm.RIGHT;
        int rightItem = (mainRight ? player.getMainHandItem() : player.getOffhandItem()).isEmpty() ? 0 : 1;
        int leftItem = (mainRight ? player.getOffhandItem() : player.getMainHandItem()).isEmpty() ? 0 : 1;

        // a wall or climb jump spins the body from where it was drawn last
        if (moving.renderTurnSet != null) {
            memory.outer.rotateAngleY = moving.renderTurnSet;
            moving.renderTurnSet = null;
        }
        memory.outer.rotateAngleY += moving.renderTurnAdd;
        moving.renderTurnAdd = 0F;

        SmartPose pose = new SmartPose();
        float previousX = memory.outer.rotateAngleX;
        float previousY = memory.outer.rotateAngleY;
        float previousTime = memory.outer.totalTime;
        for (int variant = 0; variant < models.length; variant++) {
            SmartMovingModel model = models[variant];
            SmartRenderModel md = model.md;

            model.isClimb = moving.isClimbing && !moving.isCrawling && !moving.isCrawlClimbing && !moving.isClimbJumping;
            model.isClimbJump = moving.isClimbJumping;
            model.handsClimbType = moving.actualHandsClimbType;
            model.feetClimbType = moving.actualFeetClimbType;
            model.isHandsVineClimbing = moving.isHandsVineClimbing;
            model.isFeetVineClimbing = moving.isFeetVineClimbing;
            model.isCeilingClimb = moving.isCeilingClimbing;
            model.isSwim = moving.isSwimming && !moving.isDipping;
            model.isDive = moving.isDiving;
            model.isLevitate = moving.isLevitating;
            model.isCrawl = moving.isCrawling && !moving.isClimbing;
            model.isCrawlClimb = isCrawlClimb;
            model.isJump = moving.isJumping();
            model.isHeadJump = moving.isHeadJumping;
            model.isFlying = moving.doFlyingAnimation();
            model.isSlide = moving.isSliding;
            model.isFalling = moving.doFallingAnimation();
            model.isGenericSneaking = moving.isSlow;
            model.isAngleJumping = moving.isAngleJumping();
            model.angleJumpType = moving.angleJumpType;
            model.isRopeSliding = moving.isRopeSliding;
            model.currentHorizontalSpeedFlattened = flattened;
            model.smallOverGroundHeight = overGroundHeight;
            model.overGroundBlock = overGroundBlock;

            md.horizontalDistance = horizontalDistance;
            md.totalVerticalDistance = statistics.getTotalVerticalDistance(partialTicks);
            md.currentVerticalSpeed = statistics.getCurrentVerticalSpeed(partialTicks);
            md.totalDistance = statistics.getTotalDistance(partialTicks);
            md.currentSpeed = statistics.getCurrentSpeed(partialTicks);
            md.currentCameraAngle = cameraAngle;
            md.currentVerticalAngle = verticalAngle;
            md.currentHorizontalAngle = horizontalAngle;
            md.actualRotation = actualRotation;
            md.forwardRotation = forwardRotation;
            md.workingAngle = workingYaw / DEGREES;
            md.onGround = swing;
            md.leftSwing = leftSwing;
            md.heldItemRight = rightItem;
            md.heldItemLeft = leftItem;
            md.aimedBow = aims(player);
            md.isRidingPig = false;

            // every model fades from the same start
            memory.outer.rotateAngleX = previousX;
            memory.outer.rotateAngleY = previousY;
            memory.outer.totalTime = previousTime;
            pose.own = model.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, viewYaw, pitch, memory.outer);

            if (pose.own) parts(pose, variant, md);
        }

        ModelRotationRenderer outer = skin.md.bipedOuter;
        // the game has turned the model by bodyRot already; the outer node turns it its own way
        Matrix4f turn = new Matrix4f().rotateY(-bodyRot / DEGREES)
                .translate(outer.rotationPointX / 16F, outer.rotationPointY / 16F, outer.rotationPointZ / 16F);
        ModelRotationRenderer.rotate(turn, outer.rotationOrder, outer.rotateAngleX, outer.rotateAngleY, outer.rotateAngleZ);
        Vector3f offset = turn.getTranslation(new Vector3f());
        pose.outerX = offset.x;
        pose.outerY = offset.y;
        pose.outerZ = offset.z;
        turn.getUnnormalizedRotation(pose.outerTurn);
        pose.capeLimit = Math.max(70.523F - outer.rotateAngleX * DEGREES, 6F);
        pose.headTurn = Mth.wrapDegrees(headYaw - outer.rotateAngleY * DEGREES) / DEGREES;
        return pose;
    }

    private static void parts(SmartPose pose, int variant, SmartRenderModel md) {
        Matrix4f inverse = md.bipedOuter.transformation().invert();
        ModelRotationRenderer[] nodes = {
            md.bipedHead, md.bipedBody, md.bipedRightArm, md.bipedLeftArm, md.bipedRightLeg, md.bipedLeftLeg
        };
        for (int part = 0; part < nodes.length; part++) {
            Matrix4f inModel = new Matrix4f(inverse).mul(nodes[part].transformation());
            pose.set(variant, part, inModel);
            if (variant == SmartPose.SKIN && part == SmartPose.BODY) pose.body.set(inModel);
        }
    }

    /** The arm swing's progress. */
    public static float swing(AbstractClientPlayer player, float partialTicks) {
        //#if >=26.3
        return player.getSwingAnimation(partialTicks);
        //#else
        return player.getAttackAnim(partialTicks);
        //#endif
    }

    private static boolean swingsOffHand(AbstractClientPlayer player) {
        //#if >=26.3
        return player.getCurrentSwing() != null && player.getCurrentSwing().hand() == InteractionHand.OFF_HAND;
        //#else
        return player.swingingArm == InteractionHand.OFF_HAND;
        //#endif
    }

    /** Drawing a bow or holding a loaded crossbow. */
    private static boolean aims(AbstractClientPlayer player) {
        if (player.isUsingItem() && player.getUseItem().getUseAnimation().name().equals("BOW")) return true;
        for (InteractionHand hand : InteractionHand.values()) {
            if (player.getItemInHand(hand).getItem() instanceof CrossbowItem
                    && CrossbowItem.isCharged(player.getItemInHand(hand))) {
                return true;
            }
        }
        return false;
    }

    /** Applies the outer node to the pose stack. */
    public static void turn(PoseStack poseStack, SmartPose pose) {
        poseStack.translate(pose.outerX, pose.outerY, pose.outerZ);
        //#if <=26.2
        poseStack.mulPose(pose.outerTurn);
        //#else
        poseStack.rotate(pose.outerTurn);
        //#endif
    }

    /** Puts a pose on one of the game's player-shaped models. */
    public static void apply(HumanoidModel<?> model, SmartPose pose, int variant) {
        if (!pose.own) {
            model.head.yRot = pose.headTurn;
        } else {
            ModelPart[] targets = {model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg};
            for (int part = 0; part < targets.length; part++) SmartPose.apply(targets[part], pose.parts[variant][part]);
        }
        //#if <=1.21.1
        // the hat is a part of its own here; later it hangs from the head
        model.hat.copyFrom(model.head);
        //#endif
    }

    /** Whether this player is drawn lower by one block: the source did so while their box was the small one. */
    public static boolean isSmall(AbstractClientPlayer player) {
        return player.getPose() == Pose.STANDING && ((gtnhqol.smartmoving.SmartMovingBody) player).smartmoving$isSmall();
    }

    /**
     * Whether a name tag is to be drawn as a sneaking player's (faint and hidden by blocks): the source's two options
     * for crawling and sneaking players. Null leaves the game's choice.
     */
    public static Boolean sneakingName(AbstractClientPlayer player) {
        if (player == net.minecraft.client.Minecraft.getInstance().getCameraEntity()) return null;
        SmartMoving moving = player instanceof LocalPlayer ? null : SmartMovingFactory.getOtherSmartMoving(player.getId());
        if (moving == null) return null;
        if (moving.isCrawling && !moving.isClimbing) return !Config._crawlNameTag.value;
        if (player.isShiftKeyDown()) return !Config._sneakNameTag.value;
        return null;
    }
}
