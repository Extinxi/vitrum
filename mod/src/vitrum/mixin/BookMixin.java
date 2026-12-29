package vitrum.mixin;

import net.minecraft.client.gui.render.pip.GuiBookModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The enchanting book's place follows the size of its picture (31 high in the normal game), so it is not cut off in the smaller menu. */
@Mixin(GuiBookModelRenderer.class)
abstract class BookMixin {
    @Inject(method = "getTranslateY", at = @At("HEAD"), cancellable = true)
    private void vitrum$place(int height, int gui, CallbackInfoReturnable<Float> ci) { ci.setReturnValue(17f * height / 31); }
}
