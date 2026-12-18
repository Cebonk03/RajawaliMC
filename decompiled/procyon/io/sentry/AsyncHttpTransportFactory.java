// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.transport.AsyncHttpTransport;
import io.sentry.transport.RateLimiter;
import io.sentry.util.Objects;
import io.sentry.transport.ITransport;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class AsyncHttpTransportFactory implements ITransportFactory
{
    @NotNull
    @Override
    public ITransport create(@NotNull final SentryOptions options, @NotNull final RequestDetails requestDetails) {
        Objects.requireNonNull(options, "options is required");
        Objects.requireNonNull(requestDetails, "requestDetails is required");
        return new AsyncHttpTransport(options, new RateLimiter(options.getLogger()), options.getTransportGate(), requestDetails);
    }
}
