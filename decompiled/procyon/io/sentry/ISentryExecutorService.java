// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.concurrent.Future;
import org.jetbrains.annotations.NotNull;

interface ISentryExecutorService
{
    @NotNull
    Future<?> submit(@NotNull final Runnable p0);
    
    void close(final long p0);
}
