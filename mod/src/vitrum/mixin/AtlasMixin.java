package vitrum.mixin;

import com.mojang.blaze3d.systems.SamplerCache;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import net.minecraft.client.gui.render.GuiItemAtlas;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Items whose pixels do not land on whole screen pixels are scaled smoothly instead of losing every other line. */
@Mixin(GuiRenderer.class)
abstract class AtlasMixin {
    @Redirect(method = "submitBlitFromItemAtlas", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/SamplerCache;getRepeat(Lcom/mojang/renderpearl/api/textures/FilterMode;)Lcom/mojang/renderpearl/api/textures/GpuSampler;"))
    private GpuSampler vitrum$smooth(SamplerCache c, FilterMode f, GuiItemRenderState s, GuiItemAtlas.SlotView v) {
        float px = Math.abs(s.pose().m00()) * net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScale();
        return c.getRepeat(Math.abs(px - Math.round(px)) > .02f ? FilterMode.LINEAR : f);
    }
}
