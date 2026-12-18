package oshi.hardware;

import java.util.function.Supplier;

// $VF: synthetic class
final class CentralProcessor$ProcessorIdentifier$$Lambda implements Supplier {
   private final CentralProcessor.ProcessorIdentifier arg$1;

   private CentralProcessor$ProcessorIdentifier$$Lambda(CentralProcessor.ProcessorIdentifier var1) {
      this.arg$1 = var1;
   }

   @Override
   public Object get() {
      return this.arg$1.queryMicroarchitecture();
   }
}
