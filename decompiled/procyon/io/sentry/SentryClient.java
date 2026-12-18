// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.io.Closeable;
import java.util.Comparator;
import java.util.Collections;
import io.sentry.protocol.Contexts;
import java.util.Collection;
import java.util.Map;
import java.util.HashMap;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.TestOnly;
import io.sentry.hints.DiskFlushNotification;
import io.sentry.protocol.SentryTransaction;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import io.sentry.protocol.SentryId;
import io.sentry.util.ApplyScopeUtils;
import io.sentry.util.Objects;
import org.jetbrains.annotations.Nullable;
import java.util.Random;
import io.sentry.transport.ITransport;
import org.jetbrains.annotations.NotNull;

public final class SentryClient implements ISentryClient
{
    static final String SENTRY_PROTOCOL_VERSION = "7";
    private boolean enabled;
    @NotNull
    private final SentryOptions options;
    @NotNull
    private final ITransport transport;
    @Nullable
    private final Random random;
    @NotNull
    private final SortBreadcrumbsByDate sortBreadcrumbsByDate;
    
    @Override
    public boolean isEnabled() {
        return this.enabled;
    }
    
    SentryClient(@NotNull final SentryOptions options) {
        this.sortBreadcrumbsByDate = new SortBreadcrumbsByDate();
        this.options = Objects.requireNonNull(options, "SentryOptions is required.");
        this.enabled = true;
        ITransportFactory transportFactory = options.getTransportFactory();
        if (transportFactory instanceof NoOpTransportFactory) {
            transportFactory = new AsyncHttpTransportFactory();
            options.setTransportFactory(transportFactory);
        }
        final RequestDetailsResolver requestDetailsResolver = new RequestDetailsResolver(options);
        this.transport = transportFactory.create(options, requestDetailsResolver.resolve());
        this.random = ((options.getSampleRate() == null) ? null : new Random());
    }
    
    private boolean shouldApplyScopeData(@NotNull final SentryBaseEvent event, @Nullable final Object hint) {
        if (ApplyScopeUtils.shouldApplyScopeData(hint)) {
            return true;
        }
        this.options.getLogger().log(SentryLevel.DEBUG, "Event was cached so not applying scope: %s", event.getEventId());
        return false;
    }
    
    @NotNull
    @Override
    public SentryId captureEvent(@NotNull SentryEvent event, @Nullable final Scope scope, @Nullable final Object hint) {
        Objects.requireNonNull(event, "SentryEvent is required.");
        this.options.getLogger().log(SentryLevel.DEBUG, "Capturing event: %s", event.getEventId());
        if (this.shouldApplyScopeData(event, hint)) {
            event = this.applyScope(event, scope, hint);
            if (event == null) {
                this.options.getLogger().log(SentryLevel.DEBUG, "Event was dropped by applyScope", new Object[0]);
                return SentryId.EMPTY_ID;
            }
        }
        event = this.processEvent(event, hint, this.options.getEventProcessors());
        Session session = null;
        if (event != null) {
            session = this.updateSessionData(event, hint, scope);
            if (!this.sample()) {
                this.options.getLogger().log(SentryLevel.DEBUG, "Event %s was dropped due to sampling decision.", event.getEventId());
                event = null;
            }
        }
        if (event != null) {
            if (event.getThrowable() != null && this.options.containsIgnoredExceptionForType(event.getThrowable())) {
                this.options.getLogger().log(SentryLevel.DEBUG, "Event was dropped as the exception %s is ignored", event.getThrowable().getClass());
                return SentryId.EMPTY_ID;
            }
            event = this.executeBeforeSend(event, hint);
            if (event == null) {
                this.options.getLogger().log(SentryLevel.DEBUG, "Event was dropped by beforeSend", new Object[0]);
            }
        }
        SentryId sentryId = SentryId.EMPTY_ID;
        if (event != null && event.getEventId() != null) {
            sentryId = event.getEventId();
        }
        try {
            final TraceState traceState = (scope != null && scope.getTransaction() != null) ? scope.getTransaction().traceState() : null;
            final SentryEnvelope envelope = this.buildEnvelope(event, this.getAttachmentsFromScope(scope), session, traceState);
            if (envelope != null) {
                this.transport.send(envelope, hint);
            }
        }
        catch (final IOException e) {
            this.options.getLogger().log(SentryLevel.WARNING, e, "Capturing event %s failed.", sentryId);
            sentryId = SentryId.EMPTY_ID;
        }
        return sentryId;
    }
    
