// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry.protocol;

import io.sentry.SpanStatus;
import java.util.Iterator;
import io.sentry.SpanContext;
import io.sentry.Span;
import io.sentry.util.Objects;
import java.util.HashMap;
import java.util.ArrayList;
import io.sentry.SentryTracer;
import java.util.Map;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import java.util.Date;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.SentryBaseEvent;

@ApiStatus.Internal
public final class SentryTransaction extends SentryBaseEvent
{
    @Nullable
    private String transaction;
    @NotNull
    private final Date startTimestamp;
    @Nullable
    private Date timestamp;
    @NotNull
    private final List<SentrySpan> spans;
    @NotNull
    private final String type = "transaction";
    @NotNull
    private final Map<String, MeasurementValue> measurements;
    
    public SentryTransaction(@NotNull final SentryTracer sentryTracer) {
        super(sentryTracer.getEventId());
        this.spans = new ArrayList<SentrySpan>();
        this.measurements = new HashMap<String, MeasurementValue>();
        Objects.requireNonNull(sentryTracer, "sentryTracer is required");
        this.startTimestamp = sentryTracer.getStartTimestamp();
        this.timestamp = sentryTracer.getTimestamp();
        this.transaction = sentryTracer.getName();
        for (final Span span : sentryTracer.getChildren()) {
            if (Boolean.TRUE.equals(span.isSampled())) {
                this.spans.add(new SentrySpan(span));
            }
        }
        final Contexts contexts = this.getContexts();
        for (final Map.Entry<String, Object> entry : sentryTracer.getContexts().entrySet()) {
            contexts.put(entry.getKey(), entry.getValue());
        }
        this.setRequest(sentryTracer.getRequest());
        final SpanContext tracerContext = sentryTracer.getSpanContext();
        contexts.setTrace(new SpanContext(tracerContext.getTraceId(), tracerContext.getSpanId(), tracerContext.getParentSpanId(), tracerContext.getOperation(), tracerContext.getDescription(), tracerContext.getSampled(), tracerContext.getStatus()));
        for (final Map.Entry<String, String> tag : tracerContext.getTags().entrySet()) {
            this.setTag(tag.getKey(), tag.getValue());
        }
        final Map<String, Object> data = sentryTracer.getData();
        if (data != null) {
            for (final Map.Entry<String, Object> tag2 : data.entrySet()) {
                this.setExtra(tag2.getKey(), tag2.getValue());
            }
        }
    }
    
    @NotNull
    public List<SentrySpan> getSpans() {
        return this.spans;
    }
    
    public boolean isFinished() {
        return this.timestamp != null;
    }
    
    @Nullable
    public String getTransaction() {
        return this.transaction;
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
    public String getType() {
        return "transaction";
    }
    
    @Nullable
    public SpanStatus getStatus() {
        final SpanContext trace = this.getContexts().getTrace();
        return (trace != null) ? trace.getStatus() : null;
    }
    
    public boolean isSampled() {
        final SpanContext trace = this.getContexts().getTrace();
        return trace != null && Boolean.TRUE.equals(trace.getSampled());
    }
    
    @NotNull
    public Map<String, MeasurementValue> getMeasurements() {
        return this.measurements;
    }
}
