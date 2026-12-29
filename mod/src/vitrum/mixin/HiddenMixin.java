package vitrum.mixin;

import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** F1 hides the hotbar, the hand and everything else. In the game that stays on when you open another world, so it looks broken. Here every world starts with all of it visible. */
@Mixin(Hud.class)
abstract class HiddenMixin {
    @Shadow private boolean isHidden;

    @Inject(method = "onDisconnected", at = @At("RETURN"))
    private void vitrum$show(CallbackInfo ci) { isHidden = false; }
}
