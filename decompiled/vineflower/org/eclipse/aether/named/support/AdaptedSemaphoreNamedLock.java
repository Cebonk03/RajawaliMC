package org.eclipse.aether.named.support;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.TimeUnit;

public class AdaptedSemaphoreNamedLock extends NamedLockSupport {
   private static final int NONE = 0;
   private static final int SHARED = 1;
   private static final int EXCLUSIVE = Integer.MAX_VALUE;
   private final ThreadLocal<Deque<Integer>> threadPerms = ThreadLocal.withInitial(ArrayDeque::new);
   private final AdaptedSemaphoreNamedLock.AdaptedSemaphore semaphore;

   public AdaptedSemaphoreNamedLock(String name, NamedLockFactorySupport factory, AdaptedSemaphoreNamedLock.AdaptedSemaphore semaphore) {
      super(name, factory);
      this.semaphore = semaphore;
   }

   @Override
   protected boolean doLockShared(long time, TimeUnit unit) throws InterruptedException {
      Deque<Integer> perms = this.threadPerms.get();
      if (!perms.isEmpty()) {
         perms.push(0);
         return true;
      } else if (this.semaphore.tryAcquire(1, time, unit)) {
         perms.push(1);
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected boolean doLockExclusively(long time, TimeUnit unit) throws InterruptedException {
      Deque<Integer> perms = this.threadPerms.get();
      if (!perms.isEmpty()) {
         if (perms.contains(Integer.MAX_VALUE)) {
            perms.push(0);
            return true;
         } else {
            throw new LockUpgradeNotSupportedException(this);
         }
      } else if (this.semaphore.tryAcquire(Integer.MAX_VALUE, time, unit)) {
         perms.push(Integer.MAX_VALUE);
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected void doUnlock() {
      Deque<Integer> steps = this.threadPerms.get();
      if (steps.isEmpty()) {
         throw new IllegalStateException("Wrong API usage: unlock without lock");
      }

      int step = steps.pop();
      if (step > 0) {
         this.semaphore.release(step);
      }
   }

   public interface AdaptedSemaphore {
      boolean tryAcquire(int var1, long var2, TimeUnit var4) throws InterruptedException;

      void release(int var1);
   }
}
