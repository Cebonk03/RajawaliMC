// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.CountDownLatch;
import io.sentry.hints.SessionEnd;
import io.sentry.hints.Flushable;
import io.sentry.hints.DiskFlushNotification;
import org.jetbrains.annotations.TestOnly;
import io.sentry.exception.ExceptionMechanismException;
import io.sentry.protocol.Mechanism;
import io.sentry.util.Objects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.io.Closeable;

public final class UncaughtExceptionHandlerIntegration implements Integration, Thread.UncaughtExceptionHandler, Closeable
{
    @Nullable
    private Thread.UncaughtExceptionHandler defaultExceptionHandler;
    @Nullable
    private IHub hub;
    @Nullable
    private SentryOptions options;
    private boolean registered;
    @NotNull
    private final io.sentry.UncaughtExceptionHandler threadAdapter;
    
    public UncaughtExceptionHandlerIntegration() {
        this(io.sentry.UncaughtExceptionHandler.Adapter.getInstance());
    }
    
    UncaughtExceptionHandlerIntegration(@NotNull final io.sentry.UncaughtExceptionHandler threadAdapter) {
        this.registered = false;
        this.threadAdapter = Objects.requireNonNull(threadAdapter, "threadAdapter is required.");
    }
    
    @Override
    public final void register(@NotNull final IHub hub, @NotNull final SentryOptions options) {
        if (this.registered) {
            options.getLogger().log(SentryLevel.ERROR, "Attempt to register a UncaughtExceptionHandlerIntegration twice.", new Object[0]);
            return;
        }
        this.registered = true;
        this.hub = Objects.requireNonNull(hub, "Hub is required");
        this.options = Objects.requireNonNull(options, "SentryOptions is required");
        this.options.getLogger().log(SentryLevel.DEBUG, "UncaughtExceptionHandlerIntegration enabled: %s", this.options.isEnableUncaughtExceptionHandler());
        if (this.options.isEnableUncaughtExceptionHandler()) {
            final Thread.UncaughtExceptionHandler currentHandler = this.threadAdapter.getDefaultUncaughtExceptionHandler();
            if (currentHandler != null) {
                this.options.getLogger().log(SentryLevel.DEBUG, "default UncaughtExceptionHandler class='" + currentHandler.getClass().getName() + "'", new Object[0]);
                this.defaultExceptionHandler = currentHandler;
            }
            this.threadAdapter.setDefaultUncaughtExceptionHandler(this);
            this.options.getLogger().log(SentryLevel.DEBUG, "UncaughtExceptionHandlerIntegration installed.", new Object[0]);
        }
    }
    
    @Override
    public void uncaughtException(final Thread thread, final Throwable thrown) {
        if (this.options != null && this.hub != null) {
            this.options.getLogger().log(SentryLevel.INFO, "Uncaught exception received.", new Object[0]);
            try {
                final UncaughtExceptionHint hint = new UncaughtExceptionHint(this.options.getFlushTimeoutMillis(), this.options.getLogger());
                final Throwable throwable = getUnhandledThrowable(thread, thrown);
                final SentryEvent event = new SentryEvent(throwable);
                event.setLevel(SentryLevel.FATAL);
                this.hub.captureEvent(event, hint);
                if (!hint.waitFlush()) {
                    this.options.getLogger().log(SentryLevel.WARNING, "Timed out waiting to flush event to disk before crashing. Event: %s", event.getEventId());
                }
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "Error sending uncaught exception to Sentry.", e);
            }
            if (this.defaultExceptionHandler != null) {
                this.options.getLogger().log(SentryLevel.INFO, "Invoking inner uncaught exception handler.", new Object[0]);
                this.defaultExceptionHandler.uncaughtException(thread, thrown);
            }
        }
    }
    
    @TestOnly
    @NotNull
    static Throwable getUnhandledThrowable(@NotNull final Thread thread, @NotNull final Throwable thrown) {
        final Mechanism mechanism = new Mechanism();
        mechanism.setHandled(false);
        mechanism.setType("UncaughtExceptionHandler");
        return new ExceptionMechanismException(mechanism, thrown, thread);
    }
    
    @Override
    public void close() {
        if (this == this.threadAdapter.getDefaultUncaughtExceptionHandler()) {
            this.threadAdapter.setDefaultUncaughtExceptionHandler(this.defaultExceptionHandler);
            if (this.options != null) {
                this.options.getLogger().log(SentryLevel.DEBUG, "UncaughtExceptionHandlerIntegration removed.", new Object[0]);
            }
        }
    }
    
    private static final class UncaughtExceptionHint implements DiskFlushNotification, Flushable, SessionEnd
    {
        private final CountDownLatch latch;
        private final long flushTimeoutMillis;
        @NotNull
        private final ILogger logger;
        
        UncaughtExceptionHint(final long flushTimeoutMillis, @NotNull final ILogger logger) {
            this.flushTimeoutMillis = flushTimeoutMillis;
            this.latch = new CountDownLatch(1);
            this.logger = logger;
        }
        
        @Override
        public boolean waitFlush() {
            try {
                return this.latch.await(this.flushTimeoutMillis, TimeUnit.MILLISECONDS);
            }
            catch (final InterruptedException e) {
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
