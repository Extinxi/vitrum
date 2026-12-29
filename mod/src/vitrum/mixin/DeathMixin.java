package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.network.chat.Component;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The title is drawn twice as big, so it gets letters made for that size. */
@Mixin(DeathScreen.class)
abstract class DeathMixin {
    @Redirect(method = "visitText", at = @At(value = "FIELD", opcode = Opcodes.GETFIELD, target = "Lnet/minecraft/client/gui/screens/DeathScreen;title:Lnet/minecraft/network/chat/Component;"))
    private Component vitrum$title(DeathScreen s) { return s.getTitle().copy().withStyle(st -> st.withFont(Small.letters(2))); }
}
