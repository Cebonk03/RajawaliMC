package ca.spottedleaf.concurrentutil.numa;

import com.sun.jna.ptr.IntByReference;
import java.util.function.Supplier;

// $VF: synthetic class
final class LinuxNuma$$Lambda implements Supplier {
   private LinuxNuma$$Lambda() {
   }

   @Override
   public Object get() {
      return new IntByReference();
   }
}
