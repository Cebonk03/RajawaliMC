package io.sentry;

import io.sentry.protocol.SentryId;
import io.sentry.protocol.SentryTransaction;
import io.sentry.protocol.User;
import java.util.Date;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class HubAdapter implements IHub {
   private static final HubAdapter INSTANCE = new HubAdapter();

   private HubAdapter() {
   }

   public static HubAdapter getInstance() {
      return INSTANCE;
   }

   @Override
   public boolean isEnabled() {
      return Sentry.isEnabled();
   }

   @NotNull
   @Override
   public SentryId captureEvent(@NotNull SentryEvent event, @Nullable Object hint) {
      return Sentry.captureEvent(event, hint);
   }

   @NotNull
   @Override
   public SentryId captureMessage(@NotNull String message, @NotNull SentryLevel level) {
      return Sentry.captureMessage(message, level);
   }

   @Internal
   @NotNull
   @Override
   public SentryId captureEnvelope(@NotNull SentryEnvelope envelope, @Nullable Object hint) {
      return Sentry.getCurrentHub().captureEnvelope(envelope, hint);
   }

   @NotNull
   @Override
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

   @NotNull
   @Override
   public IHub clone() {
      return Sentry.getCurrentHub().clone();
   }

   @NotNull
   @Override
   public SentryId captureTransaction(@NotNull SentryTransaction transaction, @Nullable TraceState traceState, @Nullable Object hint) {
      return Sentry.getCurrentHub().captureTransaction(transaction, traceState, hint);
   }

   @NotNull
   @Override
   public ITransaction startTransaction(@NotNull TransactionContext transactionContexts) {
      return Sentry.startTransaction(transactionContexts);
   }

   @NotNull
   @Override
   public ITransaction startTransaction(
      @NotNull TransactionContext transactionContexts, @Nullable CustomSamplingContext customSamplingContext, boolean bindToScope
   ) {
      return Sentry.startTransaction(transactionContexts, customSamplingContext, bindToScope);
   }

   @Internal
   @NotNull
   @Override
   public ITransaction startTransaction(
      @NotNull TransactionContext transactionContexts,
      @Nullable CustomSamplingContext customSamplingContext,
      boolean bindToScope,
      @Nullable Date startTimestamp
   ) {
      return Sentry.startTransaction(transactionContexts, customSamplingContext, bindToScope, startTimestamp);
   }

   @Internal
   @NotNull
   @Override
   public ITransaction startTransaction(
      @NotNull TransactionContext transactionContexts,
      @Nullable CustomSamplingContext customSamplingContext,
      boolean bindToScope,
      @Nullable Date startTimestamp,
      boolean waitForChildren,
      @Nullable TransactionFinishedCallback transactionFinishedCallback
   ) {
      return Sentry.startTransaction(transactionContexts, customSamplingContext, bindToScope, startTimestamp, waitForChildren, transactionFinishedCallback);
   }

   @Nullable
   @Override
   public SentryTraceHeader traceHeaders() {
      return Sentry.traceHeaders();
   }

   @Override
   public void setSpanContext(@NotNull Throwable throwable, @NotNull ISpan span, @NotNull String transactionName) {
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
}
