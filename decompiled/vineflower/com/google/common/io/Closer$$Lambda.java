package com.google.common.io;

import java.io.Closeable;

// $VF: synthetic class
final class Closer$$Lambda implements Closer.Suppressor {
   private Closer$$Lambda() {
   }

   @Override
   public void suppress(Closeable var1, Throwable var2, Throwable var3) {
      Closer.lambda$static$0(var1, var2, var3);
   }
}
