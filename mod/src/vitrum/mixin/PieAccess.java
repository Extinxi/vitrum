package vitrum.mixin;

import net.minecraft.client.gui.components.debugchart.ProfilerPieChart;
import net.minecraft.util.profiling.ProfileResults;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ProfilerPieChart.class)
public interface PieAccess {
    @Accessor("profilerPieChartResults") ProfileResults vitrum$results();
    @Accessor("profilerTreePath") String vitrum$path();
}
