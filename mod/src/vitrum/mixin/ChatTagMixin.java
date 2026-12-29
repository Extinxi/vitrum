package vitrum.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No coloured strip to the left of chat lines. The symbol with an explanation still shows when you point at a line. */
@Mixin(targets = {"net.minecraft.client.gui.components.ChatComponent$DrawingFocusedGraphicsAccess", "net.minecraft.client.gui.components.ChatComponent$DrawingBackgroundGraphicsAccess"})
abstract class ChatTagMixin {
    @Inject(method = "handleTag", at = @At("HEAD"), cancellable = true)
    private void vitrum$strip(CallbackInfo ci) { ci.cancel(); }
}
