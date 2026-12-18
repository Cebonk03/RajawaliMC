package me.lucko.spark.paper.common.platform.world;

import java.util.concurrent.Executor;
import me.lucko.spark.paper.common.SparkPlugin;

// $VF: synthetic class
final class AsyncWorldInfoProvider$$Lambda implements Executor {
   private final SparkPlugin arg$1;

   private AsyncWorldInfoProvider$$Lambda(SparkPlugin var1) {
      this.arg$1 = var1;
   }

   @Override
   public void execute(Runnable var1) {
      this.arg$1.executeSync(var1);
   }
}
