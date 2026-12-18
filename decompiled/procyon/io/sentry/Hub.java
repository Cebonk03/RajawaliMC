// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.Date;
import io.sentry.protocol.SentryTransaction;
import java.util.List;
import io.sentry.protocol.User;
import java.util.Iterator;
import java.io.Closeable;
import io.sentry.hints.SessionStartHint;
import io.sentry.hints.SessionEndHint;
import io.sentry.util.ExceptionUtils;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import io.sentry.util.Objects;
import java.util.Collections;
import java.util.WeakHashMap;
import io.sentry.util.Pair;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import io.sentry.protocol.SentryId;

public final class Hub implements IHub
{
    @NotNull
    private volatile SentryId lastEventId;
    @NotNull
    private final SentryOptions options;
    private volatile boolean isEnabled;
    @NotNull
    private final Stack stack;
    @NotNull
    private final TracesSampler tracesSampler;
    @NotNull
    private final Map<Throwable, Pair<ISpan, String>> throwableToSpan;
    
    public Hub(@NotNull final SentryOptions options) {
        this(options, createRootStackItem(options));
    }
    
    private Hub(@NotNull final SentryOptions options, @NotNull final Stack stack) {
        this.throwableToSpan = Collections.synchronizedMap(new WeakHashMap<Throwable, Pair<ISpan, String>>());
        validateOptions(options);
        this.options = options;
        this.tracesSampler = new TracesSampler(options);
        this.stack = stack;
        this.lastEventId = SentryId.EMPTY_ID;
        this.isEnabled = true;
    }
    
    private Hub(@NotNull final SentryOptions options, @NotNull final Stack.StackItem rootStackItem) {
        this(options, new Stack(options.getLogger(), rootStackItem));
    }
    
    private static void validateOptions(@NotNull final SentryOptions options) {
        Objects.requireNonNull(options, "SentryOptions is required.");
        if (options.getDsn() == null || options.getDsn().isEmpty()) {
            throw new IllegalArgumentException("Hub requires a DSN to be instantiated. Considering using the NoOpHub is no DSN is available.");
        }
    }
    
    private static Stack.StackItem createRootStackItem(@NotNull final SentryOptions options) {
        validateOptions(options);
        final Scope scope = new Scope(options);
        final ISentryClient client = new SentryClient(options);
        return new Stack.StackItem(options, client, scope);
    }
    
    @Override
    public boolean isEnabled() {
        return this.isEnabled;
    }
    
