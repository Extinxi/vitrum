package vitrum.mixin;

import vitrum.Small;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The mouse points at the right place in the smaller item screens. */
@Mixin(MouseHandler.class)
abstract class SmallMouseMixin {
    @Inject(method = {"getScaledXPos(Lcom/mojang/blaze3d/platform/Window;D)D", "getScaledYPos(Lcom/mojang/blaze3d/platform/Window;D)D"}, at = @At("RETURN"), cancellable = true)
    private static void vitrum$small(Window w, double v, CallbackInfoReturnable<Double> ci) {
        float f = Small.open();
        if (f != 1) ci.setReturnValue(ci.getReturnValueD() / f);
    }
}
