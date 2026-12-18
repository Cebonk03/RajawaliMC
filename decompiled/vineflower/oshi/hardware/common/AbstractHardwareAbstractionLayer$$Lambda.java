package oshi.hardware.common;

import java.util.function.Supplier;

// $VF: synthetic class
final class AbstractHardwareAbstractionLayer$$Lambda implements Supplier {
   private final AbstractHardwareAbstractionLayer arg$1;

   private AbstractHardwareAbstractionLayer$$Lambda(AbstractHardwareAbstractionLayer var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return this.arg$1.createSensors();
   }
}
