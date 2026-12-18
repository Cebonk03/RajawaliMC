package org.eclipse.aether.named.support;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReadWriteLock;

public class ReadWriteLockNamedLock extends NamedLockSupport {
   private final ThreadLocal<Deque<ReadWriteLockNamedLock.Step>> threadSteps = ThreadLocal.withInitial(ArrayDeque::new);
   private final ReadWriteLock readWriteLock;

   public ReadWriteLockNamedLock(String name, NamedLockFactorySupport factory, ReadWriteLock readWriteLock) {
      super(name, factory);
      this.readWriteLock = readWriteLock;
   }

   @Override
   protected boolean doLockShared(long time, TimeUnit unit) throws InterruptedException {
      Deque<ReadWriteLockNamedLock.Step> steps = this.threadSteps.get();
      if (this.readWriteLock.readLock().tryLock(time, unit)) {
         steps.push(ReadWriteLockNamedLock.Step.SHARED);
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected boolean doLockExclusively(long time, TimeUnit unit) throws InterruptedException {
      Deque<ReadWriteLockNamedLock.Step> steps = this.threadSteps.get();
      if (!steps.isEmpty() && !steps.contains(ReadWriteLockNamedLock.Step.EXCLUSIVE)) {
         throw new LockUpgradeNotSupportedException(this);
      } else if (this.readWriteLock.writeLock().tryLock(time, unit)) {
         steps.push(ReadWriteLockNamedLock.Step.EXCLUSIVE);
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected void doUnlock() {
      Deque<ReadWriteLockNamedLock.Step> steps = this.threadSteps.get();
      if (steps.isEmpty()) {
         throw new IllegalStateException("Wrong API usage: unlock without lock");
      }

      ReadWriteLockNamedLock.Step step = steps.pop();
      if (ReadWriteLockNamedLock.Step.SHARED == step) {
         this.readWriteLock.readLock().unlock();
      } else if (ReadWriteLockNamedLock.Step.EXCLUSIVE == step) {
         this.readWriteLock.writeLock().unlock();
      }
   }

   private enum Step {
      SHARED,
      EXCLUSIVE;
   }
}
