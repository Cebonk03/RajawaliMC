package com.universeprojects.util.thread;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

// $VF: synthetic class
final class Threads$$Lambda implements RejectedExecutionHandler {
   private Threads$$Lambda() {
   }

   @Override
   public void rejectedExecution(Runnable var1, ThreadPoolExecutor var2) {
      Threads.lambda$static$1(var1, var2);
   }
}
