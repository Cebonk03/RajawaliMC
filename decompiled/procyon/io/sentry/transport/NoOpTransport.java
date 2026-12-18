// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.transport;

import java.io.IOException;
import org.jetbrains.annotations.Nullable;
import io.sentry.SentryEnvelope;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class NoOpTransport implements ITransport
{
    private static final NoOpTransport instance;
    
    @NotNull
    public static NoOpTransport getInstance() {
        return NoOpTransport.instance;
    }
    
    private NoOpTransport() {
    }
    
    @Override
    public void send(@NotNull final SentryEnvelope envelope, @Nullable final Object hint) throws IOException {
    }
    
    @Override
    public void flush(final long timeoutMillis) {
    }
    
    @Override
    public void close() throws IOException {
    }
    
    static {
        instance = new NoOpTransport();
    }
}
