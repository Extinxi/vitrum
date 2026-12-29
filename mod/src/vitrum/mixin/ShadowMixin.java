package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Minecraft's letters keep their shape, but the shadow is thinner and darker, so it is an edge and not a second grey letter. The smooth letters have none. */
@Mixin(BakedSheetGlyph.class)
abstract class ShadowMixin {
    @ModifyVariable(method = "createGlyph", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float vitrum$thin(float offset) { return offset * Small.shadow(); }

    @ModifyVariable(method = "createGlyph", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int vitrum$dark(int c) { return Small.smooth ? 0 : c & 0xFF000000 | c >> 1 & 0x7F7F7F; }
}
