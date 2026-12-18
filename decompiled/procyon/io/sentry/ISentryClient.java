// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.ApiStatus;
import io.sentry.protocol.SentryTransaction;
import io.sentry.protocol.Message;
import io.sentry.protocol.SentryId;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface ISentryClient
{
    boolean isEnabled();
    
    @NotNull
    SentryId captureEvent(@NotNull final SentryEvent p0, @Nullable final Scope p1, @Nullable final Object p2);
    
    void close();
    
    void flush(final long p0);
    
    @NotNull
    default SentryId captureEvent(@NotNull final SentryEvent event) {
        return this.captureEvent(event, null, null);
    }
    
    @NotNull
    default SentryId captureEvent(@NotNull final SentryEvent event, @Nullable final Scope scope) {
        return this.captureEvent(event, scope, null);
    }
    
    @NotNull
    default SentryId captureEvent(@NotNull final SentryEvent event, @Nullable final Object hint) {
        return this.captureEvent(event, null, hint);
    }
    
    @NotNull
    default SentryId captureMessage(@NotNull final String message, @NotNull final SentryLevel level, @Nullable final Scope scope) {
        final SentryEvent event = new SentryEvent();
        final Message sentryMessage = new Message();
        sentryMessage.setFormatted(message);
        event.setMessage(sentryMessage);
        event.setLevel(level);
        return this.captureEvent(event, scope);
    }
    
    @NotNull
    default SentryId captureMessage(@NotNull final String message, @NotNull final SentryLevel level) {
        return this.captureMessage(message, level, null);
    }
    
    @NotNull
    default SentryId captureException(@NotNull final Throwable throwable) {
        return this.captureException(throwable, null, null);
    }
    
    @NotNull
    default SentryId captureException(@NotNull final Throwable throwable, @Nullable final Scope scope, @Nullable final Object hint) {
        final SentryEvent event = new SentryEvent(throwable);
        return this.captureEvent(event, scope, hint);
    }
    
    @NotNull
    default SentryId captureException(@NotNull final Throwable throwable, @Nullable final Object hint) {
        return this.captureException(throwable, null, hint);
    }
    
    @NotNull
    default SentryId captureException(@NotNull final Throwable throwable, @Nullable final Scope scope) {
        return this.captureException(throwable, scope, null);
    }
    
    void captureUserFeedback(@NotNull final UserFeedback p0);
    
    void captureSession(@NotNull final Session p0, @Nullable final Object p1);
    
    default void captureSession(@NotNull final Session session) {
        this.captureSession(session, null);
    }
    
    @Nullable
    SentryId captureEnvelope(@NotNull final SentryEnvelope p0, @Nullable final Object p1);
    
    @Nullable
    default SentryId captureEnvelope(@NotNull final SentryEnvelope envelope) {
        return this.captureEnvelope(envelope, null);
    }
    
    @NotNull
    default SentryId captureTransaction(@NotNull final SentryTransaction transaction, @Nullable final Scope scope, @Nullable final Object hint) {
        return this.captureTransaction(transaction, null, scope, hint);
    }
    
    @NotNull
    @ApiStatus.Experimental
    SentryId captureTransaction(@NotNull final SentryTransaction p0, @Nullable final TraceState p1, @Nullable final Scope p2, @Nullable final Object p3);
    
    @ApiStatus.Experimental
    @NotNull
    default SentryId captureTransaction(@NotNull final SentryTransaction transaction, @Nullable final TraceState traceState) {
        return this.captureTransaction(transaction, traceState, null, null);
    }
    
    @NotNull
    default SentryId captureTransaction(@NotNull final SentryTransaction transaction) {
        return this.captureTransaction(transaction, null, null, null);
    }
}
