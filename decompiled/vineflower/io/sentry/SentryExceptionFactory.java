package io.sentry;

import io.sentry.exception.ExceptionMechanismException;
import io.sentry.protocol.Mechanism;
import io.sentry.protocol.SentryException;
import io.sentry.protocol.SentryStackFrame;
import io.sentry.protocol.SentryStackTrace;
import io.sentry.util.Objects;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.TestOnly;

final class SentryExceptionFactory {
   @NotNull
   private final SentryStackTraceFactory sentryStackTraceFactory;

   public SentryExceptionFactory(@NotNull SentryStackTraceFactory sentryStackTraceFactory) {
      this.sentryStackTraceFactory = Objects.requireNonNull(sentryStackTraceFactory, "The SentryStackTraceFactory is required.");
   }

   @NotNull
   List<SentryException> getSentryExceptions(@NotNull Throwable throwable) {
      return this.getSentryExceptions(this.extractExceptionQueue(throwable));
   }

   @NotNull
   private List<SentryException> getSentryExceptions(@NotNull Deque<SentryException> exceptions) {
      return new ArrayList<>(exceptions);
   }

   @NotNull
   private SentryException getSentryException(@NotNull Throwable throwable, @Nullable Mechanism exceptionMechanism, @Nullable Thread thread, boolean snapshot) {
      Package exceptionPackage = throwable.getClass().getPackage();
      String fullClassName = throwable.getClass().getName();
      SentryException exception = new SentryException();
      String exceptionMessage = throwable.getMessage();
      String exceptionClassName = exceptionPackage != null ? fullClassName.replace(exceptionPackage.getName() + ".", "") : fullClassName;
      String exceptionPackageName = exceptionPackage != null ? exceptionPackage.getName() : null;
      List<SentryStackFrame> frames = this.sentryStackTraceFactory.getStackFrames(throwable.getStackTrace());
      if (frames != null && !frames.isEmpty()) {
         SentryStackTrace sentryStackTrace = new SentryStackTrace(frames);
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
   Deque<SentryException> extractExceptionQueue(@NotNull Throwable throwable) {
      Deque<SentryException> exceptions = new ArrayDeque<>();
      Set<Throwable> circularityDetector = new HashSet<>();

      for (Throwable currentThrowable = throwable;
         currentThrowable != null && circularityDetector.add(currentThrowable);
         currentThrowable = currentThrowable.getCause()
      ) {
         boolean snapshot = false;
         Mechanism exceptionMechanism;
         Thread thread;
         if (currentThrowable instanceof ExceptionMechanismException) {
            ExceptionMechanismException exceptionMechanismThrowable = (ExceptionMechanismException)currentThrowable;
            exceptionMechanism = exceptionMechanismThrowable.getExceptionMechanism();
            currentThrowable = exceptionMechanismThrowable.getThrowable();
            thread = exceptionMechanismThrowable.getThread();
            snapshot = exceptionMechanismThrowable.isSnapshot();
         } else {
            exceptionMechanism = null;
            thread = Thread.currentThread();
         }

         SentryException exception = this.getSentryException(currentThrowable, exceptionMechanism, thread, snapshot);
         exceptions.addFirst(exception);
      }

      return exceptions;
   }
}
