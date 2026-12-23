package gtnhqol.smartmoving.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Entity.class)
public interface EntityAccessor {

    @Accessor("stuckSpeedMultiplier")
    Vec3 smartmoving$getStuckSpeedMultiplier();

    @Accessor("stuckSpeedMultiplier")
    void smartmoving$setStuckSpeedMultiplier(Vec3 multiplier);
}
