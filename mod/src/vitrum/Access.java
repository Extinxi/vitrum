package vitrum;

import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/** What the page needs from the game's own debug overlay. */
public interface Access {
    LocalSampleLogger vitrum$frames();
    Level vitrum$level();
    LevelChunk vitrum$clientChunk();
    LevelChunk vitrum$serverChunk();
}
