package vitrum.mixin;

import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The second line of a long chat message starts straight below the first. The game pushes it in by one space. */
@Mixin(ComponentRenderUtils.class)
abstract class WrapMixin {
    @Redirect(method = "lambda$wrapComponents$1", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/FormattedCharSequence;composite(Lnet/minecraft/util/FormattedCharSequence;Lnet/minecraft/util/FormattedCharSequence;)Lnet/minecraft/util/FormattedCharSequence;"))
    private static FormattedCharSequence vitrum$straight(FormattedCharSequence space, FormattedCharSequence line) { return line; }
}
