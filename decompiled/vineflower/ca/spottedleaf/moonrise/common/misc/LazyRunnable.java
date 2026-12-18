package ca.spottedleaf.moonrise.common.misc;

import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import java.lang.invoke.VarHandle;

public final class LazyRunnable implements Runnable {
   private volatile Runnable toRun;
   private static final VarHandle TO_RUN_HANDLE = ConcurrentUtil.getVarHandle(LazyRunnable.class, "toRun", Runnable.class);

   public void setRunnable(Runnable run) {
      Runnable prev = (Runnable)TO_RUN_HANDLE.compareAndExchange((LazyRunnable)this, (Runnable)((Runnable)null), (Runnable)run);
      if (prev != null) {
         throw new IllegalStateException("Runnable already set");
      }
   }

   @Override
   public void run() {
      (Runnable)TO_RUN_HANDLE.getVolatile((LazyRunnable)this).run();
   }
}
