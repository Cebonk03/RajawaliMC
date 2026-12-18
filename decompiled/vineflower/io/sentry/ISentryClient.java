package io.sentry;

import io.sentry.protocol.Message;
import io.sentry.protocol.SentryId;
import io.sentry.protocol.SentryTransaction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Experimental;

public interface ISentryClient {
   boolean isEnabled();

   @NotNull
   SentryId captureEvent(@NotNull SentryEvent var1, @Nullable Scope var2, @Nullable Object var3);

   void close();

   void flush(long var1);

   @NotNull
   default SentryId captureEvent(@NotNull SentryEvent event) {
      return this.captureEvent(event, null, null);
   }

   @NotNull
   default SentryId captureEvent(@NotNull SentryEvent event, @Nullable Scope scope) {
      return this.captureEvent(event, scope, null);
   }

   @NotNull
   default SentryId captureEvent(@NotNull SentryEvent event, @Nullable Object hint) {
      return this.captureEvent(event, null, hint);
   }

   @NotNull
   default SentryId captureMessage(@NotNull String message, @NotNull SentryLevel level, @Nullable Scope scope) {
      SentryEvent event = new SentryEvent();
      Message sentryMessage = new Message();
      sentryMessage.setFormatted(message);
      event.setMessage(sentryMessage);
      event.setLevel(level);
      return this.captureEvent(event, scope);
   }

   @NotNull
   default SentryId captureMessage(@NotNull String message, @NotNull SentryLevel level) {
      return this.captureMessage(message, level, null);
   }

   @NotNull
   default SentryId captureException(@NotNull Throwable throwable) {
      return this.captureException(throwable, null, null);
   }

   @NotNull
   default SentryId captureException(@NotNull Throwable throwable, @Nullable Scope scope, @Nullable Object hint) {
      SentryEvent event = new SentryEvent(throwable);
      return this.captureEvent(event, scope, hint);
   }

   @NotNull
   default SentryId captureException(@NotNull Throwable throwable, @Nullable Object hint) {
      return this.captureException(throwable, null, hint);
   }

   @NotNull
   default SentryId captureException(@NotNull Throwable throwable, @Nullable Scope scope) {
      return this.captureException(throwable, scope, null);
   }

   void captureUserFeedback(@NotNull UserFeedback var1);

   void captureSession(@NotNull Session var1, @Nullable Object var2);

   default void captureSession(@NotNull Session session) {
      this.captureSession(session, null);
   }

   @Nullable
   SentryId captureEnvelope(@NotNull SentryEnvelope var1, @Nullable Object var2);

   @Nullable
   default SentryId captureEnvelope(@NotNull SentryEnvelope envelope) {
      return this.captureEnvelope(envelope, null);
   }

   @NotNull
   default SentryId captureTransaction(@NotNull SentryTransaction transaction, @Nullable Scope scope, @Nullable Object hint) {
      return this.captureTransaction(transaction, null, scope, hint);
   }

   @NotNull
   @Experimental
   SentryId captureTransaction(@NotNull SentryTransaction var1, @Nullable TraceState var2, @Nullable Scope var3, @Nullable Object var4);

   @Experimental
   @NotNull
   default SentryId captureTransaction(@NotNull SentryTransaction transaction, @Nullable TraceState traceState) {
      return this.captureTransaction(transaction, traceState, null, null);
   }

   @NotNull
   default SentryId captureTransaction(@NotNull SentryTransaction transaction) {
      return this.captureTransaction(transaction, null, null, null);
   }
}
