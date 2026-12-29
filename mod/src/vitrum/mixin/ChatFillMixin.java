package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** While the chat is open: no dark box behind the line you write on, the lists of suggestions, or OneClient's emoji picker and its label. */
@Mixin(GuiGraphicsExtractor.class)
abstract class ChatFillMixin {
    @ModifyVariable(method = "fill(IIIII)V", at = @At("HEAD"), argsOnly = true, ordinal = 4)
    private int vitrum$clear(int color, int x0, int y0, int x1, int y1, int c) {
        if (!Small.chat || (color & 0xFFFFFF) != 0 && color != 0xF0100010 && color != 0x40FFFFFF) return color;      // black at any strength, the emoji picker, and the strip behind the chosen emoji
        if ((color & 0xFFFFFF) == 0 && x0 < 200) Small.listTop = Math.min(Small.listTop, Math.min(y0, y1));
        return 0;
    }
}
