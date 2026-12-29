package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FontDescription;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Measures text with the smooth letters on the screens that use them. */
@Mixin(Font.class)
abstract class FontMixin {
    @ModifyVariable(method = "getGlyphSource", at = @At("HEAD"), argsOnly = true)
    private FontDescription vitrum$measure(FontDescription f) { return Small.smooth && f.equals(FontDescription.DEFAULT) ? Small.letters(1) : f; }
}
