package ca.spottedleaf.moonrise.patches.chunk_system.queue;

import java.util.Comparator;

// $VF: synthetic class
final class ChunkUnloadQueue$$Lambda implements Comparator {
   private ChunkUnloadQueue$$Lambda() {
   }

   @Override
   public int compare(Object var1, Object var2) {
      return ChunkUnloadQueue.lambda$retrieveForAllRegions$0((ChunkUnloadQueue.SectionToUnload)var1, (ChunkUnloadQueue.SectionToUnload)var2);
   }
}
