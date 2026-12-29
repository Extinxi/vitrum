package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.screens.inventory.AbstractFurnaceScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** The game counts the recipe book button from the middle of the screen, so it follows the taller menu here. */
@Mixin({CraftingScreen.class, AbstractFurnaceScreen.class})
abstract class TallButtonMixin {
    @ModifyConstant(method = "getRecipeBookButtonPosition", constant = @Constant(intValue = 49))
    private int vitrum$button(int up) { return Small.tall(this) ? up + Small.MORE / 2 : up; }
}
