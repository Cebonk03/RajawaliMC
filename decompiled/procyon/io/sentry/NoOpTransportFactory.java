// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.transport.NoOpTransport;
import io.sentry.transport.ITransport;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class NoOpTransportFactory implements ITransportFactory
{
    private static final NoOpTransportFactory instance;
    
    public static NoOpTransportFactory getInstance() {
        return NoOpTransportFactory.instance;
    }
    
    private NoOpTransportFactory() {
    }
    
    @NotNull
    @Override
    public ITransport create(@NotNull final SentryOptions options, @NotNull final RequestDetails requestDetails) {
        return NoOpTransport.getInstance();
    }
    
    static {
        instance = new NoOpTransportFactory();
    }
}
