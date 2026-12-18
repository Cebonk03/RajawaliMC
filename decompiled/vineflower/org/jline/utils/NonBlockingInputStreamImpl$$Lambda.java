package org.jline.utils;

// $VF: synthetic class
final class NonBlockingInputStreamImpl$$Lambda implements Runnable {
   private final NonBlockingInputStreamImpl arg$1;

   private NonBlockingInputStreamImpl$$Lambda(NonBlockingInputStreamImpl var1) {
      this.arg$1 = var1;
   }

   @Override
   public void run() {
      this.arg$1.run();
   }
}
