package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** An item is a little smaller than its place, so there is air between it and the lines around it. */
@Mixin(SlotWidget.class)
abstract class SlotMixin {
    private static final String G = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;";

    @Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = G + "item(Lnet/minecraft/world/item/ItemStack;III)V"))
    private void vitrum$item(GuiGraphicsExtractor g, ItemStack s, int x, int y, int seed) { Small.in(g, x, y, s); g.item(s, x, y, seed); Small.out(g); }

    @Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = G + "fakeItem(Lnet/minecraft/world/item/ItemStack;III)V"))
    private void vitrum$fake(GuiGraphicsExtractor g, ItemStack s, int x, int y, int seed) { Small.in(g, x, y, s); g.fakeItem(s, x, y, seed); Small.out(g); }

    @Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = G + "itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
    private void vitrum$marks(GuiGraphicsExtractor g, Font f, ItemStack s, int x, int y, String count) { Small.in(g, x, y); g.itemDecorations(f, s, x, y, count); Small.out(g); }

    @Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = G + "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void vitrum$empty(GuiGraphicsExtractor g, GuiPipeline p, Identifier id, int x, int y, int w, int h) { Small.in(g, x, y); g.blitSprite(p, id, x, y, w, h); Small.out(g); }
}
