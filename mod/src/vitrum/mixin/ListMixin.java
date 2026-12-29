package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dark glass behind the statistics, so every row can be read. */
@Mixin(AbstractSelectionList.class)
abstract class ListMixin {
    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    private void vitrum$glass(GuiGraphicsExtractor g, CallbackInfo ci) {
        AbstractWidget w = (AbstractWidget) (Object) this;
        if (Small.smooth) g.fill(w.getX(), w.getY(), w.getRight(), w.getBottom(), 0xA814161E);
    }
}
