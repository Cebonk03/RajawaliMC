// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Date;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.protocol.SentryTransaction;
import java.util.List;
import io.sentry.protocol.User;
import io.sentry.protocol.SentryId;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public interface IHub
{
    boolean isEnabled();
    
    @NotNull
    SentryId captureEvent(@NotNull final SentryEvent p0, @Nullable final Object p1);
    
    @NotNull
    default SentryId captureEvent(@NotNull final SentryEvent event) {
        return this.captureEvent(event, null);
    }
    
    @NotNull
    default SentryId captureMessage(@NotNull final String message) {
        return this.captureMessage(message, SentryLevel.INFO);
    }
    
    @NotNull
    SentryId captureMessage(@NotNull final String p0, @NotNull final SentryLevel p1);
    
    @NotNull
    SentryId captureEnvelope(@NotNull final SentryEnvelope p0, @Nullable final Object p1);
    
    @NotNull
    default SentryId captureEnvelope(@NotNull final SentryEnvelope envelope) {
        return this.captureEnvelope(envelope, null);
    }
    
    @NotNull
    SentryId captureException(@NotNull final Throwable p0, @Nullable final Object p1);
    
    @NotNull
    default SentryId captureException(@NotNull final Throwable throwable) {
        return this.captureException(throwable, null);
    }
    
    void captureUserFeedback(@NotNull final UserFeedback p0);
    
    void startSession();
    
    void endSession();
    
    void close();
    
    void addBreadcrumb(@NotNull final Breadcrumb p0, @Nullable final Object p1);
    
    default void addBreadcrumb(@NotNull final Breadcrumb breadcrumb) {
        this.addBreadcrumb(breadcrumb, null);
    }
    
    default void addBreadcrumb(@NotNull final String message) {
        this.addBreadcrumb(new Breadcrumb(message));
    }
    
    default void addBreadcrumb(@NotNull final String message, @NotNull final String category) {
        final Breadcrumb breadcrumb = new Breadcrumb(message);
        breadcrumb.setCategory(category);
        this.addBreadcrumb(breadcrumb);
    }
    
    void setLevel(@Nullable final SentryLevel p0);
    
    void setTransaction(@Nullable final String p0);
    
    void setUser(@Nullable final User p0);
    
    void setFingerprint(@NotNull final List<String> p0);
    
    void clearBreadcrumbs();
    
    void setTag(@NotNull final String p0, @NotNull final String p1);
    
    void removeTag(@NotNull final String p0);
    
    void setExtra(@NotNull final String p0, @NotNull final String p1);
    
    void removeExtra(@NotNull final String p0);
    
    @NotNull
    SentryId getLastEventId();
    
    void pushScope();
    
    void popScope();
    
    void withScope(@NotNull final ScopeCallback p0);
    
    void configureScope(@NotNull final ScopeCallback p0);
    
    void bindClient(@NotNull final ISentryClient p0);
    
    void flush(final long p0);
    
    @NotNull
    IHub clone();
    
    @ApiStatus.Internal
    @NotNull
    SentryId captureTransaction(@NotNull final SentryTransaction p0, @Nullable final TraceState p1, @Nullable final Object p2);
    
    @ApiStatus.Internal
    @NotNull
    default SentryId captureTransaction(@NotNull final SentryTransaction transaction, @Nullable final Object hint) {
        return this.captureTransaction(transaction, null, hint);
    }
    
    @ApiStatus.Internal
    @NotNull
    default SentryId captureTransaction(@NotNull final SentryTransaction transaction, @Nullable final TraceState traceState) {
        return this.captureTransaction(transaction, traceState, null);
    }
    
    @NotNull
    default ITransaction startTransaction(@NotNull final TransactionContext transactionContexts) {
        return this.startTransaction(transactionContexts, false);
    }
    
    @NotNull
    default ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, final boolean bindToScope) {
        return this.startTransaction(transactionContexts, null, bindToScope);
    }
    
    @NotNull
    default ITransaction startTransaction(@NotNull final String name, @NotNull final String operation, @Nullable final CustomSamplingContext customSamplingContext) {
        return this.startTransaction(name, operation, customSamplingContext, false);
    }
    
    @NotNull
    default ITransaction startTransaction(@NotNull final String name, @NotNull final String operation, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope) {
        return this.startTransaction(new TransactionContext(name, operation), customSamplingContext, bindToScope);
    }
    
    @NotNull
    default ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, @Nullable final CustomSamplingContext customSamplingContext) {
        return this.startTransaction(transactionContexts, customSamplingContext, false);
    }
    
    @NotNull
    ITransaction startTransaction(@NotNull final TransactionContext p0, @Nullable final CustomSamplingContext p1, final boolean p2);
    
    @ApiStatus.Internal
    @NotNull
    ITransaction startTransaction(@NotNull final TransactionContext p0, @Nullable final CustomSamplingContext p1, final boolean p2, @Nullable final Date p3);
    
    @ApiStatus.Internal
    @NotNull
    ITransaction startTransaction(@NotNull final TransactionContext p0, @Nullable final CustomSamplingContext p1, final boolean p2, @Nullable final Date p3, final boolean p4, @Nullable final TransactionFinishedCallback p5);
    
    @NotNull
    default ITransaction startTransaction(@NotNull final String name, @NotNull final String operation) {
        return this.startTransaction(name, operation, null);
    }
    
    @ApiStatus.Internal
    @NotNull
    default ITransaction startTransaction(@NotNull final String name, @NotNull final String operation, @Nullable final Date startTimestamp, final boolean waitForChildren, @Nullable final TransactionFinishedCallback transactionFinishedCallback) {
        return this.startTransaction(new TransactionContext(name, operation), null, false, startTimestamp, waitForChildren, transactionFinishedCallback);
    }
    
    @NotNull
    default ITransaction startTransaction(@NotNull final String name, @NotNull final String operation, final boolean bindToScope) {
        return this.startTransaction(name, operation, null, bindToScope);
    }
    
    @Nullable
    SentryTraceHeader traceHeaders();
    
    @ApiStatus.Internal
    void setSpanContext(@NotNull final Throwable p0, @NotNull final ISpan p1, @NotNull final String p2);
    
    @Nullable
    ISpan getSpan();
    
    @NotNull
    SentryOptions getOptions();
    
    @Nullable
    Boolean isCrashedLastRun();
}
