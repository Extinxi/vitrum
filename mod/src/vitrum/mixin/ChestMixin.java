package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Chests of every height share one picture, so the frame around the places is drawn here at the right height. */
@Mixin(ContainerScreen.class)
abstract class ChestMixin extends AbstractContainerScreen<ChestMenu> {
    private ChestMixin(ChestMenu m, Inventory i, Component c) { super(m, i, c); }

    @Inject(method = "extractBackground", at = @At("RETURN"))
    private void vitrum$frame(GuiGraphicsExtractor g, CallbackInfo ci) {
        var frame = Small.get("tray");
        if (frame != null) g.blitSprite(GuiPipeline.TEXTURED, frame, leftPos + 5, topPos + 15, 166, menu.getRowCount() * 18 + 4);
    }
}
