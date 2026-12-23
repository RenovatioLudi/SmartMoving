package gtnhqol.smartmoving.compat;

import java.util.Random;

import net.smart.render.statistics.SmartStatistics;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * A player seen through the 1.7.10 fields the ported sources read and write. {@link #load()} copies the modern entity
 * into the fields and {@link #store()} writes them back; the callers do both around every block of ported code, so the
 * sources keep working on plain fields as they did.
 *
 * Positions follow 1.7.10's client player: {@code posY} is the eye height above the box, and while Smart Moving has the
 * player small ({@link #heightOffset} -1) it stays 1.62 above the box bottom plus that offset.
 */
public class EntityPlayer {

    public final Player entity;

    public double posX, posY, posZ;
    public double prevPosX, prevPosY, prevPosZ;
    public double motionX, motionY, motionZ;
    public float rotationYaw, rotationPitch;
    public boolean onGround, isCollided, isCollidedHorizontally, isCollidedVertically;
    public float fallDistance;
    public AxisAlignedBB boundingBox;
    public World worldObj;
    public float height = 1.8F, width = 0.6F;
    public final float yOffset = 1.62F;
    public float renderYawOffset, prevRenderYawOffset, rotationYawHead, prevRotationYawHead;
    public float swingProgress;
    public boolean isAirBorne;
    public float jumpMovementFactor = 0.02F;
    private float loadedYaw;
    private boolean loadedCollidedHorizontally;
    public Object ridingEntity;
    public final Capabilities capabilities = new Capabilities();

    /** Smart Moving's height offset (0, or -1 while small), kept in step with its state. */
    public float heightOffset;

    private final Random random = new Random();
    /** Smart Render's per-tick movement statistics of this player. */
    public final SmartStatistics statistics = new SmartStatistics(this);

    public static final class Capabilities {
        public boolean isFlying, isCreativeMode, disableDamage;
    }

    public EntityPlayer(Player entity) {
        this.entity = entity;
        load();
    }

    public void load() {
        AABB box = entity.getBoundingBox();
        posX = entity.getX();
        posZ = entity.getZ();
        posY = box.minY + yOffset + heightOffset;
        prevPosX = entity.xo;
        prevPosZ = entity.zo;
        prevPosY = posY - (entity.getY() - entity.yo);
        Vec3 motion = entity.getDeltaMovement();
        motionX = motion.x;
        motionY = motion.y;
        motionZ = motion.z;
        rotationYaw = loadedYaw = entity.getYRot();
        rotationPitch = entity.getXRot();
        onGround = entity.onGround();
        isCollidedHorizontally = loadedCollidedHorizontally = entity.horizontalCollision;
        // 1.7.10's speedInAir, raised by 30% while sprinting
        jumpMovementFactor = entity.isSprinting() ? 0.026F : 0.02F;
        isCollidedVertically = entity.verticalCollision;
        isCollided = isCollidedHorizontally || isCollidedVertically;
        fallDistance = (float) entity.fallDistance;
        boundingBox = AxisAlignedBB.getBoundingBox(box.minX, box.minY, box.minZ, box.maxX, box.minY + height, box.maxZ);
        worldObj = World.of(entity.level());
        renderYawOffset = entity.yBodyRot;
        prevRenderYawOffset = entity.yBodyRotO;
        rotationYawHead = entity.yHeadRot;
        prevRotationYawHead = entity.yHeadRotO;
        //#if <=26.2
        swingProgress = entity.attackAnim;
        //#else
        swingProgress = entity.getSwingAnimation(1.0F);
        //#endif
        ridingEntity = entity.getVehicle();
        capabilities.isFlying = entity.getAbilities().flying;
        capabilities.isCreativeMode = entity.getAbilities().instabuild;
        capabilities.disableDamage = entity.getAbilities().invulnerable;
    }

    public void store() {
        if (posX != entity.getX() || posZ != entity.getZ() || boundingBox.minY != entity.getY()) {
            entity.setPos(posX, boundingBox.minY, posZ);
        }
        // only what the source changed: a wall jump turns the player, climb crawling keeps the collision
        if (rotationYaw != loadedYaw) entity.setYRot(loadedYaw = rotationYaw);
        if (isCollidedHorizontally != loadedCollidedHorizontally) {
            entity.horizontalCollision = loadedCollidedHorizontally = isCollidedHorizontally;
        }
        entity.setDeltaMovement(motionX, motionY, motionZ);
        entity.setOnGround(onGround);
        entity.fallDistance = fallDistance;
        entity.yBodyRot = renderYawOffset;
        entity.yBodyRotO = prevRenderYawOffset;
        entity.yHeadRotO = prevRotationYawHead;
        entity.getAbilities().flying = capabilities.isFlying;
    }

    /**
     * 1.7.10's gravity and air drag, with what the game has added since: the gravity attribute, slow falling and
     * levitation.
     */
    public void applyGravity() {
        MobEffectInstance levitation = entity.getEffect(MobEffects.LEVITATION);
        if (levitation != null) {
            motionY += (0.05 * (levitation.getAmplifier() + 1) - motionY) * 0.2;
        } else {
            //#if >=1.21.1
            double gravity = entity.getGravity();
            //#else
            double gravity = entity.isNoGravity() ? 0 : 0.08;
            //#endif
            if (motionY <= 0 && entity.hasEffect(MobEffects.SLOW_FALLING)) gravity = Math.min(gravity, 0.01);
            motionY -= gravity;
        }
        motionY *= 0.98000001907348633D;
    }

    /** 1.7.10's moveFlying: push along the look direction by the strafe and forward input. */
    public void moveFlying(float strafe, float forward, float friction) {
        float total = strafe * strafe + forward * forward;
        if (total >= 1.0E-4F) {
            total = MathHelper.sqrt_float(total);
            if (total < 1.0F) total = 1.0F;
            total = friction / total;
            strafe *= total;
            forward *= total;
            float sin = MathHelper.sin(rotationYaw * (float) Math.PI / 180.0F);
            float cos = MathHelper.cos(rotationYaw * (float) Math.PI / 180.0F);
            motionX += strafe * cos - forward * sin;
            motionZ += forward * cos + strafe * sin;
        }
    }

    public boolean isRiding() {
        return entity.isPassenger();
    }

    /** The source moves the local player through {@link EntityPlayerSP}. */
    public void moveEntity(double x, double y, double z) {
        throw new UnsupportedOperationException("only the local player moves");
    }

    public boolean isSprinting() {
        return entity.isSprinting();
    }

    public void setSprinting(boolean sprinting) {
        entity.setSprinting(sprinting);
    }

    public boolean isInWater() {
        return entity.isInWater();
    }

    public boolean handleWaterMovement() {
        return entity.isInWater();
    }

    /** Whether lava touches the player's box, shrunk as 1.7.10 did. */
    public boolean handleLavaMovement() {
        AABB box = entity.getBoundingBox().deflate(0.1, 0.4, 0.1);
        int minX = MathHelper.floor_double(box.minX), maxX = MathHelper.floor_double(box.maxX);
        int minY = MathHelper.floor_double(box.minY), maxY = MathHelper.floor_double(box.maxY);
        int minZ = MathHelper.floor_double(box.minZ), maxZ = MathHelper.floor_double(box.maxZ);
        for (int x = minX; x <= maxX; x++)
            for (int y = minY; y <= maxY; y++)
                for (int z = minZ; z <= maxZ; z++)
                    if (worldObj.getLiquid(x, y, z) == Material.lava) return true;
        return false;
    }

    public boolean isUsingItem() {
        return entity.isUsingItem();
    }

    public boolean isBurning() {
        return entity.isOnFire();
    }

    public Random getRNG() {
        return random;
    }

    public int getFoodLevel() {
        return entity.getFoodData().getFoodLevel();
    }

    /** The player's profile name. */
    public String getName() {
        return entity.getScoreboardName();
    }

    public int getEntityId() {
        return entity.getId();
    }

    /** The vanilla sneak key state (1.7.10's EntityPlayerSP.isSneaking before Smart Moving overrode it). */
    public boolean isSneaking() {
        return entity.isShiftKeyDown();
    }

    public boolean isOnLadder() {
        return entity.onClimbable();
    }

    /** Whether the box moved by this offset is free of blocks and liquid. */
    public boolean isOffsetPositionInLiquid(double x, double y, double z) {
        AABB box = entity.getBoundingBox().move(x, y, z);
        return entity.level().noCollision(entity, box) && !entity.level().containsAnyLiquid(box);
    }

    public float getStepHeight() {
        //#if <=1.20.1
        return entity.maxUpStep();
        //#else
        return (float) entity.getAttributeValue(Attributes.STEP_HEIGHT);
        //#endif
    }

    /** The use animation of the item being used, by name ("BLOCK", "BOW", "EAT", ...), or "NONE". */
    public String getItemUseAnimation() {
        return entity.isUsingItem() ? entity.getUseItem().getUseAnimation().name() : "NONE";
    }

    /** Jump Boost's level (amplifier + 1), or 0. */
    public int getJumpBoostLevel() {
        //#if <=1.20.1
        net.minecraft.world.effect.MobEffectInstance effect = entity.getEffect(net.minecraft.world.effect.MobEffects.JUMP);
        //#elif <=1.21.1
        net.minecraft.world.effect.MobEffectInstance effect = entity.getEffect(net.minecraft.world.effect.MobEffects.JUMP);
        //#else
        net.minecraft.world.effect.MobEffectInstance effect = entity.getEffect(net.minecraft.world.effect.MobEffects.JUMP_BOOST);
        //#endif
        return effect == null ? 0 : effect.getAmplifier() + 1;
    }

    public float getAIMoveSpeed() {
        return (float) entity.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }
}
