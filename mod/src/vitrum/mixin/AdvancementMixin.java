package vitrum.mixin;

import net.minecraft.client.gui.screens.advancements.AdvancementWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** One calm line between advancements, without the thick black edge. */
@Mixin(AdvancementWidget.class)
abstract class AdvancementMixin {
    @ModifyConstant(method = "extractConnectivity", constant = @Constant(intValue = 0xFF000000))
    private int vitrum$edge(int c) { return 0; }

    @ModifyConstant(method = "extractConnectivity", constant = @Constant(intValue = -1))
    private int vitrum$line(int c) { return 0xFFAEB3C0; }
}
