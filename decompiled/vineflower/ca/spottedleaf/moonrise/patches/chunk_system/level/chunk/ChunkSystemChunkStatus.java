package ca.spottedleaf.moonrise.patches.chunk_system.level.chunk;

import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkSystemChunkStatus {
   boolean moonrise$isParallelCapable();

   void moonrise$setParallelCapable(boolean var1);

   int moonrise$getWriteRadius();

   void moonrise$setWriteRadius(int var1);

   ChunkStatus moonrise$getNextStatus();

   boolean moonrise$isEmptyLoadStatus();

   void moonrise$setEmptyLoadStatus(boolean var1);

   boolean moonrise$isEmptyGenStatus();

   AtomicBoolean moonrise$getWarnedAboutNoImmediateComplete();
}
