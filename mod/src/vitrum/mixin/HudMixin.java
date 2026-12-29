package vitrum.mixin;

import vitrum.Bars;
import vitrum.Small;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shows the armour you wear instead of ten armour symbols. */
@Mixin(Hud.class)
abstract class HudMixin {
    @Inject(method = "extractArmor", at = @At("HEAD"), cancellable = true)
    private static void vitrum$armor(GuiGraphicsExtractor g, Player p, int y, int rows, int height, int x, CallbackInfo ci) {
        Bars.armor(g, p, x, y - (rows - 1) * height - 10);
        ci.cancel();
    }

    /** Items in the hotbar are as big as the armour pieces, in the middle of the same place. */
    @Inject(method = "extractSlot", at = @At("HEAD"))
    private void vitrum$smaller(GuiGraphicsExtractor g, int x, int y, Player p, ItemStack s, int seed, CallbackInfo ci) {
        g.pose().pushMatrix();
        g.pose().translate(x + 8, y + 8);
        g.pose().scale(Bars.SIZE, Bars.SIZE);
        g.pose().translate(-x - 8, -y - 8);
        if (s.getCount() > 1) g.pose().translate(-1, -1);
        Small.bar = true;
    }

    @Inject(method = "extractSlot", at = @At("RETURN"))
    private void vitrum$after(GuiGraphicsExtractor g, int x, int y, Player p, ItemStack s, int seed, CallbackInfo ci) {
        g.pose().popMatrix();
        Small.bar = false;
    }
}
