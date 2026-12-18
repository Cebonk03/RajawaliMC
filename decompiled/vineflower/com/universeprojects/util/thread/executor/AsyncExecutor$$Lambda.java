package com.universeprojects.util.thread.executor;

import java.lang.Thread.UncaughtExceptionHandler;
import net.minecraft.util.Util;

// $VF: synthetic class
final class AsyncExecutor$$Lambda implements UncaughtExceptionHandler {
   private AsyncExecutor$$Lambda() {
   }

   @Override
   public void uncaughtException(Thread var1, Throwable var2) {
      Util.onThreadException(var1, var2);
   }
}
