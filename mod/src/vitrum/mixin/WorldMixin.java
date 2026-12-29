package vitrum.mixin;

import vitrum.Small;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** While the world is prepared, text is Minecraft's own: signs and names belong to the world. */
@Mixin(LevelExtractor.class)
abstract class WorldMixin {
    @Inject(method = "extract(Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/client/Camera;F)V", at = @At("HEAD"))
    private void vitrum$start(CallbackInfo ci) { Small.world = true; }

    @Inject(method = "extract(Lnet/minecraft/client/DeltaTracker;Lnet/minecraft/client/Camera;F)V", at = @At("RETURN"))
    private void vitrum$end(CallbackInfo ci) { Small.world = false; }
}
