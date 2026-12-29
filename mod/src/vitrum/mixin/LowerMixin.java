package vitrum.mixin;

import vitrum.Lower;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Slot.class)
abstract class LowerMixin implements Lower {
    @Shadow @Final @Mutable public int y;
    @Unique private boolean vitrum$moved;

    @Override public void vitrum$lower(int pixels) { if (!vitrum$moved) { vitrum$moved = true; y += pixels; } }
}
