// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.protocol.SentryTransaction;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface EventProcessor
{
    @Nullable
    default SentryEvent process(@NotNull final SentryEvent event, @Nullable final Object hint) {
        return event;
    }
    
    @Nullable
    default SentryTransaction process(@NotNull final SentryTransaction transaction, @Nullable final Object hint) {
        return transaction;
    }
}
