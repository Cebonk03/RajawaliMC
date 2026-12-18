package io.sentry;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.TestOnly;

final class SentryExecutorService implements ISentryExecutorService {
   @NotNull
   private final ExecutorService executorService;

   @TestOnly
   SentryExecutorService(@NotNull ExecutorService executorService) {
      this.executorService = executorService;
   }

   SentryExecutorService() {
      this(Executors.newSingleThreadExecutor());
   }

   @NotNull
   @Override
   public Future<?> submit(@NotNull Runnable runnable) {
      return this.executorService.submit(runnable);
   }

   @Override
   public void close(long timeoutMillis) {
      synchronized (this.executorService) {
         if (!this.executorService.isShutdown()) {
            this.executorService.shutdown();

            try {
               if (!this.executorService.awaitTermination(timeoutMillis, TimeUnit.MILLISECONDS)) {
                  this.executorService.shutdownNow();
               }
            } catch (InterruptedException e) {
               this.executorService.shutdownNow();
               Thread.currentThread().interrupt();
            }
         }
      }
   }
}
