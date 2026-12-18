package ca.spottedleaf.moonrise.patches.chunk_system.scheduling;

import ca.spottedleaf.concurrentutil.util.ConcurrentUtil;
import ca.spottedleaf.concurrentutil.util.Priority;
import java.lang.invoke.VarHandle;

public abstract class PriorityHolder {
   protected volatile int priority;
   protected static final VarHandle PRIORITY_HANDLE = ConcurrentUtil.getVarHandle(PriorityHolder.class, "priority", int.class);
   protected static final int PRIORITY_SCHEDULED = Integer.MIN_VALUE;
   protected static final int PRIORITY_EXECUTED = 1073741824;

   protected final int getPriorityVolatile() {
      return (int)PRIORITY_HANDLE.getVolatile((PriorityHolder)this);
   }

   protected final int compareAndExchangePriorityVolatile(int expect, int update) {
      return (int)PRIORITY_HANDLE.compareAndExchange((PriorityHolder)this, (int)expect, (int)update);
   }

   protected final int getAndOrPriorityVolatile(int val) {
      return (int)PRIORITY_HANDLE.getAndBitwiseOr((PriorityHolder)this, (int)val);
   }

   protected final void setPriorityPlain(int val) {
      PRIORITY_HANDLE.set((PriorityHolder)this, (int)val);
   }

   protected PriorityHolder(Priority priority) {
      if (!Priority.isValidPriority(priority)) {
         throw new IllegalArgumentException("Invalid priority " + priority);
      }

      this.setPriorityPlain(priority.priority);
   }

   public boolean isScheduled() {
      return (this.getPriorityVolatile() & -2147483648) != 0;
   }

   public boolean markExecuting() {
      return (this.getAndOrPriorityVolatile(1073741824) & 1073741824) == 0;
   }

   public boolean isMarkedExecuted() {
      return (this.getPriorityVolatile() & 1073741824) != 0;
   }

   public void cancel() {
      if ((this.getAndOrPriorityVolatile(1073741824) & 1073741824) == 0) {
         this.cancelScheduled();
      }
   }

   public void schedule() {
      int priority = this.getPriorityVolatile();
      if ((priority & -2147483648) != 0) {
         throw new IllegalStateException("schedule() called twice");
      }

      if ((priority & 1073741824) == 0) {
         this.scheduleTask(Priority.getPriority(priority));
         int failures = 0;

         while (priority != (priority = this.compareAndExchangePriorityVolatile(priority, priority | -2147483648))) {
            if ((priority & -2147483648) != 0) {
               throw new IllegalStateException("schedule() called twice");
            }

            if ((priority & 1073741824) != 0) {
               return;
            }

            this.setPriorityScheduled(Priority.getPriority(priority));
            failures++;

            for (int i = 0; i < failures; i++) {
               ConcurrentUtil.backoff();
            }
         }
      }
   }

   public final Priority getPriority() {
      int ret = this.getPriorityVolatile();
      if ((ret & 1073741824) != 0) {
         return Priority.COMPLETING;
      } else {
         return (ret & -2147483648) != 0 ? this.getScheduledPriority() : Priority.getPriority(ret);
      }
   }

   public final void lowerPriority(Priority priority) {
      if (!Priority.isValidPriority(priority)) {
         throw new IllegalArgumentException("Invalid priority " + priority);
      }

      int failures = 0;
      int curr = this.getPriorityVolatile();

      while ((curr & 1073741824) == 0) {
         if ((curr & -2147483648) != 0) {
            this.lowerPriorityScheduled(priority);
            return;
         }

         if (!priority.isLowerPriority(curr)) {
            return;
         }

         if (curr == (curr = this.compareAndExchangePriorityVolatile(curr, priority.priority))) {
            return;
         }

         failures++;

         for (int i = 0; i < failures; i++) {
            ConcurrentUtil.backoff();
         }
      }
   }

   public final void setPriority(Priority priority) {
      if (!Priority.isValidPriority(priority)) {
         throw new IllegalArgumentException("Invalid priority " + priority);
      }

      int failures = 0;
      int curr = this.getPriorityVolatile();

      while ((curr & 1073741824) == 0) {
         if ((curr & -2147483648) != 0) {
            this.setPriorityScheduled(priority);
            return;
         }

         if (curr == (curr = this.compareAndExchangePriorityVolatile(curr, priority.priority))) {
            return;
         }

         failures++;

         for (int i = 0; i < failures; i++) {
            ConcurrentUtil.backoff();
         }
      }
   }

   public final void raisePriority(Priority priority) {
      if (!Priority.isValidPriority(priority)) {
         throw new IllegalArgumentException("Invalid priority " + priority);
      }

      int failures = 0;
      int curr = this.getPriorityVolatile();

      while ((curr & 1073741824) == 0) {
         if ((curr & -2147483648) != 0) {
            this.raisePriorityScheduled(priority);
            return;
         }

         if (!priority.isHigherPriority(curr)) {
            return;
         }

         if (curr == (curr = this.compareAndExchangePriorityVolatile(curr, priority.priority))) {
            return;
         }

         failures++;

         for (int i = 0; i < failures; i++) {
            ConcurrentUtil.backoff();
         }
      }
   }

   protected abstract void cancelScheduled();

   protected abstract Priority getScheduledPriority();

   protected abstract void scheduleTask(Priority var1);

   protected abstract void lowerPriorityScheduled(Priority var1);

   protected abstract void setPriorityScheduled(Priority var1);

   protected abstract void raisePriorityScheduled(Priority var1);
}
