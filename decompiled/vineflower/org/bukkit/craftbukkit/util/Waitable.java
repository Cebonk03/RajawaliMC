package org.bukkit.craftbukkit.util;

import com.google.common.base.Preconditions;
import java.util.concurrent.ExecutionException;

public abstract class Waitable<T> implements Runnable {
   Throwable t = null;
   T value = (T)null;
   Waitable.Status status = Waitable.Status.WAITING;

   @Override
   public final void run() {
      synchronized (this) {
         Preconditions.checkState(this.status == Waitable.Status.WAITING, "Invalid state %s", this.status);
         this.status = Waitable.Status.RUNNING;
      }

      try {
         this.value = this.evaluate();
      } catch (Throwable t) {
         this.t = t;
      } finally {
         synchronized (this) {
            this.status = Waitable.Status.FINISHED;
            this.notifyAll();
         }
      }
   }

   protected abstract T evaluate();

   public synchronized T get() throws InterruptedException, ExecutionException {
      while (this.status != Waitable.Status.FINISHED) {
         this.wait();
      }

      if (this.t != null) {
         throw new ExecutionException(this.t);
      } else {
         return this.value;
      }
   }

   private enum Status {
      WAITING,
      RUNNING,
      FINISHED;
   }
}
