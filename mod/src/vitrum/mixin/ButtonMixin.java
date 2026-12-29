package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The one button most people want on the death screen is blue. */
@Mixin(AbstractButton.class)
abstract class ButtonMixin {
    @ModifyArg(method = "extractDefaultSprite", index = 1, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIII)V"))
    private Identifier vitrum$main(Identifier id) { return Small.main((AbstractButton) (Object) this, id); }
}
