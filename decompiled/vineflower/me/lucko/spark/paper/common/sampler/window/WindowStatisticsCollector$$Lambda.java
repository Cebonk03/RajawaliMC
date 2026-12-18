package me.lucko.spark.paper.common.sampler.window;

import java.util.function.IntPredicate;
import java.util.function.Predicate;

// $VF: synthetic class
final class WindowStatisticsCollector$$Lambda implements Predicate {
   private final IntPredicate arg$1;

   private WindowStatisticsCollector$$Lambda(IntPredicate var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return this.arg$1.test((Integer)var1);
   }
}
