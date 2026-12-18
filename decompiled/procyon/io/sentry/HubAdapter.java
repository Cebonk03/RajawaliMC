// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Date;
import io.sentry.protocol.SentryTransaction;
import java.util.List;
import io.sentry.protocol.User;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.protocol.SentryId;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

public final class HubAdapter implements IHub
{
    private static final HubAdapter INSTANCE;
    
    private HubAdapter() {
    }
    
    public static HubAdapter getInstance() {
        return HubAdapter.INSTANCE;
    }
    
    @Override
    public boolean isEnabled() {
        return Sentry.isEnabled();
    }
    
    @NotNull
    @Override
    public SentryId captureEvent(@NotNull final SentryEvent event, @Nullable final Object hint) {
        return Sentry.captureEvent(event, hint);
    }
    
    @NotNull
    @Override
    public SentryId captureMessage(@NotNull final String message, @NotNull final SentryLevel level) {
        return Sentry.captureMessage(message, level);
    }
    
    @ApiStatus.Internal
    @NotNull
    @Override
    public SentryId captureEnvelope(@NotNull final SentryEnvelope envelope, @Nullable final Object hint) {
        return Sentry.getCurrentHub().captureEnvelope(envelope, hint);
    }
    
    @NotNull
    @Override
    public SentryId captureException(@NotNull final Throwable throwable, @Nullable final Object hint) {
        return Sentry.captureException(throwable, hint);
    }
    
    @Override
    public void captureUserFeedback(@NotNull final UserFeedback userFeedback) {
        Sentry.captureUserFeedback(userFeedback);
    }
    
    @Override
    public void startSession() {
        Sentry.startSession();
    }
    
    @Override
    public void endSession() {
        Sentry.endSession();
    }
    
    @Override
    public void close() {
        Sentry.close();
    }
    
    @Override
    public void addBreadcrumb(@NotNull final Breadcrumb breadcrumb, @Nullable final Object hint) {
        Sentry.addBreadcrumb(breadcrumb, hint);
    }
    
    @Override
    public void setLevel(@Nullable final SentryLevel level) {
        Sentry.setLevel(level);
    }
    
    @Override
    public void setTransaction(@Nullable final String transaction) {
        Sentry.setTransaction(transaction);
    }
    
    @Override
    public void setUser(@Nullable final User user) {
        Sentry.setUser(user);
    }
    
    @Override
    public void setFingerprint(@NotNull final List<String> fingerprint) {
        Sentry.setFingerprint(fingerprint);
    }
    
    @Override
    public void clearBreadcrumbs() {
        Sentry.clearBreadcrumbs();
    }
    
    @Override
    public void setTag(@NotNull final String key, @NotNull final String value) {
        Sentry.setTag(key, value);
    }
    
    @Override
    public void removeTag(@NotNull final String key) {
        Sentry.removeTag(key);
    }
    
    @Override
    public void setExtra(@NotNull final String key, @NotNull final String value) {
        Sentry.setExtra(key, value);
    }
    
    @Override
    public void removeExtra(@NotNull final String key) {
        Sentry.removeExtra(key);
    }
    
    @NotNull
    @Override
    public SentryId getLastEventId() {
        return Sentry.getLastEventId();
    }
    
    @Override
    public void pushScope() {
        Sentry.pushScope();
    }
    
    @Override
    public void popScope() {
        Sentry.popScope();
    }
    
    @Override
    public void withScope(@NotNull final ScopeCallback callback) {
        Sentry.withScope(callback);
    }
    
    @Override
    public void configureScope(@NotNull final ScopeCallback callback) {
        Sentry.configureScope(callback);
    }
    
    @Override
    public void bindClient(@NotNull final ISentryClient client) {
        Sentry.bindClient(client);
    }
    
    @Override
    public void flush(final long timeoutMillis) {
        Sentry.flush(timeoutMillis);
    }
    
    @NotNull
    @Override
    public IHub clone() {
        return Sentry.getCurrentHub().clone();
    }
    
    @NotNull
    @Override
    public SentryId captureTransaction(@NotNull final SentryTransaction transaction, @Nullable final TraceState traceState, @Nullable final Object hint) {
        return Sentry.getCurrentHub().captureTransaction(transaction, traceState, hint);
    }
    
    @NotNull
    @Override
    public ITransaction startTransaction(@NotNull final TransactionContext transactionContexts) {
        return Sentry.startTransaction(transactionContexts);
    }
    
    @NotNull
    @Override
    public ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope) {
        return Sentry.startTransaction(transactionContexts, customSamplingContext, bindToScope);
    }
    
    @ApiStatus.Internal
    @NotNull
    @Override
    public ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope, @Nullable final Date startTimestamp) {
        return Sentry.startTransaction(transactionContexts, customSamplingContext, bindToScope, startTimestamp);
    }
    
    @ApiStatus.Internal
    @NotNull
    @Override
    public ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope, @Nullable final Date startTimestamp, final boolean waitForChildren, @Nullable final TransactionFinishedCallback transactionFinishedCallback) {
        return Sentry.startTransaction(transactionContexts, customSamplingContext, bindToScope, startTimestamp, waitForChildren, transactionFinishedCallback);
    }
    
    @Nullable
    @Override
    public SentryTraceHeader traceHeaders() {
        return Sentry.traceHeaders();
    }
    
    @Override
    public void setSpanContext(@NotNull final Throwable throwable, @NotNull final ISpan span, @NotNull final String transactionName) {
        Sentry.getCurrentHub().setSpanContext(throwable, span, transactionName);
    }
    
    @Nullable
    @Override
    public ISpan getSpan() {
        return Sentry.getCurrentHub().getSpan();
    }
    
    @NotNull
    @Override
    public SentryOptions getOptions() {
        return Sentry.getCurrentHub().getOptions();
    }
    
    @Nullable
    @Override
    public Boolean isCrashedLastRun() {
        return Sentry.isCrashedLastRun();
    }
    
    static {
        INSTANCE = new HubAdapter();
    }
}
