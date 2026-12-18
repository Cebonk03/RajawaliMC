package me.lucko.spark.paper.common.monitor;

import java.util.concurrent.ThreadFactory;

// $VF: synthetic class
final class MonitoringExecutor$$Lambda implements ThreadFactory {
   private MonitoringExecutor$$Lambda() {
   }

   @Override
   public Thread newThread(Runnable var1) {
      return MonitoringExecutor.lambda$static$0(var1);
   }
}
