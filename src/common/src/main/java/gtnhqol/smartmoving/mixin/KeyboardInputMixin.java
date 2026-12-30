package gtnhqol.smartmoving.mixin;

import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.client.player.KeyboardInput;
//#if >=26.1.2
import gtnhqol.smartmoving.client.SprintKey;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
//#endif

/** Where the newer versions read the Sprint key; up to 1.21.1 LocalPlayerMixin covers it. */
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {

    //#if >=26.1.2
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;isDown()Z"), require = 0)
    private boolean smartmoving$grabTakesSprint(KeyMapping key, Operation<Boolean> original) {
        return original.call(key) && !SprintKey.takenByGrab(key);
    }
    //#endif
}
