package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Messages move up while a list of commands or emoji is open, so the two never lie on top of each other. */
@Mixin(ChatScreen.class)
abstract class ChatLiftMixin {
    private static final String CHAT = "Lnet/minecraft/client/gui/components/ChatComponent;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/gui/Font;ILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;Z)V";

    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = CHAT))
    private void vitrum$up(GuiGraphicsExtractor g, CallbackInfo ci) {
        g.pose().pushMatrix();
        g.pose().translate(0, Math.min(0, Small.lastTop - (g.guiHeight() - 38)));
    }

    @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = CHAT, shift = At.Shift.AFTER))
    private void vitrum$back(GuiGraphicsExtractor g, CallbackInfo ci) { g.pose().popMatrix(); }
}