    @Nullable
    private List<Attachment> getAttachmentsFromScope(@Nullable final Scope scope) {
        if (scope != null) {
            return scope.getAttachments();
        }
        return null;
    }
    
    @Nullable
    private SentryEnvelope buildEnvelope(@Nullable final SentryBaseEvent event, @Nullable final List<Attachment> attachments, @Nullable final Session session, @Nullable final TraceState traceState) throws IOException {
        SentryId sentryId = null;
        final List<SentryEnvelopeItem> envelopeItems = new ArrayList<SentryEnvelopeItem>();
        if (event != null) {
            final SentryEnvelopeItem eventItem = SentryEnvelopeItem.fromEvent(this.options.getSerializer(), event);
            envelopeItems.add(eventItem);
            sentryId = event.getEventId();
        }
        if (session != null) {
            final SentryEnvelopeItem sessionItem = SentryEnvelopeItem.fromSession(this.options.getSerializer(), session);
            envelopeItems.add(sessionItem);
        }
        if (attachments != null) {
            for (final Attachment attachment : attachments) {
                final SentryEnvelopeItem attachmentItem = SentryEnvelopeItem.fromAttachment(attachment, this.options.getMaxAttachmentSize());
                envelopeItems.add(attachmentItem);
            }
        }
        if (!envelopeItems.isEmpty()) {
            final SentryEnvelopeHeader envelopeHeader = new SentryEnvelopeHeader(sentryId, this.options.getSdkVersion(), traceState);
            return new SentryEnvelope(envelopeHeader, envelopeItems);
        }
        return null;
    }
    
    @Nullable
    private SentryEvent processEvent(@NotNull SentryEvent event, @Nullable final Object hint, @NotNull final List<EventProcessor> eventProcessors) {
        for (final EventProcessor processor : eventProcessors) {
            try {
                event = processor.process(event, hint);
            }
            catch (final Throwable e) {
                this.options.getLogger().log(SentryLevel.ERROR, e, "An exception occurred while processing event by processor: %s", processor.getClass().getName());
            }
            if (event == null) {
                this.options.getLogger().log(SentryLevel.DEBUG, "Event was dropped by a processor: %s", processor.getClass().getName());
                break;
            }
        }
        return event;
    }
    
    @Nullable
    private SentryTransaction processTransaction(@NotNull SentryTransaction transaction, @Nullable final Object hint, @NotNull final List<EventProcessor> eventProcessors) {
        for (final EventProcessor processor : eventProcessors) {
            try {
                transaction = processor.process(transaction, hint);
            }
            catch (final Throwable e) {
                this.options.getLogger().log(SentryLevel.ERROR, e, "An exception occurred while processing transaction by processor: %s", processor.getClass().getName());
            }
            if (transaction == null) {
                this.options.getLogger().log(SentryLevel.DEBUG, "Transaction was dropped by a processor: %s", processor.getClass().getName());
                break;
            }
        }
        return transaction;
    }
    
