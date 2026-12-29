package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The recipe book is as tall as the menu beside it. */
@Mixin(RecipeBookComponent.class)
abstract class TallBookMixin {
    @ModifyConstant(method = "initVisuals", constant = @Constant(intValue = 166))
    private int vitrum$place(int h) { return Small.tallBook ? h + Small.MORE : h; }

    @Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIII)V"))
    private void vitrum$pane(GuiGraphicsExtractor g, GuiPipeline p, Identifier id, int x, int y, float u, float v, int w, int h, int tw, int th) {
        if (!Small.tallBook) { g.blit(p, id, x, y, u, v, w, h, tw, th); return; }
        int upper = 110;      // below this the pane is even glass, so a few rows can be used twice
        g.blit(p, id, x, y, u, v, w, upper, tw, th);
        g.blit(p, id, x, y + upper, u, v + upper - Small.MORE, w, h - upper + Small.MORE, tw, th);
    }
}
