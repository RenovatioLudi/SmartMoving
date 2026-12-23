package gtnhqol.smartmoving.fabric.mixin;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
//#if <=1.21.1
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.Map;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
//#endif

/**
 * Up to 1.21.1 Fabric's game keeps one mapping per key, so Grab on Left Ctrl would take the key from the game's
 * sprint. Smart Moving reads its keys from the keyboard itself, so they stay out of that table.
 */
@Mixin(KeyMapping.class)
public abstract class KeyMappingMapMixin {

    //#if <=1.21.1
    @Unique
    private static boolean smartmoving$ours(Object key, Object value) {
        if (!(key instanceof InputConstants.Key) || !(value instanceof KeyMapping mapping)) return false;
        String name = mapping.getName();
        return name.equals("key.climb") || name.equals("key.config.toggle") || name.startsWith("key.speed.");
    }

    @WrapOperation(method = "<init>(Ljava/lang/String;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILjava/lang/String;)V",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object smartmoving$add(Map<Object, Object> map, Object key, Object value, Operation<Object> original) {
        return smartmoving$ours(key, value) ? null : original.call(map, key, value);
    }

    @WrapOperation(method = "resetMapping",
            at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private static Object smartmoving$readd(Map<Object, Object> map, Object key, Object value,
            Operation<Object> original) {
        return smartmoving$ours(key, value) ? null : original.call(map, key, value);
    }
    //#endif
}
