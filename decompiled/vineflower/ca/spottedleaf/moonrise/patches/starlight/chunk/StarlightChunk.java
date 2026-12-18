package ca.spottedleaf.moonrise.patches.starlight.chunk;

import ca.spottedleaf.moonrise.patches.starlight.light.SWMRNibbleArray;

public interface StarlightChunk {
   SWMRNibbleArray[] starlight$getBlockNibbles();

   void starlight$setBlockNibbles(SWMRNibbleArray[] var1);

   SWMRNibbleArray[] starlight$getSkyNibbles();

   void starlight$setSkyNibbles(SWMRNibbleArray[] var1);

   boolean[] starlight$getSkyEmptinessMap();

   void starlight$setSkyEmptinessMap(boolean[] var1);

   boolean[] starlight$getBlockEmptinessMap();

   void starlight$setBlockEmptinessMap(boolean[] var1);
}
