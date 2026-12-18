package com.google.common.collect;

import java.util.function.IntFunction;

// $VF: synthetic class
final class IndexedImmutableSet$$Lambda implements IntFunction {
   private final IndexedImmutableSet arg$1;

   private IndexedImmutableSet$$Lambda(IndexedImmutableSet var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object apply(int var1) {
      return this.arg$1.get(var1);
   }
}
