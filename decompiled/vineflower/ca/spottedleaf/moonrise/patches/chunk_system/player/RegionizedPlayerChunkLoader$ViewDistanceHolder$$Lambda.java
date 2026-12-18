package ca.spottedleaf.moonrise.patches.chunk_system.player;

import java.util.function.Function;

// $VF: synthetic class
final class RegionizedPlayerChunkLoader$ViewDistanceHolder$$Lambda implements Function {
   private final int arg$1;

   private RegionizedPlayerChunkLoader$ViewDistanceHolder$$Lambda(int var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(Object var1) {
      return RegionizedPlayerChunkLoader.ViewDistanceHolder.lambda$setTickViewDistance$0(this.arg$1, (RegionizedPlayerChunkLoader.ViewDistances)var1);
   }
}
