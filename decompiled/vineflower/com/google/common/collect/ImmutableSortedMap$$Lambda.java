package com.google.common.collect;

import java.util.Comparator;
import java.util.Map.Entry;

// $VF: synthetic class
final class ImmutableSortedMap$$Lambda implements Comparator {
   private final Comparator arg$1;

   private ImmutableSortedMap$$Lambda(Comparator var1) {
      this.arg$1 = var1;
   }

   @Override
   public int compare(Object var1, Object var2) {
      return ImmutableSortedMap.lambda$fromEntries$0(this.arg$1, (Entry)var1, (Entry)var2);
   }
}
