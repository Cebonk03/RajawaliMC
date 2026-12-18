// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Date;
import io.sentry.protocol.SentryTransaction;
import java.util.List;
import io.sentry.protocol.User;
import io.sentry.protocol.SentryId;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public final class NoOpHub implements IHub
{
    private static final NoOpHub instance;
    @NotNull
    private final SentryOptions emptyOptions;
    
    private NoOpHub() {
        this.emptyOptions = SentryOptions.empty();
    }
    
    public static NoOpHub getInstance() {
        return NoOpHub.instance;
    }
    
    @Override
    public boolean isEnabled() {
        return false;
    }
    
    @NotNull
    @Override
    public SentryId captureEvent(@NotNull final SentryEvent event, @Nullable final Object hint) {
        return SentryId.EMPTY_ID;
    }
    
    @NotNull
    @Override
    public SentryId captureMessage(@NotNull final String message, @NotNull final SentryLevel level) {
        return SentryId.EMPTY_ID;
    }
    
    @NotNull
    @Override
    public SentryId captureEnvelope(@NotNull final SentryEnvelope envelope, @Nullable final Object hint) {
        return SentryId.EMPTY_ID;
    }
    
    @NotNull
    @Override
    public SentryId captureException(@NotNull final Throwable throwable, @Nullable final Object hint) {
        return SentryId.EMPTY_ID;
    }
    
    @Override
    public void captureUserFeedback(@NotNull final UserFeedback userFeedback) {
    }
    
    @Override
    public void startSession() {
    }
    
    @Override
    public void endSession() {
    }
    
    @Override
    public void close() {
    }
    
    @Override
    public void addBreadcrumb(@NotNull final Breadcrumb breadcrumb, @Nullable final Object hint) {
    }
    
    @Override
    public void setLevel(@Nullable final SentryLevel level) {
    }
    
    @Override
    public void setTransaction(@Nullable final String transaction) {
    }
    
    @Override
    public void setUser(@Nullable final User user) {
    }
    
    @Override
    public void setFingerprint(@NotNull final List<String> fingerprint) {
    }
    
    @Override
    public void clearBreadcrumbs() {
    }
    
    @Override
    public void setTag(@NotNull final String key, @NotNull final String value) {
    }
    
    @Override
    public void removeTag(@NotNull final String key) {
    }
    
    @Override
    public void setExtra(@NotNull final String key, @NotNull final String value) {
    }
    
    @Override
    public void removeExtra(@NotNull final String key) {
    }
    
    @NotNull
    @Override
    public SentryId getLastEventId() {
        return SentryId.EMPTY_ID;
    }
    
    @Override
    public void pushScope() {
    }
    
    @Override
    public void popScope() {
    }
    
    @Override
    public void withScope(@NotNull final ScopeCallback callback) {
    }
    
    @Override
    public void configureScope(@NotNull final ScopeCallback callback) {
    }
    
    @Override
    public void bindClient(@NotNull final ISentryClient client) {
    }
    
    @Override
    public void flush(final long timeoutMillis) {
    }
    
    @NotNull
    @Override
    public IHub clone() {
        return NoOpHub.instance;
    }
    
    @NotNull
    @Override
    public SentryId captureTransaction(@NotNull final SentryTransaction transaction, @Nullable final TraceState traceState, @Nullable final Object hint) {
        return SentryId.EMPTY_ID;
    }
    
    @NotNull
    @Override
    public ITransaction startTransaction(@NotNull final TransactionContext transactionContexts) {
        return NoOpTransaction.getInstance();
    }
    
    @NotNull
    @Override
    public ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope) {
        return NoOpTransaction.getInstance();
    }
    
    @NotNull
    @Override
    public ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope, @Nullable final Date startTimestamp) {
        return NoOpTransaction.getInstance();
    }
    
    @NotNull
    @Override
    public ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope, @Nullable final Date startTimestamp, final boolean waitForChildren, @Nullable final TransactionFinishedCallback transactionFinishedCallback) {
        return NoOpTransaction.getInstance();
    }
    
    @NotNull
    @Override
    public SentryTraceHeader traceHeaders() {
        return new SentryTraceHeader(SentryId.EMPTY_ID, SpanId.EMPTY_ID, true);
    }
    
    @Override
    public void setSpanContext(@NotNull final Throwable throwable, @NotNull final ISpan spanContext, @NotNull final String transactionName) {
    }
    
    @Nullable
    @Override
    public ISpan getSpan() {
        return null;
    }
    
    @NotNull
    @Override
    public SentryOptions getOptions() {
        return this.emptyOptions;
    }
    
    @Nullable
    @Override
    public Boolean isCrashedLastRun() {
        return null;
    }
    
    static {
        instance = new NoOpHub();
    }
}
