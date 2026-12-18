package me.lucko.spark.paper.common.sampler.aggregator;

import java.util.function.IntPredicate;
import java.util.function.Predicate;
import me.lucko.spark.paper.common.sampler.node.ThreadNode;

// $VF: synthetic class
final class AbstractDataAggregator$$Lambda implements Predicate {
   private final IntPredicate arg$1;

   private AbstractDataAggregator$$Lambda(IntPredicate var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return AbstractDataAggregator.lambda$pruneData$0(this.arg$1, (ThreadNode)var1);
   }
}
