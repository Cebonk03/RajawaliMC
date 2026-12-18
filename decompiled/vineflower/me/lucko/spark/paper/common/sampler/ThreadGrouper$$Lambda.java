package me.lucko.spark.paper.common.sampler;

import java.util.function.Supplier;

// $VF: synthetic class
final class ThreadGrouper$$Lambda implements Supplier {
   private ThreadGrouper$$Lambda() {
   }

   @Override
   public Object get() {
      return new ThreadGrouper.AsOne();
   }
}
