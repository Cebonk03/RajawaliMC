package io.sentry;

import io.sentry.protocol.SentryId;
import io.sentry.protocol.SentryTransaction;
import io.sentry.protocol.User;
import java.util.Date;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface IHub {
   boolean isEnabled();

   @NotNull
   SentryId captureEvent(@NotNull SentryEvent var1, @Nullable Object var2);

   @NotNull
   default SentryId captureEvent(@NotNull SentryEvent event) {
      return this.captureEvent(event, null);
   }

   @NotNull
   default SentryId captureMessage(@NotNull String message) {
      return this.captureMessage(message, SentryLevel.INFO);
   }

   @NotNull
   SentryId captureMessage(@NotNull String var1, @NotNull SentryLevel var2);

   @NotNull
   SentryId captureEnvelope(@NotNull SentryEnvelope var1, @Nullable Object var2);

   @NotNull
   default SentryId captureEnvelope(@NotNull SentryEnvelope envelope) {
      return this.captureEnvelope(envelope, null);
   }

   @NotNull
   SentryId captureException(@NotNull Throwable var1, @Nullable Object var2);

   @NotNull
   default SentryId captureException(@NotNull Throwable throwable) {
      return this.captureException(throwable, null);
   }

   void captureUserFeedback(@NotNull UserFeedback var1);

   void startSession();

   void endSession();

   void close();

   void addBreadcrumb(@NotNull Breadcrumb var1, @Nullable Object var2);

   default void addBreadcrumb(@NotNull Breadcrumb breadcrumb) {
      this.addBreadcrumb(breadcrumb, null);
   }

   default void addBreadcrumb(@NotNull String message) {
      this.addBreadcrumb(new Breadcrumb(message));
   }

   default void addBreadcrumb(@NotNull String message, @NotNull String category) {
      Breadcrumb breadcrumb = new Breadcrumb(message);
      breadcrumb.setCategory(category);
      this.addBreadcrumb(breadcrumb);
   }

   void setLevel(@Nullable SentryLevel var1);

   void setTransaction(@Nullable String var1);

   void setUser(@Nullable User var1);

   void setFingerprint(@NotNull List<String> var1);

   void clearBreadcrumbs();

   void setTag(@NotNull String var1, @NotNull String var2);

   void removeTag(@NotNull String var1);

   void setExtra(@NotNull String var1, @NotNull String var2);

   void removeExtra(@NotNull String var1);

   @NotNull
   SentryId getLastEventId();

   void pushScope();

   void popScope();

   void withScope(@NotNull ScopeCallback var1);

   void configureScope(@NotNull ScopeCallback var1);

   void bindClient(@NotNull ISentryClient var1);

   void flush(long var1);

   @NotNull
   IHub clone();

   @Internal
   @NotNull
   SentryId captureTransaction(@NotNull SentryTransaction var1, @Nullable TraceState var2, @Nullable Object var3);

   @Internal
   @NotNull
   default SentryId captureTransaction(@NotNull SentryTransaction transaction, @Nullable Object hint) {
      return this.captureTransaction(transaction, null, hint);
   }

   @Internal
   @NotNull
   default SentryId captureTransaction(@NotNull SentryTransaction transaction, @Nullable TraceState traceState) {
      return this.captureTransaction(transaction, traceState, null);
   }

   @NotNull
   default ITransaction startTransaction(@NotNull TransactionContext transactionContexts) {
      return this.startTransaction(transactionContexts, false);
   }

   @NotNull
   default ITransaction startTransaction(@NotNull TransactionContext transactionContexts, boolean bindToScope) {
      return this.startTransaction(transactionContexts, null, bindToScope);
   }

   @NotNull
   default ITransaction startTransaction(@NotNull String name, @NotNull String operation, @Nullable CustomSamplingContext customSamplingContext) {
      return this.startTransaction(name, operation, customSamplingContext, false);
   }

   @NotNull
   default ITransaction startTransaction(
      @NotNull String name, @NotNull String operation, @Nullable CustomSamplingContext customSamplingContext, boolean bindToScope
   ) {
      return this.startTransaction(new TransactionContext(name, operation), customSamplingContext, bindToScope);
   }

   @NotNull
   default ITransaction startTransaction(@NotNull TransactionContext transactionContexts, @Nullable CustomSamplingContext customSamplingContext) {
      return this.startTransaction(transactionContexts, customSamplingContext, false);
   }

   @NotNull
   ITransaction startTransaction(@NotNull TransactionContext var1, @Nullable CustomSamplingContext var2, boolean var3);

   @Internal
   @NotNull
   ITransaction startTransaction(@NotNull TransactionContext var1, @Nullable CustomSamplingContext var2, boolean var3, @Nullable Date var4);

   @Internal
   @NotNull
   ITransaction startTransaction(
      @NotNull TransactionContext var1,
      @Nullable CustomSamplingContext var2,
      boolean var3,
      @Nullable Date var4,
      boolean var5,
      @Nullable TransactionFinishedCallback var6
   );

   @NotNull
   default ITransaction startTransaction(@NotNull String name, @NotNull String operation) {
      return this.startTransaction(name, operation, null);
   }

   @Internal
   @NotNull
   default ITransaction startTransaction(
      @NotNull String name,
      @NotNull String operation,
      @Nullable Date startTimestamp,
      boolean waitForChildren,
      @Nullable TransactionFinishedCallback transactionFinishedCallback
   ) {
      return this.startTransaction(new TransactionContext(name, operation), null, false, startTimestamp, waitForChildren, transactionFinishedCallback);
   }

   @NotNull
   default ITransaction startTransaction(@NotNull String name, @NotNull String operation, boolean bindToScope) {
      return this.startTransaction(name, operation, (CustomSamplingContext)null, bindToScope);
   }

   @Nullable
   SentryTraceHeader traceHeaders();

   @Internal
   void setSpanContext(@NotNull Throwable var1, @NotNull ISpan var2, @NotNull String var3);

   @Nullable
   ISpan getSpan();

   @NotNull
   SentryOptions getOptions();

   @Nullable
   Boolean isCrashedLastRun();
}
