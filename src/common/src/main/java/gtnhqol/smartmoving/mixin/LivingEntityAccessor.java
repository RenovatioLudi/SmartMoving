package gtnhqol.smartmoving.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {

    @Accessor("jumping")
    boolean smartmoving$isJumping();

    @Accessor("jumping")
    void smartmoving$setJumping(boolean jumping);
}
