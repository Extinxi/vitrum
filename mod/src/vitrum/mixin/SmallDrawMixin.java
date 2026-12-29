package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The parts of the drawing code that do not follow the smaller size by themselves: screen size, 3D figures, clipping and pictures. */
@Mixin(GuiGraphicsExtractor.class)
abstract class SmallDrawMixin {
    @Inject(method = {"guiWidth", "guiHeight"}, at = @At("RETURN"), cancellable = true)
    private void vitrum$size(CallbackInfoReturnable<Integer> ci) {
        if (Small.now != 1) ci.setReturnValue(Small.size(ci.getReturnValueI(), Small.now));
    }

    @ModifyVariable(method = {"containsPointInScissor", "entity", "book", "bannerPattern"}, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int vitrum$a(int v) { return Math.round(v * Small.now); }

    @ModifyVariable(method = {"containsPointInScissor", "entity", "book", "bannerPattern"}, at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int vitrum$b(int v) { return Math.round(v * Small.now); }

    @ModifyVariable(method = {"entity", "book", "bannerPattern"}, at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int vitrum$c(int v) { return Math.round(v * Small.now); }

    @ModifyVariable(method = {"entity", "book", "bannerPattern"}, at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private int vitrum$d(int v) { return Math.round(v * Small.now); }

    @ModifyVariable(method = {"entity", "book"}, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float vitrum$scale(float v) { return v * Small.now; }

    @ModifyVariable(method = {
        "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V",
        "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIIF)V",
        "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIII)V",
        "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIIIIII)V",
        "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIIIIIII)V"}, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private Identifier vitrum$sprite(Identifier id) { return Small.sprite(id); }
}
