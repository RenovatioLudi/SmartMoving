package gtnhqol.smartmoving.compat;

import gtnhqol.smartmoving.mixin.EntityAccessor;
import gtnhqol.smartmoving.mixin.LivingEntityAccessor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** The private entity fields the ported sources need. */
public final class Accessors {

    private Accessors() {
    }

    public static boolean isJumping(LivingEntity entity) {
        return ((LivingEntityAccessor) entity).smartmoving$isJumping();
    }

    public static void setJumping(LivingEntity entity, boolean jumping) {
        ((LivingEntityAccessor) entity).smartmoving$setJumping(jumping);
    }

    /** Cobwebs and the like (1.7.10's isInWeb). */
    public static boolean isStuckInBlock(LivingEntity entity) {
        return ((EntityAccessor) entity).smartmoving$getStuckSpeedMultiplier().lengthSqr() > 1.0E-7;
    }

    public static void clearStuckInBlock(LivingEntity entity) {
        ((EntityAccessor) entity).smartmoving$setStuckSpeedMultiplier(Vec3.ZERO);
    }
}
