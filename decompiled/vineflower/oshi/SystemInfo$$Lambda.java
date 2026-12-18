package oshi;

import java.util.function.Supplier;

// $VF: synthetic class
final class SystemInfo$$Lambda implements Supplier {
   private SystemInfo$$Lambda() {
   }

   @Override
   public Object get() {
      return SystemInfo.createHardware();
   }
}
