package ca.spottedleaf.moonrise.patches.chunk_system.storage;

import java.io.IOException;
import net.minecraft.world.level.chunk.storage.RegionFile;

public interface ChunkSystemChunkBuffer {
   boolean moonrise$getWriteOnClose();

   void moonrise$setWriteOnClose(boolean var1);

   void moonrise$write(RegionFile var1) throws IOException;
}
