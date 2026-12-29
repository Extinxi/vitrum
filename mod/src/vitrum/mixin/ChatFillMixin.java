package vitrum.mixin;

import vitrum.Glass;
import vitrum.Small;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While the chat is open: no dark box behind the line you write on or the lists of suggestions, and OneClient's emoji picker lies on rounded glass. */
@Mixin(GuiGraphicsExtractor.class)
abstract class ChatFillMixin {
    @Inject(method = "fill(IIIII)V", at = @At("HEAD"), cancellable = true)
    private void vitrum$glass(int x0, int y0, int x1, int y1, int color, CallbackInfo ci) {
        if (!Small.chat) return;
        GuiGraphicsExtractor g = (GuiGraphicsExtractor) (Object) this;
        boolean black = (color & 0xFFFFFF) == 0, cell = x1 - x0 == y1 - y0 && y1 - y0 <= 14;
        if (cell && (color == 0x40FFFFFF || color == 0x29FFFFFF)) Glass.spot(g, x0, y0, x1, y1);      // the emoji you point at, and the button
        else if (!black && color != 0xF0100010 && color != 0x40FFFFFF) return;
        else if (y1 - y0 >= 80) Glass.panel(g, x0 - 2, y0 - 2, x1 + 2, y1 + 1, 0xE614161E);          // the emoji picker: dark enough to hide the hotbar behind it
        if (black && x0 < 200) Small.listTop = Math.min(Small.listTop, Math.min(y0, y1));
        ci.cancel();
    }
}
