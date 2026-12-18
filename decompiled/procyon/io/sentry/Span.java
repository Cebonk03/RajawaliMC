// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.VisibleForTesting;
import io.sentry.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import io.sentry.protocol.SentryId;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import java.util.Date;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class Span implements ISpan
{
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
    private final AtomicBoolean finished;
    @Nullable
    private final SpanFinishedCallback spanFinishedCallback;
    @NotNull
    private final Map<String, Object> data;
    
    Span(@NotNull final SentryId traceId, @Nullable final SpanId parentSpanId, @NotNull final SentryTracer transaction, @NotNull final String operation, @NotNull final IHub hub) {
        this(traceId, parentSpanId, transaction, operation, hub, null, null);
    }
    
    Span(@NotNull final SentryId traceId, @Nullable final SpanId parentSpanId, @NotNull final SentryTracer transaction, @NotNull final String operation, @NotNull final IHub hub, @Nullable final Date startTimestamp, @Nullable final SpanFinishedCallback spanFinishedCallback) {
        this.finished = new AtomicBoolean(false);
        this.data = new ConcurrentHashMap<String, Object>();
        this.context = new SpanContext(traceId, new SpanId(), operation, parentSpanId, transaction.isSampled());
        this.transaction = Objects.requireNonNull(transaction, "transaction is required");
        this.startTimestamp = ((startTimestamp != null) ? startTimestamp : DateUtils.getCurrentDateTime());
        this.hub = Objects.requireNonNull(hub, "hub is required");
        this.spanFinishedCallback = spanFinishedCallback;
    }
    
    @VisibleForTesting
    public Span(@NotNull final TransactionContext context, @NotNull final SentryTracer sentryTracer, @NotNull final IHub hub, @Nullable final Date startTimestamp) {
        this.finished = new AtomicBoolean(false);
        this.data = new ConcurrentHashMap<String, Object>();
        this.context = Objects.requireNonNull(context, "context is required");
        this.transaction = Objects.requireNonNull(sentryTracer, "sentryTracer is required");
        this.hub = Objects.requireNonNull(hub, "hub is required");
        this.startTimestamp = ((startTimestamp != null) ? startTimestamp : DateUtils.getCurrentDateTime());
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
    public ISpan startChild(@NotNull final String operation) {
        return this.startChild(operation, null);
    }
    
    @NotNull
    @Override
    public ISpan startChild(@NotNull final String operation, @Nullable final String description, @Nullable final Date timestamp) {
        return this.transaction.startChild(this.context.getSpanId(), operation, description, timestamp);
    }
    
    @NotNull
    @Override
    public ISpan startChild(@NotNull final String operation, @Nullable final String description) {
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
    public void finish(@Nullable final SpanStatus status) {
        this.finish(status, DateUtils.getCurrentDateTime());
    }
    
    void finish(@Nullable final SpanStatus status, final Date timestamp) {
        if (!this.finished.compareAndSet(false, true)) {
            return;
        }
        this.context.setStatus(status);
        this.timestamp = timestamp;
        if (this.throwable != null) {
            this.hub.setSpanContext(this.throwable, this, this.transaction.getName());
        }
        if (this.spanFinishedCallback != null) {
            this.spanFinishedCallback.execute(this);
        }
    }
    
    @Override
    public void setOperation(@NotNull final String operation) {
        this.context.setOperation(operation);
    }
    
    @NotNull
    @Override
    public String getOperation() {
        return this.context.getOperation();
    }
    
    @Override
    public void setDescription(@Nullable final String description) {
        this.context.setDescription(description);
    }
    
    @Nullable
    @Override
    public String getDescription() {
        return this.context.getDescription();
    }
    
    @Override
    public void setStatus(@Nullable final SpanStatus status) {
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
    public void setTag(@NotNull final String key, @NotNull final String value) {
        this.context.setTag(key, value);
    }
    
    @Nullable
    @Override
    public String getTag(@NotNull final String key) {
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
    public void setThrowable(@Nullable final Throwable throwable) {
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
    public void setData(@NotNull final String key, @NotNull final Object value) {
        this.data.put(key, value);
    }
    
    @Nullable
    @Override
    public Object getData(@NotNull final String key) {
        return this.data.get(key);
    }
}