    @Override
    public void captureUserFeedback(@NotNull final UserFeedback userFeedback) {
        Objects.requireNonNull(userFeedback, "SentryEvent is required.");
        if (SentryId.EMPTY_ID.equals(userFeedback.getEventId())) {
            this.options.getLogger().log(SentryLevel.WARNING, "Capturing userFeedback without a Sentry Id.", new Object[0]);
            return;
        }
        this.options.getLogger().log(SentryLevel.DEBUG, "Capturing userFeedback: %s", userFeedback.getEventId());
        try {
            final SentryEnvelope envelope = this.buildEnvelope(userFeedback);
            this.transport.send(envelope);
        }
        catch (final IOException e) {
            this.options.getLogger().log(SentryLevel.WARNING, e, "Capturing user feedback %s failed.", userFeedback.getEventId());
        }
    }
    
    @NotNull
    private SentryEnvelope buildEnvelope(@NotNull final UserFeedback userFeedback) {
        final List<SentryEnvelopeItem> envelopeItems = new ArrayList<SentryEnvelopeItem>();
        final SentryEnvelopeItem userFeedbackItem = SentryEnvelopeItem.fromUserFeedback(this.options.getSerializer(), userFeedback);
        envelopeItems.add(userFeedbackItem);
        final SentryEnvelopeHeader envelopeHeader = new SentryEnvelopeHeader(userFeedback.getEventId(), this.options.getSdkVersion());
        return new SentryEnvelope(envelopeHeader, envelopeItems);
    }
    
    @TestOnly
    @Nullable
    Session updateSessionData(@NotNull final SentryEvent event, @Nullable final Object hint, @Nullable final Scope scope) {
        Session clonedSession = null;
        if (ApplyScopeUtils.shouldApplyScopeData(hint)) {
            if (scope != null) {
                clonedSession = scope.withSession(session -> {
                    if (session != null) {
                        Session.State status = null;
                        if (event.isCrashed()) {
                            status = Session.State.Crashed;
                        }
                        boolean crashedOrErrored = false;
                        if (Session.State.Crashed == status || event.isErrored()) {
                            crashedOrErrored = true;
                        }
                        String userAgent = null;
                        if (event.getRequest() != null && event.getRequest().getHeaders() != null && event.getRequest().getHeaders().containsKey("user-agent")) {
                            userAgent = event.getRequest().getHeaders().get("user-agent");
                        }
                        if (session.update(status, userAgent, crashedOrErrored) && hint instanceof DiskFlushNotification) {
                            session.end();
                        }
                    }
                    else {
                        this.options.getLogger().log(SentryLevel.INFO, "Session is null on scope.withSession", new Object[0]);
                    }
                    return;
                });
            }
            else {
                this.options.getLogger().log(SentryLevel.INFO, "Scope is null on client.captureEvent", new Object[0]);
            }
        }
        return clonedSession;
    }
    
    @ApiStatus.Internal
    @Override
    public void captureSession(@NotNull final Session session, @Nullable final Object hint) {
        Objects.requireNonNull(session, "Session is required.");
        if (session.getRelease() == null || session.getRelease().isEmpty()) {
            this.options.getLogger().log(SentryLevel.WARNING, "Sessions can't be captured without setting a release.", new Object[0]);
            return;
        }
        SentryEnvelope envelope;
        try {
            envelope = SentryEnvelope.from(this.options.getSerializer(), session, this.options.getSdkVersion());
        }
        catch (final IOException e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Failed to capture session.", e);
            return;
        }
        this.captureEnvelope(envelope, hint);
    }
    
    @ApiStatus.Internal
    @NotNull
    @Override
    public SentryId captureEnvelope(@NotNull final SentryEnvelope envelope, @Nullable final Object hint) {
        Objects.requireNonNull(envelope, "SentryEnvelope is required.");
        try {
            this.transport.send(envelope, hint);
        }
        catch (final IOException e) {
            this.options.getLogger().log(SentryLevel.ERROR, "Failed to capture envelope.", e);
            return SentryId.EMPTY_ID;
        }
        final SentryId eventId = envelope.getHeader().getEventId();
        if (eventId != null) {
            return eventId;
        }
        return SentryId.EMPTY_ID;
    }
    
