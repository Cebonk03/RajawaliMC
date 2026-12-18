/*
 * Decompiled with CFR 0.152.
 */
package io.sentry;

import io.sentry.Breadcrumb;
import io.sentry.CustomSamplingContext;
import io.sentry.ISentryClient;
import io.sentry.ISpan;
import io.sentry.ITransaction;
import io.sentry.ScopeCallback;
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

public interface IHub {
    public boolean isEnabled();

    @NotNull
    public SentryId captureEvent(@NotNull SentryEvent var1, @Nullable Object var2);

    @NotNull
    default public SentryId captureEvent(@NotNull SentryEvent event) {
        return this.captureEvent(event, null);
    }

    @NotNull
    default public SentryId captureMessage(@NotNull String message) {
        return this.captureMessage(message, SentryLevel.INFO);
    }

    @NotNull
    public SentryId captureMessage(@NotNull String var1, @NotNull SentryLevel var2);

    @NotNull
    public SentryId captureEnvelope(@NotNull SentryEnvelope var1, @Nullable Object var2);

    @NotNull
    default public SentryId captureEnvelope(@NotNull SentryEnvelope envelope) {
        return this.captureEnvelope(envelope, null);
    }

    @NotNull
    public SentryId captureException(@NotNull Throwable var1, @Nullable Object var2);

    @NotNull
    default public SentryId captureException(@NotNull Throwable throwable) {
        return this.captureException(throwable, null);
    }

    public void captureUserFeedback(@NotNull UserFeedback var1);

    public void startSession();

    public void endSession();

    public void close();

    public void addBreadcrumb(@NotNull Breadcrumb var1, @Nullable Object var2);

    default public void addBreadcrumb(@NotNull Breadcrumb breadcrumb) {
        this.addBreadcrumb(breadcrumb, null);
    }

    default public void addBreadcrumb(@NotNull String message) {
        this.addBreadcrumb(new Breadcrumb(message));
    }

    default public void addBreadcrumb(@NotNull String message, @NotNull String category) {
        Breadcrumb breadcrumb = new Breadcrumb(message);
        breadcrumb.setCategory(category);
        this.addBreadcrumb(breadcrumb);
    }

    public void setLevel(@Nullable SentryLevel var1);

    public void setTransaction(@Nullable String var1);

    public void setUser(@Nullable User var1);

    public void setFingerprint(@NotNull List<String> var1);

    public void clearBreadcrumbs();

    public void setTag(@NotNull String var1, @NotNull String var2);

    public void removeTag(@NotNull String var1);

    public void setExtra(@NotNull String var1, @NotNull String var2);

    public void removeExtra(@NotNull String var1);

    @NotNull
    public SentryId getLastEventId();

    public void pushScope();

    public void popScope();

    public void withScope(@NotNull ScopeCallback var1);

    public void configureScope(@NotNull ScopeCallback var1);

    public void bindClient(@NotNull ISentryClient var1);

    public void flush(long var1);

    @NotNull
    public IHub clone();

    @ApiStatus.Internal
    @NotNull
    public SentryId captureTransaction(@NotNull SentryTransaction var1, @Nullable TraceState var2, @Nullable Object var3);

    @ApiStatus.Internal
    @NotNull
    default public SentryId captureTransaction(@NotNull SentryTransaction transaction, @Nullable Object hint) {
        return this.captureTransaction(transaction, null, hint);
    }

    @ApiStatus.Internal
    @NotNull
    default public SentryId captureTransaction(@NotNull SentryTransaction transaction, @Nullable TraceState traceState) {
        return this.captureTransaction(transaction, traceState, null);
    }

    @NotNull
    default public ITransaction startTransaction(@NotNull TransactionContext transactionContexts) {
        return this.startTransaction(transactionContexts, false);
    }

    @NotNull
    default public ITransaction startTransaction(@NotNull TransactionContext transactionContexts, boolean bindToScope) {
        return this.startTransaction(transactionContexts, null, bindToScope);
    }

    @NotNull
    default public ITransaction startTransaction(@NotNull String name, @NotNull String operation, @Nullable CustomSamplingContext customSamplingContext) {
        return this.startTransaction(name, operation, customSamplingContext, false);
    }

    @NotNull
    default public ITransaction startTransaction(@NotNull String name, @NotNull String operation, @Nullable CustomSamplingContext customSamplingContext, boolean bindToScope) {
        return this.startTransaction(new TransactionContext(name, operation), customSamplingContext, bindToScope);
    }

    @NotNull
    default public ITransaction startTransaction(@NotNull TransactionContext transactionContexts, @Nullable CustomSamplingContext customSamplingContext) {
        return this.startTransaction(transactionContexts, customSamplingContext, false);
    }

    @NotNull
    public ITransaction startTransaction(@NotNull TransactionContext var1, @Nullable CustomSamplingContext var2, boolean var3);

    @ApiStatus.Internal
    @NotNull
    public ITransaction startTransaction(@NotNull TransactionContext var1, @Nullable CustomSamplingContext var2, boolean var3, @Nullable Date var4);

    @ApiStatus.Internal
    @NotNull
    public ITransaction startTransaction(@NotNull TransactionContext var1, @Nullable CustomSamplingContext var2, boolean var3, @Nullable Date var4, boolean var5, @Nullable TransactionFinishedCallback var6);

    @NotNull
    default public ITransaction startTransaction(@NotNull String name, @NotNull String operation) {
        return this.startTransaction(name, operation, null);
    }

    @ApiStatus.Internal
    @NotNull
    default public ITransaction startTransaction(@NotNull String name, @NotNull String operation, @Nullable Date startTimestamp, boolean waitForChildren, @Nullable TransactionFinishedCallback transactionFinishedCallback) {
        return this.startTransaction(new TransactionContext(name, operation), null, false, startTimestamp, waitForChildren, transactionFinishedCallback);
    }

    @NotNull
    default public ITransaction startTransaction(@NotNull String name, @NotNull String operation, boolean bindToScope) {
        return this.startTransaction(name, operation, null, bindToScope);
    }

    @Nullable
    public SentryTraceHeader traceHeaders();

    @ApiStatus.Internal
    public void setSpanContext(@NotNull Throwable var1, @NotNull ISpan var2, @NotNull String var3);

    @Nullable
    public ISpan getSpan();

    @NotNull
    public SentryOptions getOptions();

    @Nullable
    public Boolean isCrashedLastRun();
}

