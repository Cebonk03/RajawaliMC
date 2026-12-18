// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.concurrent.FutureTask;
import java.util.concurrent.Future;
import org.jetbrains.annotations.NotNull;

final class NoOpSentryExecutorService implements ISentryExecutorService
{
    private static final NoOpSentryExecutorService instance;
    
    private NoOpSentryExecutorService() {
    }
    
    @NotNull
    public static ISentryExecutorService getInstance() {
        return NoOpSentryExecutorService.instance;
    }
    
    @NotNull
    @Override
    public Future<?> submit(@NotNull final Runnable runnable) {
        return new FutureTask<Object>(() -> null);
    }
    
    @Override
    public void close(final long timeoutMillis) {
    }
    
    static {
        instance = new NoOpSentryExecutorService();
    }
}
