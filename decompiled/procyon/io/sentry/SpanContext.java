// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import org.jetbrains.annotations.TestOnly;
import io.sentry.util.CollectionUtils;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import io.sentry.protocol.SentryId;

public class SpanContext
{
    public static final String TYPE = "trace";
    @NotNull
    private final SentryId traceId;
    @NotNull
    private final SpanId spanId;
    @Nullable
    private final SpanId parentSpanId;
    @Nullable
    private transient Boolean sampled;
    @NotNull
    protected String op;
    @Nullable
    protected String description;
    @Nullable
    protected SpanStatus status;
    @NotNull
    protected Map<String, String> tags;
    
    public SpanContext(@NotNull final String operation, @Nullable final Boolean sampled) {
        this(new SentryId(), new SpanId(), operation, null, sampled);
    }
    
    public SpanContext(@NotNull final String operation) {
        this(new SentryId(), new SpanId(), operation, null, null);
    }
    
    public SpanContext(@NotNull final SentryId traceId, @NotNull final SpanId spanId, @NotNull final String operation, @Nullable final SpanId parentSpanId, @Nullable final Boolean sampled) {
        this(traceId, spanId, parentSpanId, operation, null, sampled, null);
    }
    
    @ApiStatus.Internal
    public SpanContext(@NotNull final SentryId traceId, @NotNull final SpanId spanId, @Nullable final SpanId parentSpanId, @NotNull final String operation, @Nullable final String description, @Nullable final Boolean sampled, @Nullable final SpanStatus status) {
        this.tags = new ConcurrentHashMap<String, String>();
        this.traceId = Objects.requireNonNull(traceId, "traceId is required");
        this.spanId = Objects.requireNonNull(spanId, "spanId is required");
        this.op = Objects.requireNonNull(operation, "operation is required");
        this.parentSpanId = parentSpanId;
        this.sampled = sampled;
        this.description = description;
        this.status = status;
    }
    
    public SpanContext(@NotNull final SpanContext spanContext) {
        this.tags = new ConcurrentHashMap<String, String>();
        this.traceId = spanContext.traceId;
        this.spanId = spanContext.spanId;
        this.parentSpanId = spanContext.parentSpanId;
        this.sampled = spanContext.sampled;
        this.op = spanContext.op;
        this.description = spanContext.description;
        this.status = spanContext.status;
        final Map<String, String> copiedTags = CollectionUtils.newConcurrentHashMap(spanContext.tags);
        if (copiedTags != null) {
            this.tags = copiedTags;
        }
    }
    
    public void setOperation(@NotNull final String operation) {
        this.op = Objects.requireNonNull(operation, "operation is required");
    }
    
    public void setTag(@NotNull final String name, @NotNull final String value) {
        Objects.requireNonNull(name, "name is required");
        Objects.requireNonNull(value, "value is required");
        this.tags.put(name, value);
    }
    
    public void setDescription(@Nullable final String description) {
        this.description = description;
    }
    
    public void setStatus(@Nullable final SpanStatus status) {
        this.status = status;
    }
    
    @NotNull
    public SentryId getTraceId() {
        return this.traceId;
    }
    
    @NotNull
    public SpanId getSpanId() {
        return this.spanId;
    }
    
    @Nullable
    @TestOnly
    public SpanId getParentSpanId() {
        return this.parentSpanId;
    }
    
    @NotNull
    public String getOperation() {
        return this.op;
    }
    
    @Nullable
    public String getDescription() {
        return this.description;
    }
    
    @Nullable
    public SpanStatus getStatus() {
        return this.status;
    }
    
    @NotNull
    public Map<String, String> getTags() {
        return this.tags;
    }
    
    @Nullable
    public Boolean getSampled() {
        return this.sampled;
    }
    
    @ApiStatus.Internal
    public void setSampled(@Nullable final Boolean sampled) {
        this.sampled = sampled;
    }
}
