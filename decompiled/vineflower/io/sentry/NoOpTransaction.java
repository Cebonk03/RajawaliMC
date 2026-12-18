package io.sentry;

import io.sentry.protocol.Contexts;
import io.sentry.protocol.Request;
import io.sentry.protocol.SentryId;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.ScheduledForRemoval;

public final class NoOpTransaction implements ITransaction {
   private static final NoOpTransaction instance = new NoOpTransaction();

   private NoOpTransaction() {
   }

   public static NoOpTransaction getInstance() {
      return instance;
   }

   @Override
   public void setName(@NotNull String name) {
   }

   @NotNull
   @Override
   public String getName() {
      return "";
   }

   @NotNull
   @Override
   public ISpan startChild(@NotNull String operation) {
      return NoOpSpan.getInstance();
   }

   @NotNull
   @Override
   public ISpan startChild(@NotNull String operation, @Nullable String description, @Nullable Date timestamp) {
      return NoOpSpan.getInstance();
   }

   @NotNull
   @Override
   public ISpan startChild(@NotNull String operation, @Nullable String description) {
      return NoOpSpan.getInstance();
   }

   @Deprecated
   @ScheduledForRemoval
   @Override
   public void setRequest(@Nullable Request request) {
   }

   @Deprecated
   @ScheduledForRemoval
   @Nullable
   @Override
   public Request getRequest() {
      return null;
   }

   @Deprecated
   @ScheduledForRemoval
   @NotNull
   @Override
   public Contexts getContexts() {
      return new Contexts();
   }

   @Nullable
   @Override
   public String getDescription() {
      return null;
   }

   @NotNull
   @Override
   public List<Span> getSpans() {
      return Collections.emptyList();
   }

   @Nullable
   @Override
   public Span getLatestActiveSpan() {
      return null;
   }

   @NotNull
   @Override
   public SentryId getEventId() {
      return SentryId.EMPTY_ID;
   }

   @Override
   public boolean isFinished() {
      return true;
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

   @Nullable
   @Override
   public Boolean isSampled() {
      return null;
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
