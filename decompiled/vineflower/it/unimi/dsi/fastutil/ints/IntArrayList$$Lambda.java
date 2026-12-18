package it.unimi.dsi.fastutil.ints;

import java.util.function.BiConsumer;

// $VF: synthetic class
final class IntArrayList$$Lambda implements BiConsumer {
   private IntArrayList$$Lambda() {
   }

   @Override
   public void accept(Object var1, Object var2) {
      ((IntArrayList)var1).addAll((IntArrayList & IntList)var2);
   }
}
