// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Map;
import java.util.Collection;
import java.util.ArrayList;
import io.sentry.protocol.User;
import java.util.concurrent.atomic.AtomicReference;
import java.util.Iterator;
import io.sentry.protocol.SentryTransaction;
import io.sentry.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Date;
import org.jetbrains.annotations.Nullable;
import io.sentry.protocol.Request;
import io.sentry.protocol.Contexts;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import io.sentry.protocol.SentryId;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public final class SentryTracer implements ITransaction
{
    @NotNull
    private final SentryId eventId;
    @NotNull
    private final Span root;
    @NotNull
    private final List<Span> children;
    @NotNull
    private final IHub hub;
    @NotNull
    private final Contexts contexts;
    @Nullable
    private Request request;
    @NotNull
    private String name;
    private final boolean waitForChildren;
    @NotNull
    private FinishStatus finishStatus;
    @Nullable
    private final TransactionFinishedCallback transactionFinishedCallback;
    @Nullable
    private TraceState traceState;
    
    public SentryTracer(@NotNull final TransactionContext context, @NotNull final IHub hub) {
        this(context, hub, null);
    }
    
    public SentryTracer(@NotNull final TransactionContext context, @NotNull final IHub hub, final boolean waitForChildren, @Nullable final TransactionFinishedCallback transactionFinishedCallback) {
        this(context, hub, null, waitForChildren, transactionFinishedCallback);
    }
    
    SentryTracer(@NotNull final TransactionContext context, @NotNull final IHub hub, @Nullable final Date startTimestamp) {
        this(context, hub, startTimestamp, false, null);
    }
    
    SentryTracer(@NotNull final TransactionContext context, @NotNull final IHub hub, @Nullable final Date startTimestamp, final boolean waitForChildren, @Nullable final TransactionFinishedCallback transactionFinishedCallback) {
        this.eventId = new SentryId();
        this.children = new CopyOnWriteArrayList<Span>();
        this.contexts = new Contexts();
        this.finishStatus = FinishStatus.NOT_FINISHED;
        Objects.requireNonNull(context, "context is required");
        Objects.requireNonNull(hub, "hub is required");
        this.root = new Span(context, this, hub, startTimestamp);
        this.name = context.getName();
        this.hub = hub;
        this.waitForChildren = waitForChildren;
        this.transactionFinishedCallback = transactionFinishedCallback;
    }
    
    @NotNull
    public List<Span> getChildren() {
        return this.children;
    }
    
    @NotNull
    public Date getStartTimestamp() {
        return this.root.getStartTimestamp();
    }
    
    @Nullable
    public Date getTimestamp() {
        return this.root.getTimestamp();
    }
    
    @NotNull
    ISpan startChild(@NotNull final SpanId parentSpanId, @NotNull final String operation, @Nullable final String description) {
        final ISpan span = this.createChild(parentSpanId, operation);
        span.setDescription(description);
        return span;
    }
    
    @NotNull
    ISpan startChild(@NotNull final SpanId parentSpanId, @NotNull final String operation, @Nullable final String description, @Nullable final Date timestamp) {
        return this.createChild(parentSpanId, operation, description, timestamp);
    }
    
    @NotNull
    private ISpan createChild(@NotNull final SpanId parentSpanId, @NotNull final String operation) {
        return this.createChild(parentSpanId, operation, null, null);
    }
    
    @NotNull
    private ISpan createChild(@NotNull final SpanId parentSpanId, @NotNull final String operation, @Nullable final String description, @Nullable final Date timestamp) {
        Objects.requireNonNull(parentSpanId, "parentSpanId is required");
        Objects.requireNonNull(operation, "operation is required");
        final Span span = new Span(this.root.getTraceId(), parentSpanId, this, operation, this.hub, timestamp, __ -> {
            final FinishStatus finishStatus = this.finishStatus;
            if (finishStatus.isFinishing) {
                this.finish(finishStatus.spanStatus);
            }
            return;
        });
        span.setDescription(description);
        this.children.add(span);
        return span;
    }
    
    @NotNull
    @Override
    public ISpan startChild(@NotNull final String operation) {
        return this.startChild(operation, null);
    }
    
    @NotNull
    @Override
    public ISpan startChild(@NotNull final String operation, @Nullable final String description, @Nullable final Date timestamp) {
        return this.createChild(operation, description, timestamp);
    }
    
    @NotNull
    @Override
    public ISpan startChild(@NotNull final String operation, @Nullable final String description) {
        return this.createChild(operation, description, null);
    }
    
    @NotNull
    private ISpan createChild(@NotNull final String operation, @Nullable final String description, @Nullable final Date timestamp) {
        if (this.children.size() < this.hub.getOptions().getMaxSpans()) {
            return this.root.startChild(operation, description, timestamp);
        }
        this.hub.getOptions().getLogger().log(SentryLevel.WARNING, "Span operation: %s, description: %s dropped due to limit reached. Returning NoOpSpan.", operation, description);
        return NoOpSpan.getInstance();
    }
    
    @NotNull
    @Override
    public SentryTraceHeader toSentryTrace() {
        return this.root.toSentryTrace();
    }
    
    @Override
    public void finish() {
        this.finish(this.getStatus());
    }
    
    @Override
    public void finish(@Nullable final SpanStatus status) {
        this.finishStatus = FinishStatus.finishing(status);
        if (!this.root.isFinished() && (!this.waitForChildren || this.hasAllChildrenFinished())) {
            this.root.finish(this.finishStatus.spanStatus);
            Date finishTimestamp = this.root.getTimestamp();
            if (finishTimestamp == null) {
                this.hub.getOptions().getLogger().log(SentryLevel.WARNING, "Root span - op: %s, description: %s - has no timestamp set, when finishing unfinished spans.", this.root.getOperation(), this.root.getDescription());
                finishTimestamp = DateUtils.getCurrentDateTime();
            }
            for (final Span child : this.children) {
                if (!child.isFinished()) {
                    child.finish(SpanStatus.DEADLINE_EXCEEDED, finishTimestamp);
                }
            }
            final SentryTransaction transaction;
            this.hub.configureScope(scope -> scope.withTransaction(transaction -> {
                if (transaction == this) {
                    scope.clearTransaction();
                }
            }));
            transaction = new SentryTransaction(this);
            if (this.transactionFinishedCallback != null) {
                this.transactionFinishedCallback.execute(this);
            }
            this.hub.captureTransaction(transaction, this.traceState());
        }
    }
    
    @Nullable
    @Override
    public TraceState traceState() {
        if (this.hub.getOptions().isTraceSampling()) {
            synchronized (this) {
                if (this.traceState == null) {
                    final AtomicReference<User> userAtomicReference = new AtomicReference<User>();
                    this.hub.configureScope(scope -> userAtomicReference.set(scope.getUser()));
                    this.traceState = new TraceState(this, userAtomicReference.get(), this.hub.getOptions());
                }
                return this.traceState;
            }
        }
        return null;
    }
    
    @Nullable
    @Override
    public TraceStateHeader toTraceStateHeader() {
        final TraceState traceState = this.traceState();
        if (this.hub.getOptions().isTraceSampling() && traceState != null) {
            return TraceStateHeader.fromTraceState(traceState, this.hub.getOptions().getSerializer(), this.hub.getOptions().getLogger());
        }
        return null;
    }
    
    private boolean hasAllChildrenFinished() {
        final List<Span> spans = new ArrayList<Span>(this.children);
        if (!spans.isEmpty()) {
            for (final Span span : spans) {
                if (!span.isFinished()) {
                    return false;
                }
            }
        }
        return true;
    }
    
    @Override
    public void setOperation(@NotNull final String operation) {
        this.root.setOperation(operation);
    }
    
    @NotNull
    @Override
    public String getOperation() {
        return this.root.getOperation();
    }
    
    @Override
    public void setDescription(@Nullable final String description) {
        this.root.setDescription(description);
    }
    
    @Nullable
    @Override
    public String getDescription() {
        return this.root.getDescription();
    }
    
    @Override
    public void setStatus(@Nullable final SpanStatus status) {
        this.root.setStatus(status);
    }
    
    @Nullable
    @Override
    public SpanStatus getStatus() {
        return this.root.getStatus();
    }
    
    @Override
    public void setThrowable(@Nullable final Throwable throwable) {
        this.root.setThrowable(throwable);
    }
    
    @Nullable
    @Override
    public Throwable getThrowable() {
        return this.root.getThrowable();
    }
    
    @NotNull
    @Override
    public SpanContext getSpanContext() {
        return this.root.getSpanContext();
    }
    
    @Override
    public void setTag(@NotNull final String key, @NotNull final String value) {
        this.root.setTag(key, value);
    }
    
    @Nullable
    @Override
    public String getTag(@NotNull final String key) {
        return this.root.getTag(key);
    }
    
    @Override
    public boolean isFinished() {
        return this.root.isFinished();
    }
    
    @Override
    public void setData(@NotNull final String key, @NotNull final Object value) {
        this.root.setData(key, value);
    }
    
    @Nullable
    @Override
    public Object getData(@NotNull final String key) {
        return this.root.getData(key);
    }
    
    @Nullable
    public Map<String, Object> getData() {
        return this.root.getData();
    }
    
    @Nullable
    @Override
    public Boolean isSampled() {
        return this.root.isSampled();
    }
    
    @Override
    public void setName(@NotNull final String name) {
        this.name = name;
    }
    
    @NotNull
    @Override
    public String getName() {
        return this.name;
    }
    
    @Deprecated
    @ApiStatus.ScheduledForRemoval
    @Override
    public void setRequest(@Nullable final Request request) {
        this.request = request;
    }
    
    @Deprecated
    @ApiStatus.ScheduledForRemoval
    @Nullable
    @Override
    public Request getRequest() {
        return this.request;
    }
    
    @Deprecated
    @ApiStatus.ScheduledForRemoval
    @NotNull
    @Override
    public Contexts getContexts() {
        return this.contexts;
    }
    
    @NotNull
    @Override
    public List<Span> getSpans() {
        return this.children;
    }
    
    @Nullable
    @Override
    public Span getLatestActiveSpan() {
        final List<Span> spans = new ArrayList<Span>(this.children);
        if (!spans.isEmpty()) {
            for (int i = spans.size() - 1; i >= 0; --i) {
                if (!spans.get(i).isFinished()) {
                    return spans.get(i);
                }
            }
        }
        return null;
    }
    
    @NotNull
    @Override
    public SentryId getEventId() {
        return this.eventId;
    }
    
    @NotNull
    Span getRoot() {
        return this.root;
    }
    
    private static final class FinishStatus
    {
        static final FinishStatus NOT_FINISHED;
        private final boolean isFinishing;
        @Nullable
        private final SpanStatus spanStatus;
        
        @NotNull
        static FinishStatus finishing(@Nullable final SpanStatus finishStatus) {
            return new FinishStatus(true, finishStatus);
        }
        
        @NotNull
        private static FinishStatus notFinished() {
            return new FinishStatus(false, null);
        }
        
        private FinishStatus(final boolean isFinishing, @Nullable final SpanStatus spanStatus) {
            this.isFinishing = isFinishing;
            this.spanStatus = spanStatus;
        }
        
        static {
            NOT_FINISHED = notFinished();
        }
    }
}
