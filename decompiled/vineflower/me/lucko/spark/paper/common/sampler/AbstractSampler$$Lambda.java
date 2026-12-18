package me.lucko.spark.paper.common.sampler;

import java.util.function.Predicate;
import me.lucko.spark.paper.common.ws.ViewerSocket;

// $VF: synthetic class
final class AbstractSampler$$Lambda implements Predicate {
   private final AbstractSampler arg$1;

   private AbstractSampler$$Lambda(AbstractSampler var1) {
      this.arg$1 = var1;
   }

   @Override
   public boolean test(Object var1) {
      return this.arg$1.lambda$processWindowRotate$0((ViewerSocket)var1);
   }
}
