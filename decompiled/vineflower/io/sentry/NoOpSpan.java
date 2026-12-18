package io.sentry;

import io.sentry.protocol.SentryId;
import java.util.Date;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class NoOpSpan implements ISpan {
   private static final NoOpSpan instance = new NoOpSpan();

   private NoOpSpan() {
   }

   public static NoOpSpan getInstance() {
      return instance;
   }

   @NotNull
   @Override
   public ISpan startChild(@NotNull String operation) {
      return getInstance();
   }

   @NotNull
   @Override
   public ISpan startChild(@NotNull String operation, @Nullable String description, @Nullable Date timestamp) {
      return getInstance();
   }

   @NotNull
   @Override
   public ISpan startChild(@NotNull String operation, @Nullable String description) {
      return getInstance();
   }

   @NotNull
   @Override
   public SentryTraceHeader toSentryTrace() {
      return new SentryTraceHeader(SentryId.EMPTY_ID, SpanId.EMPTY_ID, false);
   }

   @NotNull
   @Override
   public TraceState traceState() {
      return new TraceState(SentryId.EMPTY_ID, "");
   }

   @NotNull
   @Override
   public TraceStateHeader toTraceStateHeader() {
      return new TraceStateHeader("");
   }

   @Override
   public void finish() {
   }

   @Override
   public void finish(@Nullable SpanStatus status) {
   }

   @Override
   public void setOperation(@NotNull String operation) {
   }

   @NotNull
   @Override
   public String getOperation() {
      return "";
   }

   @Override
   public void setDescription(@Nullable String description) {
   }

   @Nullable
   @Override
   public String getDescription() {
      return null;
   }

   @Override
   public void setStatus(@Nullable SpanStatus status) {
   }

   @Nullable
   @Override
   public SpanStatus getStatus() {
      return null;
   }

   @Override
   public void setThrowable(@Nullable Throwable throwable) {
   }

   @Nullable
   @Override
   public Throwable getThrowable() {
      return null;
   }

   @NotNull
   @Override
   public SpanContext getSpanContext() {
      return new SpanContext(SentryId.EMPTY_ID, SpanId.EMPTY_ID, "op", null, null);
   }

   @Override
   public void setTag(@NotNull String key, @NotNull String value) {
   }

   @Nullable
   @Override
   public String getTag(@NotNull String key) {
      return null;
   }

   @Override
   public boolean isFinished() {
      return false;
   }

   @Override
   public void setData(@NotNull String key, @NotNull Object value) {
   }

   @Nullable
   @Override
   public Object getData(@NotNull String key) {
      return null;
   }
}
