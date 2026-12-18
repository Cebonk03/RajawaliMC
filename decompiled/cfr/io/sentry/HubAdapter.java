/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.Breadcrumb;
import io.sentry.CustomSamplingContext;
import io.sentry.IHub;
import io.sentry.ISentryClient;
import io.sentry.ISpan;
import io.sentry.ITransaction;
import io.sentry.ScopeCallback;
import io.sentry.Sentry;
import io.sentry.SentryEnvelope;
import io.sentry.SentryEvent;
import io.sentry.SentryLevel;
import io.sentry.SentryOptions;
import io.sentry.SentryTraceHeader;
import io.sentry.TraceState;
import io.sentry.TransactionContext;
import io.sentry.TransactionFinishedCallback;
import io.sentry.UserFeedback;
import io.sentry.protocol.SentryId;
import io.sentry.protocol.SentryTransaction;
import io.sentry.protocol.User;
import java.util.Date;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class HubAdapter
implements IHub {
    private static final HubAdapter INSTANCE = new HubAdapter();
    private static transient /* synthetic */ String mRyvnhVyWb = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private HubAdapter() {
    }

    public static HubAdapter getInstance() {
        return INSTANCE;
    }

    @Override
    public boolean isEnabled() {
        return Sentry.isEnabled();
    }

    @Override
    @NotNull
    public SentryId captureEvent(@NotNull SentryEvent event, @Nullable Object hint) {
        return Sentry.captureEvent(event, hint);
    }

    @Override
    @NotNull
    public SentryId captureMessage(@NotNull String message, @NotNull SentryLevel level) {
        return Sentry.captureMessage(message, level);
    }

    @Override
    @ApiStatus.Internal
    @NotNull
    public SentryId captureEnvelope(@NotNull SentryEnvelope envelope, @Nullable Object hint) {
        return Sentry.getCurrentHub().captureEnvelope(envelope, hint);
    }

    @Override
    @NotNull
    public SentryId captureException(@NotNull Throwable throwable, @Nullable Object hint) {
        return Sentry.captureException(throwable, hint);
    }

    @Override
    public void captureUserFeedback(@NotNull UserFeedback userFeedback) {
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
    public void addBreadcrumb(@NotNull Breadcrumb breadcrumb, @Nullable Object hint) {
        Sentry.addBreadcrumb(breadcrumb, hint);
    }

    @Override
    public void setLevel(@Nullable SentryLevel level) {
        Sentry.setLevel(level);
    }

    @Override
    public void setTransaction(@Nullable String transaction) {
        Sentry.setTransaction(transaction);
    }

    @Override
    public void setUser(@Nullable User user) {
        Sentry.setUser(user);
    }

    @Override
    public void setFingerprint(@NotNull List<String> fingerprint) {
        Sentry.setFingerprint(fingerprint);
    }

    @Override
    public void clearBreadcrumbs() {
        Sentry.clearBreadcrumbs();
    }

    @Override
    public void setTag(@NotNull String key, @NotNull String value) {
        Sentry.setTag(key, value);
    }

    @Override
    public void removeTag(@NotNull String key) {
        Sentry.removeTag(key);
    }

    @Override
    public void setExtra(@NotNull String key, @NotNull String value) {
        Sentry.setExtra(key, value);
    }

    @Override
    public void removeExtra(@NotNull String key) {
        Sentry.removeExtra(key);
    }

    @Override
    @NotNull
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
    public void withScope(@NotNull ScopeCallback callback) {
        Sentry.withScope(callback);
    }

    @Override
    public void configureScope(@NotNull ScopeCallback callback) {
        Sentry.configureScope(callback);
    }

    @Override
    public void bindClient(@NotNull ISentryClient client) {
        Sentry.bindClient(client);
    }

    @Override
    public void flush(long timeoutMillis) {
        Sentry.flush(timeoutMillis);
    }

    @Override
    @NotNull
    public IHub clone() {
        return Sentry.getCurrentHub().clone();
    }

    @Override
    @NotNull
    public SentryId captureTransaction(@NotNull SentryTransaction transaction, @Nullable TraceState traceState, @Nullable Object hint) {
        return Sentry.getCurrentHub().captureTransaction(transaction, traceState, hint);
    }

    @Override
    @NotNull
    public ITransaction startTransaction(@NotNull TransactionContext transactionContexts) {
        return Sentry.startTransaction(transactionContexts);
    }

    @Override
    @NotNull
    public ITransaction startTransaction(@NotNull TransactionContext transactionContexts, @Nullable CustomSamplingContext customSamplingContext, boolean bindToScope) {
        return Sentry.startTransaction(transactionContexts, customSamplingContext, bindToScope);
    }

    @Override
    @ApiStatus.Internal
    @NotNull
    public ITransaction startTransaction(@NotNull TransactionContext transactionContexts, @Nullable CustomSamplingContext customSamplingContext, boolean bindToScope, @Nullable Date startTimestamp) {
        return Sentry.startTransaction(transactionContexts, customSamplingContext, bindToScope, startTimestamp);
    }

    @Override
    @ApiStatus.Internal
    @NotNull
    public ITransaction startTransaction(@NotNull TransactionContext transactionContexts, @Nullable CustomSamplingContext customSamplingContext, boolean bindToScope, @Nullable Date startTimestamp, boolean waitForChildren, @Nullable TransactionFinishedCallback transactionFinishedCallback) {
        return Sentry.startTransaction(transactionContexts, customSamplingContext, bindToScope, startTimestamp, waitForChildren, transactionFinishedCallback);
    }

    @Override
    @Nullable
    public SentryTraceHeader traceHeaders() {
        return Sentry.traceHeaders();
    }

    @Override
    public void setSpanContext(@NotNull Throwable throwable, @NotNull ISpan span, @NotNull String transactionName) {
        Sentry.getCurrentHub().setSpanContext(throwable, span, transactionName);
    }

    @Override
    @Nullable
    public ISpan getSpan() {
        return Sentry.getCurrentHub().getSpan();
    }

    @Override
    @NotNull
    public SentryOptions getOptions() {
        return Sentry.getCurrentHub().getOptions();
    }

    @Override
    @Nullable
    public Boolean isCrashedLastRun() {
        return Sentry.isCrashedLastRun();
    }
}

