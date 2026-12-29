package vitrum.mixin;

import net.minecraft.client.renderer.state.gui.pip.GuiBannerResultRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The banner in the loom follows the size of its picture (40 high in the normal game). */
@Mixin(GuiBannerResultRenderState.class)
abstract class BannerMixin {
    @Shadow public abstract int y0();
    @Shadow public abstract int y1();

    @Inject(method = "scale", at = @At("RETURN"), cancellable = true)
    private void vitrum$size(CallbackInfoReturnable<Float> ci) { ci.setReturnValue(ci.getReturnValueF() * (y1() - y0()) / 40f); }
}
