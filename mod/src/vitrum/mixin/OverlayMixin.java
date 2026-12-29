package vitrum.mixin;

import vitrum.Access;
import vitrum.Page;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DebugScreenOverlay.class)
abstract class OverlayMixin implements Access {
    @Shadow @Final private LocalSampleLogger frameTimeLogger;
    @Shadow private Level getLevel() { throw new AssertionError(); }
    @Shadow private LevelChunk getServerChunk() { throw new AssertionError(); }
    @Shadow private LevelChunk getClientChunk() { throw new AssertionError(); }

    public LocalSampleLogger vitrum$frames() { return frameTimeLogger; }
    public Level vitrum$level() { return getLevel(); }
    public LevelChunk vitrum$clientChunk() { return getClientChunk(); }
    public LevelChunk vitrum$serverChunk() { return getServerChunk(); }

    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void vitrum$draw(GuiGraphicsExtractor g, CallbackInfo ci) {
        if (Page.draw(Minecraft.getInstance(), g, this)) ci.cancel();
    }
}
