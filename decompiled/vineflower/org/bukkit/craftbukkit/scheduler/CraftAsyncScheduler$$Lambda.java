package org.bukkit.craftbukkit.scheduler;

// $VF: synthetic class
final class CraftAsyncScheduler$$Lambda implements Runnable {
   private final CraftAsyncScheduler arg$1;

   private CraftAsyncScheduler$$Lambda(CraftAsyncScheduler var1) {
      this.arg$1 = var1;
   }

   @Override
   public void run() {
      this.arg$1.lambda$mainThreadHeartbeat$2();
   }
}
