package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dark text in the item screens is white with a shadow on glass, so they can always be read. */
@Mixin(GuiGraphicsExtractor.class)
abstract class TitleMixin {
    @Shadow public abstract void text(Font font, FormattedCharSequence s, int x, int y, int color, boolean shadow);

    @ModifyVariable(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V", at = @At("HEAD"), argsOnly = true)
    private FormattedCharSequence vitrum$smooth(FormattedCharSequence s) { return Small.smooth ? Small.smooth(s, ((GuiGraphicsExtractor) (Object) this).pose().m00) : s; }

    @Inject(method = "text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V", at = @At("HEAD"), cancellable = true)
    private void vitrum$title(Font font, FormattedCharSequence s, int x, int y, int color, boolean shadow, CallbackInfo ci) {
        if (!Small.menu || shadow && color != 0xFF808080) return;
        int ink = Small.ink(color);
        if (ink == color) return;
        text(font, s, x, y, ink, true);
        ci.cancel();
    }
}
