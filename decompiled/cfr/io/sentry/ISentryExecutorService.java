/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import java.util.concurrent.Future;
import org.jetbrains.annotations.NotNull;

interface ISentryExecutorService {
    @NotNull
    public Future<?> submit(@NotNull Runnable var1);

    public void close(long var1);
}

