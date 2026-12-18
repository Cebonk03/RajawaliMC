/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.ISentryExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import org.jetbrains.annotations.NotNull;

final class NoOpSentryExecutorService
implements ISentryExecutorService {
    private static final NoOpSentryExecutorService instance = new NoOpSentryExecutorService();
    private static transient /* synthetic */ String NGYrYRtmYk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NoOpSentryExecutorService() {
    }

    @NotNull
    public static ISentryExecutorService getInstance() {
        return instance;
    }

    @Override
    @NotNull
    public Future<?> submit(@NotNull Runnable runnable) {
        return new FutureTask<Object>(() -> null);
    }

    @Override
    public void close(long timeoutMillis) {
    }
}

