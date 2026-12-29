package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** Both titles of a trader stand in the middle above what is under them. */
@Mixin(MerchantScreen.class)
abstract class TallTraderMixin {
    @ModifyConstant(method = "extractLabels", constant = @Constant(intValue = 6))
    private int vitrum$titles(int y) { return Small.tall(this) ? 5 : y; }
}
