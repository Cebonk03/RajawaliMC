// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.cache;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.sentry.SentryEnvelope;

public interface IEnvelopeCache extends Iterable<SentryEnvelope>
{
    void store(@NotNull final SentryEnvelope p0, @Nullable final Object p1);
    
    default void store(@NotNull final SentryEnvelope envelope) {
        this.store(envelope, null);
    }
    
    void discard(@NotNull final SentryEnvelope p0);
}
