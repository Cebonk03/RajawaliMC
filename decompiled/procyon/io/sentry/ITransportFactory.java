// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.transport.ITransport;
import org.jetbrains.annotations.NotNull;

public interface ITransportFactory
{
    @NotNull
    ITransport create(@NotNull final SentryOptions p0, @NotNull final RequestDetails p1);
}
