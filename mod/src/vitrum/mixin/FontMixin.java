package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Smooth letters in the whole interface. Signs and names in the world keep Minecraft's own. */
@Mixin(Font.class)
abstract class FontMixin {
    @ModifyVariable(method = "getGlyphSource", at = @At("HEAD"), argsOnly = true)
    private FontDescription vitrum$letters(FontDescription f) { return !Small.world && f.equals(FontDescription.DEFAULT) ? Small.letters(1) : f; }

    @ModifyVariable(method = "lambda$new$0", at = @At("HEAD"), argsOnly = true)
    private Style vitrum$measure(Style s) { return Small.world ? s : Small.smooth(s, 1); }
}
