package vitrum.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Frosted glass: blurs the world behind the inventory and chests instead of only darkening it. */
@Mixin(Screen.class)
abstract class ScreenMixin {
    @Shadow protected abstract void extractBlurredBackground(GuiGraphicsExtractor g);

    @Redirect(method = "extractBackground", require = 0, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/screens/Screen;extractTransparentBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void vitrum$frost(Screen s, GuiGraphicsExtractor g) {
        extractBlurredBackground(g);
        g.fill(0, 0, s.width, s.height, 0x14000000);
    }
}
