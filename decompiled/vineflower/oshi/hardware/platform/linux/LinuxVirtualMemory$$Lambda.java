package oshi.hardware.platform.linux;

import java.util.function.Supplier;

// $VF: synthetic class
final class LinuxVirtualMemory$$Lambda implements Supplier {
   private LinuxVirtualMemory$$Lambda() {
   }

   @Override
   public Object get() {
      return LinuxVirtualMemory.queryVmStat();
   }
}
