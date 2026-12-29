package vitrum.mixin;

import vitrum.Page;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class MouseMixin {
    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    private void vitrum$click(long window, MouseButtonInfo b, int action, CallbackInfo ci) {
        if (action == 1 && b.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT && Page.click(Minecraft.getInstance())) ci.cancel();
    }
}
