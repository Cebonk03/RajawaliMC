// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.Future;
import java.util.concurrent.Executors;
import org.jetbrains.annotations.TestOnly;
import org.jetbrains.annotations.NotNull;
import java.util.concurrent.ExecutorService;

final class SentryExecutorService implements ISentryExecutorService
{
    @NotNull
    private final ExecutorService executorService;
    
    @TestOnly
    SentryExecutorService(@NotNull final ExecutorService executorService) {
        this.executorService = executorService;
    }
    
    SentryExecutorService() {
        this(Executors.newSingleThreadExecutor());
    }
    
    @NotNull
    @Override
    public Future<?> submit(@NotNull final Runnable runnable) {
        return this.executorService.submit(runnable);
    }
    
    @Override
    public void close(final long timeoutMillis) {
        synchronized (this.executorService) {
            if (!this.executorService.isShutdown()) {
                this.executorService.shutdown();
                try {
                    if (!this.executorService.awaitTermination(timeoutMillis, TimeUnit.MILLISECONDS)) {
                        this.executorService.shutdownNow();
                    }
                }
                catch (final InterruptedException e) {
                    this.executorService.shutdownNow();
                    Thread.currentThread().interrupt();
                }
            }
        }
    }
}
