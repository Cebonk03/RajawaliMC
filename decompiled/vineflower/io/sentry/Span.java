package io.sentry;

import io.sentry.protocol.SentryId;
import io.sentry.util.Objects;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.VisibleForTesting;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public final class Span implements ISpan {
   @NotNull
   private final Date startTimestamp;
   @Nullable
   private Date timestamp;
   @NotNull
   private final SpanContext context;
   @NotNull
   private final SentryTracer transaction;
   @Nullable
   private Throwable throwable;
   @NotNull
   private final IHub hub;
   @NotNull
   private final AtomicBoolean finished = new AtomicBoolean(false);
   @Nullable
   private final SpanFinishedCallback spanFinishedCallback;
   @NotNull
   private final Map<String, Object> data = new ConcurrentHashMap<>();

   Span(@NotNull SentryId traceId, @Nullable SpanId parentSpanId, @NotNull SentryTracer transaction, @NotNull String operation, @NotNull IHub hub) {
      this(traceId, parentSpanId, transaction, operation, hub, null, null);
   }

   Span(
      @NotNull SentryId traceId,
      @Nullable SpanId parentSpanId,
      @NotNull SentryTracer transaction,
      @NotNull String operation,
      @NotNull IHub hub,
      @Nullable Date startTimestamp,
      @Nullable SpanFinishedCallback spanFinishedCallback
   ) {
      this.context = new SpanContext(traceId, new SpanId(), operation, parentSpanId, transaction.isSampled());
      this.transaction = Objects.requireNonNull(transaction, "transaction is required");
      this.startTimestamp = startTimestamp != null ? startTimestamp : DateUtils.getCurrentDateTime();
      this.hub = Objects.requireNonNull(hub, "hub is required");
      this.spanFinishedCallback = spanFinishedCallback;
   }

   @VisibleForTesting
   public Span(@NotNull TransactionContext context, @NotNull SentryTracer sentryTracer, @NotNull IHub hub, @Nullable Date startTimestamp) {
      this.context = Objects.requireNonNull(context, "context is required");
      this.transaction = Objects.requireNonNull(sentryTracer, "sentryTracer is required");
      this.hub = Objects.requireNonNull(hub, "hub is required");
      this.startTimestamp = startTimestamp != null ? startTimestamp : DateUtils.getCurrentDateTime();
      this.spanFinishedCallback = null;
   }

   @NotNull
   public Date getStartTimestamp() {
      return this.startTimestamp;
   }

   @Nullable
   public Date getTimestamp() {
      return this.timestamp;
   }

   @NotNull
   @Override
   public ISpan startChild(@NotNull String operation) {
      return this.startChild(operation, (String)null);
   }

   @NotNull
   @Override
   public ISpan startChild(@NotNull String operation, @Nullable String description, @Nullable Date timestamp) {
      return this.transaction.startChild(this.context.getSpanId(), operation, description, timestamp);
   }

   @NotNull
   @Override
   public ISpan startChild(@NotNull String operation, @Nullable String description) {
      return this.transaction.startChild(this.context.getSpanId(), operation, description);
   }

   @NotNull
   @Override
   public SentryTraceHeader toSentryTrace() {
      return new SentryTraceHeader(this.context.getTraceId(), this.context.getSpanId(), this.context.getSampled());
   }

   @Nullable
   @Override
   public TraceState traceState() {
      return this.transaction.traceState();
   }

   @Nullable
   @Override
   public TraceStateHeader toTraceStateHeader() {
      return this.transaction.toTraceStateHeader();
   }

   @Override
   public void finish() {
      this.finish(this.context.getStatus());
   }

   @Override
   public void finish(@Nullable SpanStatus status) {
      this.finish(status, DateUtils.getCurrentDateTime());
   }

   void finish(@Nullable SpanStatus status, Date timestamp) {
      if (this.finished.compareAndSet(false, true)) {
         this.context.setStatus(status);
         this.timestamp = timestamp;
         if (this.throwable != null) {
            this.hub.setSpanContext(this.throwable, this, this.transaction.getName());
         }

         if (this.spanFinishedCallback != null) {
            this.spanFinishedCallback.execute(this);
         }
      }
   }

   @Override
   public void setOperation(@NotNull String operation) {
      this.context.setOperation(operation);
   }

   @NotNull
   @Override
   public String getOperation() {
      return this.context.getOperation();
   }

   @Override
   public void setDescription(@Nullable String description) {
      this.context.setDescription(description);
   }

   @Nullable
   @Override
   public String getDescription() {
      return this.context.getDescription();
   }

   @Override
   public void setStatus(@Nullable SpanStatus status) {
      this.context.setStatus(status);
   }

   @Nullable
   @Override
   public SpanStatus getStatus() {
      return this.context.getStatus();
   }

   @NotNull
   @Override
   public SpanContext getSpanContext() {
      return this.context;
   }

   @Override
   public void setTag(@NotNull String key, @NotNull String value) {
      this.context.setTag(key, value);
   }

   @Nullable
   @Override
   public String getTag(@NotNull String key) {
      return this.context.getTags().get(key);
   }

   @Override
   public boolean isFinished() {
      return this.finished.get();
   }

   @NotNull
   public Map<String, Object> getData() {
      return this.data;
   }

   @Nullable
   public Boolean isSampled() {
      return this.context.getSampled();
   }

   @Override
   public void setThrowable(@Nullable Throwable throwable) {
      this.throwable = throwable;
   }

   @Nullable
   @Override
   public Throwable getThrowable() {
      return this.throwable;
   }

   @NotNull
   public SentryId getTraceId() {
      return this.context.getTraceId();
   }

   @NotNull
   public SpanId getSpanId() {
      return this.context.getSpanId();
   }

   @Nullable
   public SpanId getParentSpanId() {
      return this.context.getParentSpanId();
   }

   public Map<String, String> getTags() {
      return this.context.getTags();
   }

   @Override
   public void setData(@NotNull String key, @NotNull Object value) {
      this.data.put(key, value);
   }

   @Nullable
   @Override
   public Object getData(@NotNull String key) {
      return this.data.get(key);
   }
}
