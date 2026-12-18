package net.minecraft.util.profiling;

import java.util.function.Supplier;

// $VF: synthetic class
final class Profiler$$Lambda implements Supplier {
   private Profiler$$Lambda() {
   }

   @Override
   public Object get() {
      return new TracyZoneFiller();
   }
}
