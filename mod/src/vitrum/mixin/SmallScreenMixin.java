package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
abstract class SmallScreenMixin {
    @ModifyVariable(method = {"init(II)V", "resize(II)V"}, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int vitrum$width(int w) { Small.find(); Small.tallBook = Small.tall(this) && (Object) this instanceof AbstractRecipeBookScreen<?>; return Small.size(w, Small.of((Screen) (Object) this)); }

    @ModifyVariable(method = {"init(II)V", "resize(II)V"}, at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int vitrum$height(int h) { return Small.size(h, Small.of((Screen) (Object) this)); }

    @Inject(method = {"init(II)V", "resize(II)V"}, at = @At("HEAD"))
    private void vitrum$measure(int w, int h, CallbackInfo ci) { Small.smooth = Small.stops((Screen) (Object) this); }

    @Inject(method = {"init(II)V", "resize(II)V"}, at = @At("RETURN"))
    private void vitrum$measured(int w, int h, CallbackInfo ci) { Small.smooth = false; }

    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"))
    private void vitrum$start(GuiGraphicsExtractor g, CallbackInfo ci) {
        Screen s = (Screen) (Object) this;
        Small.menu = s instanceof AbstractContainerScreen<?> || s instanceof AdvancementsScreen;
        Small.chat = s instanceof ChatScreen;
        Small.smooth = Small.stops(s);
        Small.now = Small.of(s);
        g.pose().pushMatrix();
        g.pose().scale(Small.now, Small.now);
    }

    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("RETURN"))
    private void vitrum$end(GuiGraphicsExtractor g, CallbackInfo ci) {
        g.pose().popMatrix();
        Small.now = 1;
        Small.menu = false;
        Small.smooth = false;
        Small.lastTop = Small.chat ? Small.listTop : 9999;
        Small.listTop = 9999;
        Small.chat = false;
    }
}
