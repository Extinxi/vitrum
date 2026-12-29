package vitrum.mixin;

import vitrum.Bars;
import vitrum.Glass;
import vitrum.Small;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.scores.Objective;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The armour you wear instead of ten armour symbols, smaller items in the hotbar, a calm score list and clean titles. */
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

    private static final String FILL = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(IIIII)V";
    private int vitrum$boardTop;

    /** The score list moves in from the edge of the screen and lies on one piece of rounded glass. */
    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"))
    private void vitrum$boardIn(GuiGraphicsExtractor g, Objective o, CallbackInfo ci) {
        g.pose().pushMatrix();
        g.pose().translate(-7, 0);
    }

    @Inject(method = "displayScoreboardSidebar", at = @At("RETURN"))
    private void vitrum$boardOut(GuiGraphicsExtractor g, Objective o, CallbackInfo ci) { g.pose().popMatrix(); }

    @Redirect(method = "displayScoreboardSidebar", at = @At(value = "INVOKE", target = FILL, ordinal = 0))
    private void vitrum$boardTitle(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int color) { vitrum$boardTop = y0; }

    @Redirect(method = "displayScoreboardSidebar", at = @At(value = "INVOKE", target = FILL, ordinal = 1))
    private void vitrum$board(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int color) {
        Glass.panel(g, x0 - 3, vitrum$boardTop - 3, x1 + 3, y1 + 3, 0x8014161E);
    }

    /** Scores without a colour of their own are bright red in the game. Here they are calm. */
    @ModifyArg(method = "displayScoreboardSidebar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIIZ)V", ordinal = 2), index = 1)
    private Component vitrum$score(Component c) {
        return TextColor.fromLegacyFormat(ChatFormatting.RED).equals(c.getStyle().getColor()) ? c.copy().withColor(0xAADCFF) : c;
    }

    /** Big titles and the line above the hotbar: a thin soft edge, where the game puts a heavy black copy of the letters. */
    @Redirect(method = {"extractTitle", "extractOverlayMessage"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;textWithBackdrop(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IIII)V"))
    private void vitrum$title(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int width, int color) {
        String plain = text.getString();
        float one = 1 / (g.pose().m00 * Minecraft.getInstance().getWindow().getGuiScale());      // one pixel on the screen
        int dark = (color >>> 24) * 2 / 5 << 24;
        for (int i = 0; i < 4; i++) {
            g.pose().pushMatrix();
            g.pose().translate((i % 2 * 2 - 1) * one, (i / 2 * 3 - 1) * one);
            g.text(font, plain, x, y, dark, false);
            g.pose().popMatrix();
        }
        g.text(font, text, x, y, color, false);
    }

    /** The dot is always white. The game mixes its crosshair with the colours behind it, which hides it on grey stone. */
    @ModifyArg(method = "extractCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal = 0), index = 0)
    private GuiPipeline vitrum$dot(GuiPipeline mixed) { return GuiPipeline.TEXTURED; }
}
