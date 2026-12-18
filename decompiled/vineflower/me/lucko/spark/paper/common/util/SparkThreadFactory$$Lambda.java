package me.lucko.spark.paper.common.util;

import java.lang.Thread.UncaughtExceptionHandler;

// $VF: synthetic class
final class SparkThreadFactory$$Lambda implements UncaughtExceptionHandler {
   private SparkThreadFactory$$Lambda() {
   }

   @Override
   public void uncaughtException(Thread var1, Throwable var2) {
      SparkThreadFactory.lambda$static$0(var1, var2);
   }
}
