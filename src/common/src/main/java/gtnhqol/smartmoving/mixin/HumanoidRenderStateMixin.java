package gtnhqol.smartmoving.mixin;

//#if >=26.1.2
import gtnhqol.smartmoving.client.render.PoseState;
import gtnhqol.smartmoving.client.render.SmartPose;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Carries a frame's pose from the player to the drawing of its models. */
@Mixin(HumanoidRenderState.class)
public abstract class HumanoidRenderStateMixin implements PoseState {

    @Unique
    private SmartPose smartmoving$pose;

    @Unique
    private boolean smartmoving$small;

    @Override
    public boolean smartmoving$isSmall() {
        return smartmoving$small;
    }

    @Override
    public void smartmoving$setSmall(boolean small) {
        smartmoving$small = small;
    }

    @Override
    public SmartPose smartmoving$pose() {
        return smartmoving$pose;
    }

    @Override
    public void smartmoving$setPose(SmartPose pose) {
        smartmoving$pose = pose;
    }
}
//#endif
