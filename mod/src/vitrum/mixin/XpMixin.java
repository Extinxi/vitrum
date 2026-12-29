package vitrum.mixin;

import vitrum.Bars;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.ExperienceBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceBar.class)
abstract class XpMixin {
    @Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
    private void vitrum$xp(GuiGraphicsExtractor g, CallbackInfo ci) {
        Bars.xp(g, Minecraft.getInstance().player);
        ci.cancel();
    }
}
