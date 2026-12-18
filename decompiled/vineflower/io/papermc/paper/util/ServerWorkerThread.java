package io.papermc.paper.util;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.util.Util;

public class ServerWorkerThread extends Thread {
   private static final AtomicInteger threadId = new AtomicInteger(1);

   public ServerWorkerThread(Runnable target, String poolName, int priorityModifier) {
      super(target, "Worker-" + poolName + "-" + threadId.getAndIncrement());
      this.setPriority(5 + priorityModifier);
      this.setDaemon(true);
      this.setUncaughtExceptionHandler(Util::onThreadException);
   }
}
