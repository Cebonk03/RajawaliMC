// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.TestOnly;
import java.util.Set;
import io.sentry.exception.ExceptionMechanismException;
import java.util.HashSet;
import java.util.ArrayDeque;
import io.sentry.protocol.SentryStackFrame;
import io.sentry.protocol.SentryStackTrace;
import org.jetbrains.annotations.Nullable;
import io.sentry.protocol.Mechanism;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Deque;
import io.sentry.protocol.SentryException;
import java.util.List;
import io.sentry.util.Objects;
import org.jetbrains.annotations.NotNull;

final class SentryExceptionFactory
{
    @NotNull
    private final SentryStackTraceFactory sentryStackTraceFactory;
    
    public SentryExceptionFactory(@NotNull final SentryStackTraceFactory sentryStackTraceFactory) {
        this.sentryStackTraceFactory = Objects.requireNonNull(sentryStackTraceFactory, "The SentryStackTraceFactory is required.");
    }
    
    @NotNull
    List<SentryException> getSentryExceptions(@NotNull final Throwable throwable) {
        return this.getSentryExceptions(this.extractExceptionQueue(throwable));
    }
    
    @NotNull
    private List<SentryException> getSentryExceptions(@NotNull final Deque<SentryException> exceptions) {
        return new ArrayList<SentryException>(exceptions);
    }
    
    @NotNull
    private SentryException getSentryException(@NotNull final Throwable throwable, @Nullable final Mechanism exceptionMechanism, @Nullable final Thread thread, final boolean snapshot) {
        final Package exceptionPackage = throwable.getClass().getPackage();
        final String fullClassName = throwable.getClass().getName();
        final SentryException exception = new SentryException();
        final String exceptionMessage = throwable.getMessage();
        final String exceptionClassName = (exceptionPackage != null) ? fullClassName.replace(exceptionPackage.getName() + ".", "") : fullClassName;
        final String exceptionPackageName = (exceptionPackage != null) ? exceptionPackage.getName() : null;
        final List<SentryStackFrame> frames = this.sentryStackTraceFactory.getStackFrames(throwable.getStackTrace());
        if (frames != null && !frames.isEmpty()) {
            final SentryStackTrace sentryStackTrace = new SentryStackTrace(frames);
            if (snapshot) {
                sentryStackTrace.setSnapshot(true);
            }
            exception.setStacktrace(sentryStackTrace);
        }
        if (thread != null) {
            exception.setThreadId(thread.getId());
        }
        exception.setType(exceptionClassName);
        exception.setMechanism(exceptionMechanism);
        exception.setModule(exceptionPackageName);
        exception.setValue(exceptionMessage);
        return exception;
    }
    
    @TestOnly
    @NotNull
    Deque<SentryException> extractExceptionQueue(@NotNull final Throwable throwable) {
        final Deque<SentryException> exceptions = new ArrayDeque<SentryException>();
        final Set<Throwable> circularityDetector = new HashSet<Throwable>();
        for (Throwable currentThrowable = throwable; currentThrowable != null && circularityDetector.add(currentThrowable); currentThrowable = currentThrowable.getCause()) {
            boolean snapshot = false;
            Mechanism exceptionMechanism;
            Thread thread;
            if (currentThrowable instanceof ExceptionMechanismException) {
                final ExceptionMechanismException exceptionMechanismThrowable = (ExceptionMechanismException)currentThrowable;
                exceptionMechanism = exceptionMechanismThrowable.getExceptionMechanism();
                currentThrowable = exceptionMechanismThrowable.getThrowable();
                thread = exceptionMechanismThrowable.getThread();
                snapshot = exceptionMechanismThrowable.isSnapshot();
            }
            else {
                exceptionMechanism = null;
                thread = Thread.currentThread();
            }
            final SentryException exception = this.getSentryException(currentThrowable, exceptionMechanism, thread, snapshot);
            exceptions.addFirst(exception);
        }
        return exceptions;
    }
}
