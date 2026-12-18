package it.unimi.dsi.fastutil.ints;

import java.util.function.Consumer;

// $VF: synthetic class
final class IntSpliterator$$Lambda implements java.util.function.IntConsumer {
   private final Consumer arg$1;

   private IntSpliterator$$Lambda(Consumer var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(int var1) {
      this.arg$1.accept(var1);
   }
}
