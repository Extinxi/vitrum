package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Every text in the interface passes here: it gets smooth letters made for the size it is drawn at. */
@Mixin(GuiTextRenderState.class)
abstract class TextMixin {
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true)
    private static FormattedCharSequence vitrum$letters(FormattedCharSequence s, Font font, FormattedCharSequence same, Matrix3x2fc pose) { return Small.smooth(s, pose.m00()); }

    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static boolean vitrum$shadow(boolean shadow) { return shadow && !Small.smooth; }
}
