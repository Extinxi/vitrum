package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.screens.inventory.CrafterScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The crafter's arrow is counted from the middle of the screen too. */
@Mixin(CrafterScreen.class)
abstract class TallCrafterMixin {
    @ModifyConstant(method = "extractRedstone", constant = @Constant(intValue = 48))
    private int vitrum$arrow(int up) { return Small.tall(this) ? up + Small.MORE / 2 : up; }
}
