package net.minecraft.world.level.storage;

import java.util.Map.Entry;

// $VF: synthetic class
final class DimensionDataStorage$$Lambda implements Runnable {
   private final DimensionDataStorage arg$1;
   private final Entry arg$2;

   private DimensionDataStorage$$Lambda(DimensionDataStorage var1, Entry var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public void run() {
      this.arg$1.lambda$scheduleSave$7(this.arg$2);
   }
}
