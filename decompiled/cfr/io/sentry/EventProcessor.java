/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.SentryEvent;
import io.sentry.protocol.SentryTransaction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface EventProcessor {
    @Nullable
    default public SentryEvent process(@NotNull SentryEvent event, @Nullable Object hint) {
        return event;
    }

    @Nullable
    default public SentryTransaction process(@NotNull SentryTransaction transaction, @Nullable Object hint) {
        return transaction;
    }
}

