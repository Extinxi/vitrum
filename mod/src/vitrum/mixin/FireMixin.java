package vitrum.mixin;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** When you burn, the flames stay at the bottom of the screen. You still see that you are on fire, and where you are going. */
@Mixin(ScreenEffectRenderer.class)
abstract class FireMixin {
    @Inject(method = "buildFireQuad", at = @At("HEAD"))
    private static void vitrum$lower(TextureAtlasSprite flames, VertexConsumer out, Matrix4f at, CallbackInfo ci) { at.translate(0, -.36f, 0); }
}
