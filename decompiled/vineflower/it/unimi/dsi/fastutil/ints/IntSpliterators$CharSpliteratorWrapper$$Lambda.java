package it.unimi.dsi.fastutil.ints;

import it.unimi.dsi.fastutil.chars.CharConsumer;

// $VF: synthetic class
final class IntSpliterators$CharSpliteratorWrapper$$Lambda implements CharConsumer {
   private final java.util.function.IntConsumer arg$1;

   private IntSpliterators$CharSpliteratorWrapper$$Lambda(java.util.function.IntConsumer var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(char var1) {
      this.arg$1.accept(var1);
   }
}
