package ca.spottedleaf.moonrise.patches.chunk_system.level;

import java.io.IOException;
import net.minecraft.world.level.ChunkPos;

public interface ChunkSystemChunkMap {
   void moonrise$writeFinishCallback(ChunkPos var1) throws IOException;
}