    @NotNull
    @Override
    public SentryId captureTransaction(@NotNull SentryTransaction transaction, @Nullable final TraceState traceState, @Nullable final Scope scope, @Nullable final Object hint) {
        Objects.requireNonNull(transaction, "Transaction is required.");
        this.options.getLogger().log(SentryLevel.DEBUG, "Capturing transaction: %s", transaction.getEventId());
        SentryId sentryId = SentryId.EMPTY_ID;
        if (transaction.getEventId() != null) {
            sentryId = transaction.getEventId();
        }
        if (this.shouldApplyScopeData(transaction, hint)) {
            transaction = this.applyScope(transaction, scope);
            if (transaction != null && scope != null) {
                transaction = this.processTransaction(transaction, hint, scope.getEventProcessors());
            }
            if (transaction == null) {
                this.options.getLogger().log(SentryLevel.DEBUG, "Transaction was dropped by applyScope", new Object[0]);
            }
        }
        if (transaction != null) {
            transaction = this.processTransaction(transaction, hint, this.options.getEventProcessors());
        }
        if (transaction == null) {
            this.options.getLogger().log(SentryLevel.DEBUG, "Transaction was dropped by Event processors.", new Object[0]);
            return SentryId.EMPTY_ID;
        }
        try {
            final SentryEnvelope envelope = this.buildEnvelope(transaction, this.filterForTransaction(this.getAttachmentsFromScope(scope)), null, traceState);
            if (envelope != null) {
                this.transport.send(envelope, hint);
            }
            else {
                sentryId = SentryId.EMPTY_ID;
            }
        }
        catch (final IOException e) {
            this.options.getLogger().log(SentryLevel.WARNING, e, "Capturing transaction %s failed.", sentryId);
            sentryId = SentryId.EMPTY_ID;
        }
        return sentryId;
    }
    
    @Nullable
    private List<Attachment> filterForTransaction(@Nullable final List<Attachment> attachments) {
        if (attachments == null) {
            return null;
        }
        final List<Attachment> attachmentsToSend = new ArrayList<Attachment>();
        for (final Attachment attachment : attachments) {
            if (attachment.isAddToTransactions()) {
                attachmentsToSend.add(attachment);
            }
        }
        return attachmentsToSend;
    }
    
    @Nullable
    private SentryEvent applyScope(@NotNull SentryEvent event, @Nullable final Scope scope, @Nullable final Object hint) {
        if (scope != null) {
            this.applyScope(event, scope);
            if (event.getTransaction() == null) {
                event.setTransaction(scope.getTransactionName());
            }
            if (event.getFingerprints() == null) {
                event.setFingerprints(scope.getFingerprint());
            }
            if (scope.getLevel() != null) {
                event.setLevel(scope.getLevel());
            }
            final ISpan span = scope.getSpan();
            if (event.getContexts().getTrace() == null && span != null) {
                event.getContexts().setTrace(span.getSpanContext());
            }
            event = this.processEvent(event, hint, scope.getEventProcessors());
        }
        return event;
    }
    
