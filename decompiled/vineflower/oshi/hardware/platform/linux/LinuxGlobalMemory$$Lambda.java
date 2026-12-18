package oshi.hardware.platform.linux;

import java.util.function.Supplier;

// $VF: synthetic class
final class LinuxGlobalMemory$$Lambda implements Supplier {
   private final LinuxGlobalMemory arg$1;

   private LinuxGlobalMemory$$Lambda(LinuxGlobalMemory var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return this.arg$1.createVirtualMemory();
   }
}
