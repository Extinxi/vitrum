package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While the world is drawn, text is Minecraft's own: signs and names belong to the world. */
@Mixin(GameRenderer.class)
abstract class WorldDrawMixin {
    @Inject(method = "renderLevel()V", at = @At("HEAD"))
    private void vitrum$start(CallbackInfo ci) { Small.world = true; }

    @Inject(method = "renderLevel()V", at = @At("RETURN"))
    private void vitrum$end(CallbackInfo ci) { Small.world = false; }
}
