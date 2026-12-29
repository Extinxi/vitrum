package vitrum.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The item in your hand is half the usual size, so it covers less of the view. Maps and the empty hand are not changed. */
@Mixin(FirstPersonHandsAndItemsRenderer.class)
abstract class HandMixin {
    @Inject(method = "applyItemArmTransform", at = @At("RETURN"))
    private void vitrum$smaller(PoseStack pose, HumanoidArm arm, float height, CallbackInfo ci) { pose.scale(.5f, .5f, .5f); }
}
