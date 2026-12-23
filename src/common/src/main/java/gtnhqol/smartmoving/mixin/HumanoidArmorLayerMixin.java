package gtnhqol.smartmoving.mixin;

//#if <=1.21.1
import gtnhqol.smartmoving.client.render.Poses;
import gtnhqol.smartmoving.client.render.SmartPose;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.EquipmentSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Armor takes the skin's pose, then its own places for the squashed limbs. */
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {

    @Inject(method = "setPartVisibility", at = @At("TAIL"))
    private void smartmoving$pose(HumanoidModel<?> model, EquipmentSlot slot, CallbackInfo ci) {
        SmartPose pose = Poses.current;
        if (pose != null && pose.own) {
            Poses.apply(model, pose, slot == EquipmentSlot.LEGS ? SmartPose.LEGGINGS : SmartPose.ARMOR);
        }
    }
}
//#else
import gtnhqol.smartmoving.client.render.ArmorKind;
import gtnhqol.smartmoving.client.render.SmartPose;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tells each armor model whether it is the leggings or another piece: their squashed limbs differ. */
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {

    @Inject(method = "<init>(Lnet/minecraft/client/renderer/entity/RenderLayerParent;"
            + "Lnet/minecraft/client/renderer/entity/ArmorModelSet;Lnet/minecraft/client/renderer/entity/ArmorModelSet;"
            + "Lnet/minecraft/client/renderer/entity/layers/EquipmentLayerRenderer;)V", at = @At("TAIL"))
    private void smartmoving$kinds(RenderLayerParent<?, ?> renderer, ArmorModelSet<?> models, ArmorModelSet<?> babyModels,
            EquipmentLayerRenderer equipment, CallbackInfo ci) {
        for (ArmorModelSet<?> set : new ArmorModelSet<?>[] {models, babyModels}) {
            for (Object model : new Object[] {set.head(), set.chest(), set.feet()}) {
                if (model instanceof ArmorKind kind) kind.smartmoving$setKind(SmartPose.ARMOR);
            }
            if (set.legs() instanceof ArmorKind legs) legs.smartmoving$setKind(SmartPose.LEGGINGS);
        }
    }
}
//#endif
