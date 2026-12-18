package com.google.common.collect;

import java.util.Set;
import java.util.function.Predicate;

// $VF: synthetic class
final class Sets$1$$Lambda implements Predicate {
   private final Set arg$1;

   private Sets$1$$Lambda(Set var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return <unrepresentable>.lambda$stream$0(this.arg$1, var1);
   }
}
