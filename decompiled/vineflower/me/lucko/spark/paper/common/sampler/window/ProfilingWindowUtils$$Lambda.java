package me.lucko.spark.paper.common.sampler.window;

import java.util.function.IntPredicate;

// $VF: synthetic class
final class ProfilingWindowUtils$$Lambda implements IntPredicate {
   private final int arg$1;

   private ProfilingWindowUtils$$Lambda(int var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(int var1) {
      return ProfilingWindowUtils.lambda$keepHistoryBefore$0(this.arg$1, var1);
   }
}
