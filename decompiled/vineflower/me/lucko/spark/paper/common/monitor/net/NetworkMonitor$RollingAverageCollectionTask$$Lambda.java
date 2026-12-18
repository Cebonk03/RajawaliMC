package me.lucko.spark.paper.common.monitor.net;

import java.math.BigDecimal;

// $VF: synthetic class
final class NetworkMonitor$RollingAverageCollectionTask$$Lambda implements NetworkInterfaceAverages.RateCalculator {
   private NetworkMonitor$RollingAverageCollectionTask$$Lambda() {
   }

   @Override
   public BigDecimal calculate(long var1) {
      return NetworkMonitor.RollingAverageCollectionTask.calculateRate(var1);
   }
}
