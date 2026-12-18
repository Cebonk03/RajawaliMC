package io.sentry;

import io.sentry.protocol.Contexts;
import io.sentry.protocol.Request;
import io.sentry.protocol.SentryId;
import io.sentry.protocol.SentryTransaction;
import io.sentry.protocol.User;
import io.sentry.util.Objects;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicReference;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.ApiStatus.ScheduledForRemoval;

@Internal
public final class SentryTracer implements ITransaction {
   @NotNull
   private final SentryId eventId = new SentryId();
   @NotNull
   private final Span root;
   @NotNull
   private final List<Span> children = new CopyOnWriteArrayList<>();
   @NotNull
   private final IHub hub;
   @NotNull
   private final Contexts contexts = new Contexts();
   @Nullable
   private Request request;
   @NotNull
   private String name;
   private final boolean waitForChildren;
   @NotNull
   private SentryTracer.FinishStatus finishStatus = SentryTracer.FinishStatus.NOT_FINISHED;
   @Nullable
   private final TransactionFinishedCallback transactionFinishedCallback;
   @Nullable
   private TraceState traceState;

   public SentryTracer(@NotNull TransactionContext context, @NotNull IHub hub) {
      this(context, hub, null);
   }

   public SentryTracer(
      @NotNull TransactionContext context, @NotNull IHub hub, boolean waitForChildren, @Nullable TransactionFinishedCallback transactionFinishedCallback
   ) {
      this(context, hub, null, waitForChildren, transactionFinishedCallback);
   }

   SentryTracer(@NotNull TransactionContext context, @NotNull IHub hub, @Nullable Date startTimestamp) {
      this(context, hub, startTimestamp, false, null);
   }

   SentryTracer(
      @NotNull TransactionContext context,
      @NotNull IHub hub,
      @Nullable Date startTimestamp,
      boolean waitForChildren,
      @Nullable TransactionFinishedCallback transactionFinishedCallback
   ) {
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
   ISpan startChild(@NotNull SpanId parentSpanId, @NotNull String operation, @Nullable String description) {
      ISpan span = this.createChild(parentSpanId, operation);
      span.setDescription(description);
      return span;
   }

   @NotNull
   ISpan startChild(@NotNull SpanId parentSpanId, @NotNull String operation, @Nullable String description, @Nullable Date timestamp) {
      return this.createChild(parentSpanId, operation, description, timestamp);
   }

   @NotNull
   private ISpan createChild(@NotNull SpanId parentSpanId, @NotNull String operation) {
      return this.createChild(parentSpanId, operation, null, null);
   }

   @NotNull
   private ISpan createChild(@NotNull SpanId parentSpanId, @NotNull String operation, @Nullable String description, @Nullable Date timestamp) {
      Objects.requireNonNull(parentSpanId, "parentSpanId is required");
      Objects.requireNonNull(operation, "operation is required");
      Span span = new Span(this.root.getTraceId(), parentSpanId, this, operation, this.hub, timestamp, __ -> {
         SentryTracer.FinishStatus finishStatus = this.finishStatus;
         if (finishStatus.isFinishing) {
            this.finish(finishStatus.spanStatus);
         }
      });
      span.setDescription(description);
      this.children.add(span);
      return span;
   }

   @NotNull
   @Override
   public ISpan startChild(@NotNull String operation) {
      return this.startChild(operation, (String)null);
   }

   @NotNull
   @Override
   public ISpan startChild(@NotNull String operation, @Nullable String description, @Nullable Date timestamp) {
      return this.createChild(operation, description, timestamp);
   }

   @NotNull
   @Override
   public ISpan startChild(@NotNull String operation, @Nullable String description) {
      return this.createChild(operation, description, null);
   }

   @NotNull
   private ISpan createChild(@NotNull String operation, @Nullable String description, @Nullable Date timestamp) {
      if (this.children.size() < this.hub.getOptions().getMaxSpans()) {
         return this.root.startChild(operation, description, timestamp);
      }

      this.hub
         .getOptions()
         .getLogger()
         .log(SentryLevel.WARNING, "Span operation: %s, description: %s dropped due to limit reached. Returning NoOpSpan.", operation, description);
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
   public void finish(@Nullable SpanStatus status) {
      this.finishStatus = SentryTracer.FinishStatus.finishing(status);
      if (!this.root.isFinished() && (!this.waitForChildren || this.hasAllChildrenFinished())) {
         this.root.finish(this.finishStatus.spanStatus);
         Date finishTimestamp = this.root.getTimestamp();
         if (finishTimestamp == null) {
            this.hub
               .getOptions()
               .getLogger()
               .log(
                  SentryLevel.WARNING,
                  "Root span - op: %s, description: %s - has no timestamp set, when finishing unfinished spans.",
                  this.root.getOperation(),
                  this.root.getDescription()
               );
            finishTimestamp = DateUtils.getCurrentDateTime();
         }

         for (Span child : this.children) {
            if (!child.isFinished()) {
               child.finish(SpanStatus.DEADLINE_EXCEEDED, finishTimestamp);
            }
         }

         this.hub.configureScope(scope -> scope.withTransaction(transaction -> {
            if (transaction == this) {
               scope.clearTransaction();
            }
         }));
         SentryTransaction transaction = new SentryTransaction(this);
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
               AtomicReference<User> userAtomicReference = new AtomicReference<>();
               this.hub.configureScope(scope -> userAtomicReference.set(scope.getUser()));
               this.traceState = new TraceState(this, userAtomicReference.get(), this.hub.getOptions());
            }

            return this.traceState;
         }
      } else {
         return null;
      }
   }