    @NotNull
    @Override
    public SentryId captureEvent(@NotNull final SentryEvent event, @Nullable final Object hint) {
        SentryId sentryId = SentryId.EMPTY_ID;
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'captureEvent' call is a no-op.", new Object[0]);
        }
        else if (event == null) {
            this.options.getLogger().log(SentryLevel.WARNING, "captureEvent called with null parameter.", new Object[0]);
        }
        else {
            try {
                this.assignTraceContext(event);
                final Stack.StackItem item = this.stack.peek();
                sentryId = item.getClient().captureEvent(event, item.getScope(), hint);
                this.lastEventId = sentryId;
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "Error while capturing event with id: " + event.getEventId(), e);
            }
        }
        return sentryId;
    }
    
    @NotNull
    @Override
    public SentryId captureMessage(@NotNull final String message, @NotNull final SentryLevel level) {
        SentryId sentryId = SentryId.EMPTY_ID;
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'captureMessage' call is a no-op.", new Object[0]);
        }
        else if (message == null) {
            this.options.getLogger().log(SentryLevel.WARNING, "captureMessage called with null parameter.", new Object[0]);
        }
        else {
            try {
                final Stack.StackItem item = this.stack.peek();
                sentryId = item.getClient().captureMessage(message, level, item.getScope());
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "Error while capturing message: " + message, e);
            }
        }
        return this.lastEventId = sentryId;
    }
    
    @ApiStatus.Internal
    @NotNull
    @Override
    public SentryId captureEnvelope(@NotNull final SentryEnvelope envelope, @Nullable final Object hint) {
        Objects.requireNonNull(envelope, "SentryEnvelope is required.");
        SentryId sentryId = SentryId.EMPTY_ID;
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'captureEnvelope' call is a no-op.", new Object[0]);
        }
        else {
            try {
                final SentryId capturedEnvelopeId = this.stack.peek().getClient().captureEnvelope(envelope, hint);
                if (capturedEnvelopeId != null) {
                    sentryId = capturedEnvelopeId;
                }
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "Error while capturing envelope.", e);
            }
        }
        return sentryId;
    }
    
    @NotNull
    @Override
    public SentryId captureException(@NotNull final Throwable throwable, @Nullable final Object hint) {
        SentryId sentryId = SentryId.EMPTY_ID;
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'captureException' call is a no-op.", new Object[0]);
        }
        else if (throwable == null) {
            this.options.getLogger().log(SentryLevel.WARNING, "captureException called with null parameter.", new Object[0]);
        }
        else {
            try {
                final Stack.StackItem item = this.stack.peek();
                final SentryEvent event = new SentryEvent(throwable);
                this.assignTraceContext(event);
                sentryId = item.getClient().captureEvent(event, item.getScope(), hint);
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "Error while capturing exception: " + throwable.getMessage(), e);
            }
        }
        return this.lastEventId = sentryId;
    }
    
    private void assignTraceContext(@NotNull final SentryEvent event) {
        if (this.options.isTracingEnabled() && event.getThrowable() != null) {
            final Pair<ISpan, String> pair = this.throwableToSpan.get(ExceptionUtils.findRootCause(event.getThrowable()));
            if (pair != null) {
                final ISpan span = pair.getFirst();
                if (event.getContexts().getTrace() == null && span != null) {
                    event.getContexts().setTrace(span.getSpanContext());
                }
                final String transactionName = pair.getSecond();
                if (event.getTransaction() == null && transactionName != null) {
                    event.setTransaction(transactionName);
                }
            }
        }
    }
    
    @Override
    public void captureUserFeedback(@NotNull final UserFeedback userFeedback) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'captureUserFeedback' call is a no-op.", new Object[0]);
        }
        else {
            try {
                final Stack.StackItem item = this.stack.peek();
                item.getClient().captureUserFeedback(userFeedback);
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "Error while capturing captureUserFeedback: " + userFeedback.toString(), e);
            }
        }
    }
    
    @Override
    public void startSession() {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'startSession' call is a no-op.", new Object[0]);
        }
        else {
            final Stack.StackItem item = this.stack.peek();
            final Scope.SessionPair pair = item.getScope().startSession();
            if (pair != null) {
                if (pair.getPrevious() != null) {
                    item.getClient().captureSession(pair.getPrevious(), new SessionEndHint());
                }
                item.getClient().captureSession(pair.getCurrent(), new SessionStartHint());
            }
            else {
                this.options.getLogger().log(SentryLevel.WARNING, "Session could not be started.", new Object[0]);
            }
        }
    }
    
    @Override
    public void endSession() {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'endSession' call is a no-op.", new Object[0]);
        }
        else {
            final Stack.StackItem item = this.stack.peek();
            final Session previousSession = item.getScope().endSession();
            if (previousSession != null) {
                item.getClient().captureSession(previousSession, new SessionEndHint());
            }
        }
    }
    
    @Override
    public void close() {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'close' call is a no-op.", new Object[0]);
        }
        else {
            try {
                for (final Integration integration : this.options.getIntegrations()) {
                    if (integration instanceof Closeable) {
                        ((Closeable)integration).close();
                    }
                }
                this.options.getExecutorService().close(this.options.getShutdownTimeout());
                final Stack.StackItem item = this.stack.peek();
                item.getClient().close();
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "Error while closing the Hub.", e);
            }
            this.isEnabled = false;
        }
    }
    
    @Override
    public void addBreadcrumb(@NotNull final Breadcrumb breadcrumb, @Nullable final Object hint) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'addBreadcrumb' call is a no-op.", new Object[0]);
        }
        else if (breadcrumb == null) {
            this.options.getLogger().log(SentryLevel.WARNING, "addBreadcrumb called with null parameter.", new Object[0]);
        }
        else {
            this.stack.peek().getScope().addBreadcrumb(breadcrumb, hint);
        }
    }
    
    @Override
    public void setLevel(@Nullable final SentryLevel level) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'setLevel' call is a no-op.", new Object[0]);
        }
        else {
            this.stack.peek().getScope().setLevel(level);
        }
    }
    
    @Override
    public void setTransaction(@Nullable final String transaction) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'setTransaction' call is a no-op.", new Object[0]);
        }
        else if (transaction != null) {
            this.stack.peek().getScope().setTransaction(transaction);
        }
        else {
            this.options.getLogger().log(SentryLevel.WARNING, "Transaction cannot be null", new Object[0]);
        }
    }
    
    @Override
    public void setUser(@Nullable final User user) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'setUser' call is a no-op.", new Object[0]);
        }
        else {
            this.stack.peek().getScope().setUser(user);
        }
    }
    
    @Override
    public void setFingerprint(@NotNull final List<String> fingerprint) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'setFingerprint' call is a no-op.", new Object[0]);
        }
        else if (fingerprint == null) {
            this.options.getLogger().log(SentryLevel.WARNING, "setFingerprint called with null parameter.", new Object[0]);
        }
        else {
            this.stack.peek().getScope().setFingerprint(fingerprint);
        }
    }
    
    @Override
    public void clearBreadcrumbs() {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'clearBreadcrumbs' call is a no-op.", new Object[0]);
        }
        else {
            this.stack.peek().getScope().clearBreadcrumbs();
        }
    }
    
    @Override
    public void setTag(@NotNull final String key, @NotNull final String value) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'setTag' call is a no-op.", new Object[0]);
        }
        else if (key == null || value == null) {
            this.options.getLogger().log(SentryLevel.WARNING, "setTag called with null parameter.", new Object[0]);
        }
        else {
            this.stack.peek().getScope().setTag(key, value);
        }
    }
    
    @Override
    public void removeTag(@NotNull final String key) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'removeTag' call is a no-op.", new Object[0]);
        }
        else if (key == null) {
            this.options.getLogger().log(SentryLevel.WARNING, "removeTag called with null parameter.", new Object[0]);
        }
        else {
            this.stack.peek().getScope().removeTag(key);
        }
    }
    
    @Override
    public void setExtra(@NotNull final String key, @NotNull final String value) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'setExtra' call is a no-op.", new Object[0]);
        }
        else if (key == null || value == null) {
            this.options.getLogger().log(SentryLevel.WARNING, "setExtra called with null parameter.", new Object[0]);
        }
        else {
            this.stack.peek().getScope().setExtra(key, value);
        }
    }
    
    @Override
    public void removeExtra(@NotNull final String key) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'removeExtra' call is a no-op.", new Object[0]);
        }
        else if (key == null) {
            this.options.getLogger().log(SentryLevel.WARNING, "removeExtra called with null parameter.", new Object[0]);
        }
        else {
            this.stack.peek().getScope().removeExtra(key);
        }
    }
    
    @NotNull
    @Override
    public SentryId getLastEventId() {
        return this.lastEventId;
    }
    
    @Override
    public void pushScope() {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'pushScope' call is a no-op.", new Object[0]);
        }
        else {
            final Stack.StackItem item = this.stack.peek();
            final Stack.StackItem newItem = new Stack.StackItem(this.options, item.getClient(), new Scope(item.getScope()));
            this.stack.push(newItem);
        }
    }
    
    @NotNull
    @Override
    public SentryOptions getOptions() {
        return this.stack.peek().getOptions();
    }
    
    @Nullable
    @Override
    public Boolean isCrashedLastRun() {
        return SentryCrashLastRunState.getInstance().isCrashedLastRun(this.options.getCacheDirPath(), !this.options.isEnableAutoSessionTracking());
    }
    
    @Override
    public void popScope() {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'popScope' call is a no-op.", new Object[0]);
        }
        else {
            this.stack.pop();
        }
    }
    
    @Override
    public void withScope(@NotNull final ScopeCallback callback) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'withScope' call is a no-op.", new Object[0]);
        }
        else {
            this.pushScope();
            try {
                callback.run(this.stack.peek().getScope());
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "Error in the 'withScope' callback.", e);
            }
            this.popScope();
        }
    }
    
    @Override
    public void configureScope(@NotNull final ScopeCallback callback) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'configureScope' call is a no-op.", new Object[0]);
        }
        else {
            try {
                callback.run(this.stack.peek().getScope());
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "Error in the 'configureScope' callback.", e);
            }
        }
    }
    
    @Override
    public void bindClient(@NotNull final ISentryClient client) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'bindClient' call is a no-op.", new Object[0]);
        }
        else {
            final Stack.StackItem item = this.stack.peek();
            if (client != null) {
                this.options.getLogger().log(SentryLevel.DEBUG, "New client bound to scope.", new Object[0]);
                item.setClient(client);
            }
            else {
                this.options.getLogger().log(SentryLevel.DEBUG, "NoOp client bound to scope.", new Object[0]);
                item.setClient(NoOpSentryClient.getInstance());
            }
        }
    }
    
    @Override
    public void flush(final long timeoutMillis) {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'flush' call is a no-op.", new Object[0]);
        }
        else {
            try {
                this.stack.peek().getClient().flush(timeoutMillis);
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "Error in the 'client.flush'.", e);
            }
        }
    }
    
    @NotNull
    @Override
    public IHub clone() {
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Disabled Hub cloned.", new Object[0]);
        }
        return new Hub(this.options, new Stack(this.stack));
    }
    
    @ApiStatus.Internal
    @NotNull
    @Override
    public SentryId captureTransaction(@NotNull final SentryTransaction transaction, @Nullable final TraceState traceState, @Nullable final Object hint) {
        Objects.requireNonNull(transaction, "transaction is required");
        SentryId sentryId = SentryId.EMPTY_ID;
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'captureTransaction' call is a no-op.", new Object[0]);
        }
        else if (!transaction.isFinished()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Transaction: %s is not finished and this 'captureTransaction' call is a no-op.", transaction.getEventId());
        }
        else if (!Boolean.TRUE.equals(transaction.isSampled())) {
            this.options.getLogger().log(SentryLevel.DEBUG, "Transaction %s was dropped due to sampling decision.", transaction.getEventId());
        }
        else {
            Stack.StackItem item = null;
            try {
                item = this.stack.peek();
                sentryId = item.getClient().captureTransaction(transaction, traceState, item.getScope(), hint);
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "Error while capturing transaction with id: " + transaction.getEventId(), e);
            }
        }
        return sentryId;
    }
    
    @NotNull
    @Override
    public ITransaction startTransaction(@NotNull final TransactionContext transactionContext, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope) {
        return this.createTransaction(transactionContext, customSamplingContext, bindToScope, null, false, null);
    }
    
    @ApiStatus.Internal
    @NotNull
    @Override
    public ITransaction startTransaction(@NotNull final TransactionContext transactionContext, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope, @Nullable final Date startTimestamp) {
        return this.createTransaction(transactionContext, customSamplingContext, bindToScope, startTimestamp, false, null);
    }
    
    @ApiStatus.Internal
    @NotNull
    @Override
    public ITransaction startTransaction(@NotNull final TransactionContext transactionContexts, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope, @Nullable final Date startTimestamp, final boolean waitForChildren, @Nullable final TransactionFinishedCallback transactionFinishedCallback) {
        return this.createTransaction(transactionContexts, customSamplingContext, bindToScope, startTimestamp, waitForChildren, transactionFinishedCallback);
    }
    
    @NotNull
    private ITransaction createTransaction(@NotNull final TransactionContext transactionContext, @Nullable final CustomSamplingContext customSamplingContext, final boolean bindToScope, @Nullable final Date startTimestamp, final boolean waitForChildren, @Nullable final TransactionFinishedCallback transactionFinishedCallback) {
        Objects.requireNonNull(transactionContext, "transactionContext is required");
        ITransaction transaction;
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'startTransaction' returns a no-op.", new Object[0]);
            transaction = NoOpTransaction.getInstance();
        }
        else if (!this.options.isTracingEnabled()) {
            this.options.getLogger().log(SentryLevel.INFO, "Tracing is disabled and this 'startTransaction' returns a no-op.", new Object[0]);
            transaction = NoOpTransaction.getInstance();
        }
        else {
            final SamplingContext samplingContext = new SamplingContext(transactionContext, customSamplingContext);
            final boolean samplingDecision = this.tracesSampler.sample(samplingContext);
            transactionContext.setSampled(samplingDecision);
            transaction = new SentryTracer(transactionContext, this, startTimestamp, waitForChildren, transactionFinishedCallback);
        }
        if (bindToScope) {
            this.configureScope(scope -> scope.setTransaction(transaction));
        }
        return transaction;
    }
    
    @Nullable
    @Override
    public SentryTraceHeader traceHeaders() {
        SentryTraceHeader traceHeader = null;
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'traceHeaders' call is a no-op.", new Object[0]);
        }
        else {
            final ISpan span = this.stack.peek().getScope().getSpan();
            if (span != null) {
                traceHeader = span.toSentryTrace();
            }
        }
        return traceHeader;
    }
    
    @Nullable
    @Override
    public ISpan getSpan() {
        ISpan span = null;
        if (!this.isEnabled()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Instance is disabled and this 'getSpan' call is a no-op.", new Object[0]);
        }
        else {
            span = this.stack.peek().getScope().getSpan();
        }
        return span;
    }
    
    @ApiStatus.Internal
    @Override
    public void setSpanContext(@NotNull final Throwable throwable, @NotNull final ISpan span, @NotNull final String transactionName) {
        Objects.requireNonNull(throwable, "throwable is required");
        Objects.requireNonNull(span, "span is required");
        Objects.requireNonNull(transactionName, "transactionName is required");
        final Throwable rootCause = ExceptionUtils.findRootCause(throwable);
        if (!this.throwableToSpan.containsKey(rootCause)) {
            this.throwableToSpan.put(rootCause, new Pair<ISpan, String>(span, transactionName));
        }
    }
    
    @Nullable
    SpanContext getSpanContext(@NotNull final Throwable throwable) {
        Objects.requireNonNull(throwable, "throwable is required");
        final Throwable rootCause = ExceptionUtils.findRootCause(throwable);
        final Pair<ISpan, String> pair = this.throwableToSpan.get(rootCause);
        if (pair != null) {
            final ISpan span = pair.getFirst();
            if (span != null) {
                return span.getSpanContext();
            }
        }
        return null;
    }
}
