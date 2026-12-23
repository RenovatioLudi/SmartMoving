package gtnhqol.smartmoving.mixin;

//#if >=1.21.1
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//#endif
import gtnhqol.smartmoving.server.ServerPlayerFacade;
import gtnhqol.smartmoving.server.SmartMovingServerPlayer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The source's SmartMovingServerPlayerBase. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin implements SmartMovingServerPlayer {

    @Unique
    private ServerPlayerFacade smartmoving$facade;

    @Override
    public ServerPlayerFacade smartmoving$facade() {
        if (smartmoving$facade == null) smartmoving$facade = new ServerPlayerFacade((ServerPlayer) (Object) this);
        return smartmoving$facade;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void smartmoving$beforeUpdate(CallbackInfo ci) {
        smartmoving$facade().moving.beforeOnUpdate();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void smartmoving$afterUpdate(CallbackInfo ci) {
        smartmoving$facade().moving.afterOnUpdate();
    }

    // 1.20.1's ServerPlayer inherits this method, so PlayerMixin wraps it there
    //#if >=1.21.1
    @WrapMethod(method = "checkMovementStatistics(DDD)V")
    private void smartmoving$movementStats(double x, double y, double z, Operation<Void> original) {
        ServerPlayerFacade facade = smartmoving$facade();
        facade.moving.beforeAddMovingHungerBatch();
        try {
            original.call(x, y, z);
        } finally {
            facade.moving.afterAddMovementStat();
        }
    }
    //#endif
}
