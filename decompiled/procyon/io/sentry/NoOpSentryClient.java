// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import io.sentry.protocol.SentryTransaction;
import io.sentry.protocol.SentryId;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

final class NoOpSentryClient implements ISentryClient
{
    private static final NoOpSentryClient instance;
    
    private NoOpSentryClient() {
    }
    
    public static NoOpSentryClient getInstance() {
        return NoOpSentryClient.instance;
    }
    
    @Override
    public boolean isEnabled() {
        return false;
    }
    
    @NotNull
    @Override
    public SentryId captureEvent(@NotNull final SentryEvent event, @Nullable final Scope scope, @Nullable final Object hint) {
        return SentryId.EMPTY_ID;
    }
    
    @Override
    public void close() {
    }
    
    @Override
    public void flush(final long timeoutMillis) {
    }
    
    @Override
    public void captureUserFeedback(@NotNull final UserFeedback userFeedback) {
    }
    
    @Override
    public void captureSession(@NotNull final Session session, @Nullable final Object hint) {
    }
    
    @Override
    public SentryId captureEnvelope(@NotNull final SentryEnvelope envelope, @Nullable final Object hint) {
        return SentryId.EMPTY_ID;
    }
    
    @NotNull
    @Override
    public SentryId captureTransaction(@NotNull final SentryTransaction transaction, @Nullable final TraceState traceState, @Nullable final Scope scope, @Nullable final Object hint) {
        return SentryId.EMPTY_ID;
    }
    
    static {
        instance = new NoOpSentryClient();
    }
}
