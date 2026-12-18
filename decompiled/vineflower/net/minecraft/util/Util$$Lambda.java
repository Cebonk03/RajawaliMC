package net.minecraft.util;

import java.lang.Thread.UncaughtExceptionHandler;

// $VF: synthetic class
final class Util$$Lambda implements UncaughtExceptionHandler {
   private Util$$Lambda() {
   }

   @Override
   public void uncaughtException(Thread var1, Throwable var2) {
      Util.onThreadException(var1, var2);
   }
}
