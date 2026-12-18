package com.universeprojects.util.thread.executor;

import com.universeprojects.util.collection.queue.ObjectArrayFIFOQueue;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.lang.invoke.MethodHandles.Lookup;
import java.util.concurrent.locks.LockSupport;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Util;

public final class AsyncExecutor implements Runnable {
   private static final VarHandle PARKED_HANDLE;
   private final ObjectArrayFIFOQueue<Runnable> taskQueue = new ObjectArrayFIFOQueue<>();
   private volatile boolean parked = false;
   private final Thread workerThread;
   private volatile boolean shutdown = false;

   public static boolean shouldResync() {
      return Thread.currentThread() instanceof AsyncExecutor.AsyncThread;
   }

   public AsyncExecutor(String threadName) {
      this.workerThread = new AsyncExecutor.AsyncThread(this, threadName);
      this.workerThread.setPriority(4);
      this.workerThread.setDaemon(false);
      this.workerThread.setUncaughtExceptionHandler(Util::onThreadException);
   }

   public void start() {
      this.workerThread.start();
   }

   public void shutdown() {
      if (this.workerThread.isAlive()) {
         try {
            this.join(3000L);
         } catch (InterruptedException var2) {
         }
      }
   }

   public void join(long millis) throws InterruptedException {
      this.shutdown = true;
      synchronized (this.taskQueue) {
         this.taskQueue.clear();
      }

      LockSupport.unpark(this.workerThread);
      this.workerThread.join(millis);
   }

   public void submit(Runnable task) {
      synchronized (this.taskQueue) {
         this.taskQueue.enqueue(task);
         if ((boolean)PARKED_HANDLE.get((AsyncExecutor)this)) {
            LockSupport.unpark(this.workerThread);
         }
      }
   }

   @Override
   public void run() {
      while (this.hasMoreTasks()) {
         try {
            Runnable task;
            synchronized (this.taskQueue) {
               task = this.taskQueue.dequeue();
            }

            if (task != null) {
               task.run();
            } else {
               synchronized (this.taskQueue) {
                  if (!this.taskQueue.isEmpty()) {
                     continue;
                  }

                  PARKED_HANDLE.setVolatile((AsyncExecutor)this, (boolean)true);
               }

               if (this.hasMoreTasks()) {
                  LockSupport.park();
               }

               PARKED_HANDLE.setVolatile((AsyncExecutor)this, (boolean)false);
            }
         } catch (Exception ex) {
            MinecraftServer.LOGGER.error("Failed to execute async job for thread {}", this.workerThread.getName(), ex);
         }
      }
   }

   private boolean hasMoreTasks() {
      synchronized (this.taskQueue) {
         return !this.shutdown || !this.taskQueue.isEmpty();
      }
   }

   static {
      try {
         Lookup lookup = MethodHandles.lookup();
         PARKED_HANDLE = lookup.findVarHandle(AsyncExecutor.class, "parked", boolean.class);
      } catch (ReflectiveOperationException e) {
         throw new ExceptionInInitializerError(e);
      }
   }

   public static final class AsyncThread extends Thread {
      public AsyncThread(Runnable task, String threadName) {
         super(task, threadName);
      }
   }
}