   @Nullable
   @Override
   public TraceStateHeader toTraceStateHeader() {
      TraceState traceState = this.traceState();
      return this.hub.getOptions().isTraceSampling() && traceState != null
         ? TraceStateHeader.fromTraceState(traceState, this.hub.getOptions().getSerializer(), this.hub.getOptions().getLogger())
         : null;
   }

   private boolean hasAllChildrenFinished() {
      List<Span> spans = new ArrayList<>(this.children);
      if (!spans.isEmpty()) {
         for (Span span : spans) {
            if (!span.isFinished()) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public void setOperation(@NotNull String operation) {
      this.root.setOperation(operation);
   }

   @NotNull
   @Override
   public String getOperation() {
      return this.root.getOperation();
   }

   @Override
   public void setDescription(@Nullable String description) {
      this.root.setDescription(description);
   }

   @Nullable
   @Override
   public String getDescription() {
      return this.root.getDescription();
   }

   @Override
   public void setStatus(@Nullable SpanStatus status) {
      this.root.setStatus(status);
   }

   @Nullable
   @Override
   public SpanStatus getStatus() {
      return this.root.getStatus();
   }

   @Override
   public void setThrowable(@Nullable Throwable throwable) {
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
   public void setTag(@NotNull String key, @NotNull String value) {
      this.root.setTag(key, value);
   }

   @Nullable
   @Override
   public String getTag(@NotNull String key) {
      return this.root.getTag(key);
   }

   @Override
   public boolean isFinished() {
      return this.root.isFinished();
   }

   @Override
   public void setData(@NotNull String key, @NotNull Object value) {
      this.root.setData(key, value);
   }

   @Nullable
   @Override
   public Object getData(@NotNull String key) {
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
   public void setName(@NotNull String name) {
      this.name = name;
   }

   @NotNull
   @Override
   public String getName() {
      return this.name;
   }

   @Deprecated
   @ScheduledForRemoval
   @Override
   public void setRequest(@Nullable Request request) {
      this.request = request;
   }

   @Deprecated
   @ScheduledForRemoval
   @Nullable
   @Override
   public Request getRequest() {
      return this.request;
   }

   @Deprecated
   @ScheduledForRemoval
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
      List<Span> spans = new ArrayList<>(this.children);
      if (!spans.isEmpty()) {
         for (int i = spans.size() - 1; i >= 0; i--) {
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

   private static final class FinishStatus {
      static final SentryTracer.FinishStatus NOT_FINISHED = notFinished();
      private final boolean isFinishing;
      @Nullable
      private final SpanStatus spanStatus;

      @NotNull
      static SentryTracer.FinishStatus finishing(@Nullable SpanStatus finishStatus) {
         return new SentryTracer.FinishStatus(true, finishStatus);
      }

      @NotNull
      private static SentryTracer.FinishStatus notFinished() {
         return new SentryTracer.FinishStatus(false, null);
      }

      private FinishStatus(boolean isFinishing, @Nullable SpanStatus spanStatus) {
         this.isFinishing = isFinishing;
         this.spanStatus = spanStatus;
      }
   }
}
