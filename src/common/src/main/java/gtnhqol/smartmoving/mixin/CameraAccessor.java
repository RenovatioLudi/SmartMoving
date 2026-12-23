package gtnhqol.smartmoving.mixin;

import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Camera.class)
public interface CameraAccessor {

    @Accessor("eyeHeight")
    void smartmoving$setEyeHeight(float height);

    @Accessor("eyeHeightOld")
    void smartmoving$setEyeHeightOld(float height);
}
