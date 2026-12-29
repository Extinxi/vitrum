package vitrum.mixin;

import vitrum.Lower;
import vitrum.Small;
import net.minecraft.client.gui.screens.inventory.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A little more height between the upper part of a menu and the inventory, with the text in the middle of the gap. The pack draws the menus at the same height. */
@Mixin(AbstractContainerScreen.class)
abstract class TallMixin {
    @Shadow @Final @Mutable protected int imageHeight;
    @Shadow @Final protected AbstractContainerMenu menu;
    @Shadow protected int titleLabelY;
    @Shadow protected int inventoryLabelY;

    @Inject(method = "<init>(Lnet/minecraft/world/inventory/AbstractContainerMenu;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/chat/Component;II)V", at = @At("RETURN"))
    private void vitrum$taller(AbstractContainerMenu m, Inventory inv, Component title, int w, int h, CallbackInfo ci) {
        if (!Small.tall(this)) return;
        imageHeight += Small.MORE;
        inventoryLabelY += Small.MORE;
        for (Slot s : m.slots) if (s.container instanceof Inventory) ((Lower) s).vitrum$lower(Small.MORE);
    }

    @Inject(method = "init()V", at = @At("HEAD"))
    private void vitrum$labels(CallbackInfo ci) {
        if (!Small.tall(this)) return;
        int top = Integer.MAX_VALUE;
        for (Slot s : menu.slots) if (s.container instanceof Inventory) top = Math.min(top, s.y);
        if (top == Integer.MAX_VALUE) return;
        inventoryLabelY = top - 14;      // letters are 7 high: 4 pixels of air above and below them
        Object me = this;
        if (me instanceof AnvilScreen) return;      // already in the middle above the text field
        titleLabelY = me instanceof SmithingScreen ? 18 : me instanceof CartographyTableScreen ? 3 : me instanceof HopperScreen || me instanceof GrindstoneScreen ? 5 : 4;
    }
}
