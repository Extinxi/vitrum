package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A smaller chat that ends before the hotbar, so it never lies on top of the hearts or the armour. */
@Mixin(ChatComponent.class)
abstract class ChatSizeMixin {
    @Inject(method = "getScale", at = @At("RETURN"), cancellable = true)
    private void vitrum$small(CallbackInfoReturnable<Double> ci) { ci.setReturnValue(ci.getReturnValueD() * Small.chatSize()); }

    private static final String LINES = "extractRenderState(Lnet/minecraft/client/gui/components/ChatComponent$ChatGraphicsAccess;IILnet/minecraft/client/gui/components/ChatComponent$DisplayMode;)V";

    /** A little more air between the lines: 11 pixels for each, where the game has 9. */
    @ModifyConstant(method = LINES, constant = @Constant(intValue = 9, ordinal = 0))
    private int vitrum$air(int nine) { return nine + 2; }

    @ModifyConstant(method = LINES, constant = @Constant(intValue = 8, ordinal = 0))
    private int vitrum$middle(int eight) { return eight + 1; }

    @Inject(method = "getLineHeight", at = @At("RETURN"), cancellable = true)
    private void vitrum$page(CallbackInfoReturnable<Integer> ci) { ci.setReturnValue(ci.getReturnValueI() + 2); }

    @Inject(method = "getWidth()I", at = @At("RETURN"), cancellable = true)
    private void vitrum$narrow(CallbackInfoReturnable<Integer> ci) {
        int room = Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2 - 91 - 29 - 12;      // half the hotbar, the second hand and some air
        if (room > 100) ci.setReturnValue(Math.min(ci.getReturnValueI(), room));
    }
}
