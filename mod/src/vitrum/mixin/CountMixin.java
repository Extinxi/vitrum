package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The number of items: in the game's own style and inside the item's own place. */
@Mixin(GuiGraphicsExtractor.class)
abstract class CountMixin {
    @Inject(method = "itemCount", at = @At("HEAD"), cancellable = true)
    private void vitrum$count(Font font, ItemStack s, int x, int y, String text, CallbackInfo ci) {
        if (s.getCount() != 1 || text != null) Small.count((GuiGraphicsExtractor) (Object) this, font, text == null ? String.valueOf(s.getCount()) : text, x, y);
        ci.cancel();
    }
}
