package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The lower half of a chest is one of the pictures that got taller. */
@Mixin(ContainerScreen.class)
abstract class TallChestMixin {
    @ModifyConstant(method = "extractBackground", constant = @Constant(intValue = 96))
    private int vitrum$lowerHalf(int h) { return Small.tall(this) ? h + Small.MORE : h; }
}
