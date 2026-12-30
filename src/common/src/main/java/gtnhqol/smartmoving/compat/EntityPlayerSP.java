package gtnhqol.smartmoving.compat;

import gtnhqol.smartmoving.SmartMovingBody;
import gtnhqol.smartmoving.client.SmartMovingPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.smart.moving.IEntityPlayerSP;
import net.smart.moving.SmartMoving;
import net.smart.moving.SmartMovingSelf;

/**
 * The local player: the 1.7.10 fields, and the calls the source made through PlayerAPI into the game's own methods
 * ({@link IEntityPlayerSP}).
 */
public final class EntityPlayerSP extends EntityPlayer implements IEntityPlayerSP {

    public final LocalPlayer player;
    public final MovementInput movementInput = new MovementInput();
    public SmartMovingSelf moving;

    private EntityPlayerSP(LocalPlayer player) {
        super(player);
        this.player = player;
    }

    /** The facade of a local player, made with its Smart Moving state on first use. */
    public static EntityPlayerSP of(LocalPlayer player) {
        SmartMovingPlayer holder = (SmartMovingPlayer) player;
        EntityPlayerSP sp = holder.smartmoving$facade();
        if (sp == null) {
            sp = new EntityPlayerSP(player);
            holder.smartmoving$setFacade(sp);
            sp.moving = new SmartMovingSelf(sp, sp);
        }
        return sp;
    }

    public SmartMovingSelf self() {
        return moving;
    }

    public void readInput() {
        //#if >=26.1.2
        net.minecraft.world.entity.player.Input keys = player.input.keyPresses;
        movementInput.moveForward = (keys.forward() ? 1 : 0) - (keys.backward() ? 1 : 0);
        movementInput.moveStrafe = (keys.left() ? 1 : 0) - (keys.right() ? 1 : 0);
        movementInput.jump = keys.jump();
        movementInput.sneak = keys.shift();
        //#else
        movementInput.moveForward = Math.signum(player.input.forwardImpulse);
        movementInput.moveStrafe = Math.signum(player.input.leftImpulse);
        movementInput.jump = player.input.jumping;
        movementInput.sneak = player.input.shiftKeyDown;
        //#endif
    }

    @Override
    public void load() {
        if (moving != null) {
            heightOffset = moving.heightOffset;
            height = 1.8F + moving.heightOffset;
        }
        super.load();
    }

    @Override
    public void store() {
        if (moving != null) heightOffset = moving.heightOffset;
        SmartMovingBody body = (SmartMovingBody) player;
        boolean small = height < 1.0F;
        boolean resize = small != body.smartmoving$isSmall();
        // a box that moves down or up with the change of size is not the player moving: keep the view from gliding
        double dy = resize ? boundingBox.minY - player.getY() : 0;
        super.store();
        if (resize) {
            body.smartmoving$setSmall(small);
            player.yo += dy;
            player.yOld += dy;
            SmartMovingPlayer.resetCamera(player);
        }
    }

    /** Keeps flying after touching the ground ("move.fly.ground.collide"). */
    public void resumeFlying() {
        //#if <=1.21.1
        player.bob = 0;
        player.oBob = 0;
        //#endif
        capabilities.isFlying = true;
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
    }

    /** The source's moveEntity: Smart Moving's part around the game's move. */
    public void moveEntity(double d, double d1, double d2) {
        if (moving.isActive()) {
            moving.moveEntity(d, d1, d2);
        } else {
            localMoveEntity(d, d1, d2);
        }
    }

    @Override
    public void localMoveEntity(double d, double d1, double d2) {
        store();
        //#if >=1.21.1
        // From 1.21 a step-up may keep the height instead of rising. A climber's first pull off the ground would be
        // lost that way, under a trapdoor the head is about to meet.
        if (d1 > 0 && self().isClimbing) player.setOnGround(false);
        //#endif
        player.move(MoverType.SELF, new Vec3(d, d1, d2));
        load();
        // 1.7.10's move set posY to the eye height above the box; Smart Moving then adds its offset
        posY -= heightOffset;
    }

    @Override
    public SmartMoving getMoving() {
        return moving;
    }

    @Override
    public boolean getSleepingField() {
        return player.isSleeping();
    }

    @Override
    public boolean getIsJumpingField() {
        return Accessors.isJumping(player);
    }

    @Override
    public void setIsJumpingField(boolean jumping) {
        Accessors.setJumping(player, jumping);
    }

    @Override
    public boolean getIsInWebField() {
        return Accessors.isStuckInBlock(player);
    }

    @Override
    public void setIsInWebField(boolean inWeb) {
        if (!inWeb) Accessors.clearStuckInBlock(player);
    }

    @Override
    public Minecraft getMcField() {
        return Minecraft.getMinecraft();
    }

    @Override
    public void setMoveForwardField(float forward) {
        player.zza = forward;
    }

    @Override
    public void setMoveStrafingField(float strafe) {
        player.xxa = strafe;
    }

    @Override
    public void localUpdateEntityActionState() {
        // the game's serverAiStep has already run when Smart Moving's part starts
    }

    @Override
    public boolean localIsSneaking() {
        return player.isShiftKeyDown();
    }

    @Override
    public boolean isSneaking() {
        return moving != null && moving.isActive() ? moving.isSneaking() : player.isShiftKeyDown();
    }
}
