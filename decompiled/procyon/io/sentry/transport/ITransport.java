// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.transport;

import java.io.IOException;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.sentry.SentryEnvelope;
import java.io.Closeable;

public interface ITransport extends Closeable
{
    void send(@NotNull final SentryEnvelope p0, @Nullable final Object p1) throws IOException;
    
    default void send(@NotNull final SentryEnvelope envelope) throws IOException {
        this.send(envelope, null);
    }
    
    void flush(final long p0);
}