    @NotNull
    private <T extends SentryBaseEvent> T applyScope(@NotNull final T sentryBaseEvent, @Nullable final Scope scope) {
        if (scope != null) {
            if (sentryBaseEvent.getRequest() == null) {
                sentryBaseEvent.setRequest(scope.getRequest());
            }
            if (sentryBaseEvent.getUser() == null) {
                sentryBaseEvent.setUser(scope.getUser());
            }
            if (sentryBaseEvent.getTags() == null) {
                sentryBaseEvent.setTags(new HashMap<String, String>(scope.getTags()));
            }
            else {
                for (final Map.Entry<String, String> item : scope.getTags().entrySet()) {
                    if (!sentryBaseEvent.getTags().containsKey(item.getKey())) {
                        sentryBaseEvent.getTags().put(item.getKey(), item.getValue());
                    }
                }
            }
            if (sentryBaseEvent.getBreadcrumbs() == null) {
                sentryBaseEvent.setBreadcrumbs(new ArrayList<Breadcrumb>(scope.getBreadcrumbs()));
            }
            else {
                this.sortBreadcrumbsByDate(sentryBaseEvent, scope.getBreadcrumbs());
            }
            if (sentryBaseEvent.getExtras() == null) {
                sentryBaseEvent.setExtras(new HashMap<String, Object>(scope.getExtras()));
            }
            else {
                for (final Map.Entry<String, Object> item2 : scope.getExtras().entrySet()) {
                    if (!sentryBaseEvent.getExtras().containsKey(item2.getKey())) {
                        sentryBaseEvent.getExtras().put(item2.getKey(), item2.getValue());
                    }
                }
            }
            final Contexts contexts = sentryBaseEvent.getContexts();
            for (final Map.Entry<String, Object> entry : new Contexts(scope.getContexts()).entrySet()) {
                if (!contexts.containsKey(entry.getKey())) {
                    contexts.put(entry.getKey(), entry.getValue());
                }
            }
        }
        return sentryBaseEvent;
    }
    
    private void sortBreadcrumbsByDate(@NotNull final SentryBaseEvent event, @NotNull final Collection<Breadcrumb> breadcrumbs) {
        final List<Breadcrumb> sortedBreadcrumbs = event.getBreadcrumbs();
        if (sortedBreadcrumbs != null && !breadcrumbs.isEmpty()) {
            sortedBreadcrumbs.addAll(breadcrumbs);
            Collections.sort(sortedBreadcrumbs, this.sortBreadcrumbsByDate);
        }
    }
    
    @Nullable
    private SentryEvent executeBeforeSend(@NotNull SentryEvent event, @Nullable final Object hint) {
        final SentryOptions.BeforeSendCallback beforeSend = this.options.getBeforeSend();
        if (beforeSend != null) {
            try {
                event = beforeSend.execute(event, hint);
            }
            catch (final Exception e) {
                this.options.getLogger().log(SentryLevel.ERROR, "The BeforeSend callback threw an exception. It will be added as breadcrumb and continue.", e);
                final Breadcrumb breadcrumb = new Breadcrumb();
                breadcrumb.setMessage("BeforeSend callback failed.");
                breadcrumb.setCategory("SentryClient");
                breadcrumb.setLevel(SentryLevel.ERROR);
                if (e.getMessage() != null) {
                    breadcrumb.setData("sentry:message", e.getMessage());
                }
                event.addBreadcrumb(breadcrumb);
            }
        }
        return event;
    }
    
    @Override
    public void close() {
        this.options.getLogger().log(SentryLevel.INFO, "Closing SentryClient.", new Object[0]);
        try {
            this.flush(this.options.getShutdownTimeout());
            this.transport.close();
        }
        catch (final IOException e) {
            this.options.getLogger().log(SentryLevel.WARNING, "Failed to close the connection to the Sentry Server.", e);
        }
        for (final EventProcessor eventProcessor : this.options.getEventProcessors()) {
            if (eventProcessor instanceof Closeable) {
                try {
                    ((Closeable)eventProcessor).close();
                }
                catch (final IOException e2) {
                    this.options.getLogger().log(SentryLevel.WARNING, "Failed to close the event processor {}.", eventProcessor, e2);
                }
            }
        }
        this.enabled = false;
    }
    
    @Override
    public void flush(final long timeoutMillis) {
        this.transport.flush(timeoutMillis);
    }
    
    private boolean sample() {
        if (this.options.getSampleRate() != null && this.random != null) {
            final double sampling = this.options.getSampleRate();
            return sampling >= this.random.nextDouble();
        }
        return true;
    }
    
    private static final class SortBreadcrumbsByDate implements Comparator<Breadcrumb>
    {
        @Override
        public int compare(@NotNull final Breadcrumb b1, @NotNull final Breadcrumb b2) {
            return b1.getTimestamp().compareTo(b2.getTimestamp());
        }
    }
}
