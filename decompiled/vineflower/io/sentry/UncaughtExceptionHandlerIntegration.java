package io.sentry;

import io.sentry.exception.ExceptionMechanismException;
import io.sentry.hints.DiskFlushNotification;
import io.sentry.hints.Flushable;
import io.sentry.hints.SessionEnd;
import io.sentry.protocol.Mechanism;
import io.sentry.util.Objects;
import java.io.Closeable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.TestOnly;

public final class UncaughtExceptionHandlerIntegration implements Integration, java.lang.Thread.UncaughtExceptionHandler, Closeable {
   @Nullable
   private UncaughtExceptionHandler defaultExceptionHandler;
   @Nullable
   private IHub hub;
   @Nullable
   private SentryOptions options;
   private boolean registered = false;
   @NotNull
   private final UncaughtExceptionHandler threadAdapter;

   public UncaughtExceptionHandlerIntegration() {
      this(UncaughtExceptionHandler.Adapter.getInstance());
   }

   UncaughtExceptionHandlerIntegration(@NotNull UncaughtExceptionHandler threadAdapter) {
      this.threadAdapter = Objects.requireNonNull(threadAdapter, "threadAdapter is required.");
   }

   @Override
   public final void register(@NotNull IHub hub, @NotNull SentryOptions options) {
      if (this.registered) {
         options.getLogger().log(SentryLevel.ERROR, "Attempt to register a UncaughtExceptionHandlerIntegration twice.");
      } else {
         this.registered = true;
         this.hub = Objects.requireNonNull(hub, "Hub is required");
         this.options = Objects.requireNonNull(options, "SentryOptions is required");
         this.options.getLogger().log(SentryLevel.DEBUG, "UncaughtExceptionHandlerIntegration enabled: %s", this.options.isEnableUncaughtExceptionHandler());
         if (this.options.isEnableUncaughtExceptionHandler()) {
            java.lang.Thread.UncaughtExceptionHandler currentHandler = this.threadAdapter.getDefaultUncaughtExceptionHandler();
            if (currentHandler != null) {
               this.options.getLogger().log(SentryLevel.DEBUG, "default UncaughtExceptionHandler class='" + currentHandler.getClass().getName() + "'");
               this.defaultExceptionHandler = currentHandler;
            }

            this.threadAdapter.setDefaultUncaughtExceptionHandler(this);
            this.options.getLogger().log(SentryLevel.DEBUG, "UncaughtExceptionHandlerIntegration installed.");
         }
      }
   }

   @Override
   public void uncaughtException(Thread thread, Throwable thrown) {
      if (this.options != null && this.hub != null) {
         this.options.getLogger().log(SentryLevel.INFO, "Uncaught exception received.");

         try {
            UncaughtExceptionHandlerIntegration.UncaughtExceptionHint hint = new UncaughtExceptionHandlerIntegration.UncaughtExceptionHint(
               this.options.getFlushTimeoutMillis(), this.options.getLogger()
            );
            Throwable throwable = getUnhandledThrowable(thread, thrown);
            SentryEvent event = new SentryEvent(throwable);
            event.setLevel(SentryLevel.FATAL);
            this.hub.captureEvent(event, hint);
            if (!hint.waitFlush()) {
               this.options.getLogger().log(SentryLevel.WARNING, "Timed out waiting to flush event to disk before crashing. Event: %s", event.getEventId());
            }
         } catch (Exception e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Error sending uncaught exception to Sentry.", e);
         }

         if (this.defaultExceptionHandler != null) {
            this.options.getLogger().log(SentryLevel.INFO, "Invoking inner uncaught exception handler.");
            this.defaultExceptionHandler.uncaughtException(thread, thrown);
         }
      }
   }

   @TestOnly
   @NotNull
   static Throwable getUnhandledThrowable(@NotNull Thread thread, @NotNull Throwable thrown) {
      Mechanism mechanism = new Mechanism();
      mechanism.setHandled(false);
      mechanism.setType("UncaughtExceptionHandler");
      return new ExceptionMechanismException(mechanism, thrown, thread);
   }

   @Override
   public void close() {
      if (this == this.threadAdapter.getDefaultUncaughtExceptionHandler()) {
         this.threadAdapter.setDefaultUncaughtExceptionHandler(this.defaultExceptionHandler);
         if (this.options != null) {
            this.options.getLogger().log(SentryLevel.DEBUG, "UncaughtExceptionHandlerIntegration removed.");
         }
      }
   }

   private static final class UncaughtExceptionHint implements DiskFlushNotification, Flushable, SessionEnd {
      private final CountDownLatch latch;
      private final long flushTimeoutMillis;
      @NotNull
      private final ILogger logger;

      UncaughtExceptionHint(long flushTimeoutMillis, @NotNull ILogger logger) {
         this.flushTimeoutMillis = flushTimeoutMillis;
         this.latch = new CountDownLatch(1);
         this.logger = logger;
      }

      @Override
      public boolean waitFlush() {
         try {
            return this.latch.await(this.flushTimeoutMillis, TimeUnit.MILLISECONDS);
         } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            this.logger.log(SentryLevel.ERROR, "Exception while awaiting for flush in UncaughtExceptionHint", e);
            return false;
         }
      }

      @Override
      public void markFlushed() {
         this.latch.countDown();
      }
   }
}
