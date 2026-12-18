// 
// Decompiled by Procyon v0.6.0
// 

package io.sentry;

import java.util.HashMap;
import org.jetbrains.annotations.ApiStatus;
import io.sentry.util.CollectionUtils;
import java.util.Iterator;
import java.util.Collection;
import io.sentry.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.ArrayList;
import io.sentry.protocol.Contexts;
import java.util.Map;
import java.util.Queue;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import io.sentry.protocol.Request;
import io.sentry.protocol.User;
import org.jetbrains.annotations.Nullable;

public final class Scope
{
    @Nullable
    private SentryLevel level;
    @Nullable
    private ITransaction transaction;
    @Nullable
    private String transactionName;
    @Nullable
    private User user;
    @Nullable
    private Request request;
    @NotNull
    private List<String> fingerprint;
    @NotNull
    private Queue<Breadcrumb> breadcrumbs;
    @NotNull
    private Map<String, String> tags;
    @NotNull
    private Map<String, Object> extra;
    @NotNull
    private List<EventProcessor> eventProcessors;
    @NotNull
    private final SentryOptions options;
    @Nullable
    private volatile Session session;
    @NotNull
    private final Object sessionLock;
    @NotNull
    private final Object transactionLock;
    @NotNull
    private Contexts contexts;
    @NotNull
    private List<Attachment> attachments;
    
    public Scope(@NotNull final SentryOptions options) {
        this.fingerprint = new ArrayList<String>();
        this.tags = new ConcurrentHashMap<String, String>();
        this.extra = new ConcurrentHashMap<String, Object>();
        this.eventProcessors = new CopyOnWriteArrayList<EventProcessor>();
        this.sessionLock = new Object();
        this.transactionLock = new Object();
        this.contexts = new Contexts();
        this.attachments = new CopyOnWriteArrayList<Attachment>();
        this.options = Objects.requireNonNull(options, "SentryOptions is required.");
        this.breadcrumbs = this.createBreadcrumbsList(this.options.getMaxBreadcrumbs());
    }
    
    Scope(@NotNull final Scope scope) {
        this.fingerprint = new ArrayList<String>();
        this.tags = new ConcurrentHashMap<String, String>();
        this.extra = new ConcurrentHashMap<String, Object>();
        this.eventProcessors = new CopyOnWriteArrayList<EventProcessor>();
        this.sessionLock = new Object();
        this.transactionLock = new Object();
        this.contexts = new Contexts();
        this.attachments = new CopyOnWriteArrayList<Attachment>();
        this.transaction = scope.transaction;
        this.transactionName = scope.transactionName;
        this.session = scope.session;
        this.options = scope.options;
        this.level = scope.level;
        final User userRef = scope.user;
        this.user = ((userRef != null) ? new User(userRef) : null);
        final Request requestRef = scope.request;
        this.request = ((requestRef != null) ? new Request(requestRef) : null);
        this.fingerprint = new ArrayList<String>(scope.fingerprint);
        this.eventProcessors = new CopyOnWriteArrayList<EventProcessor>(scope.eventProcessors);
        final Queue<Breadcrumb> breadcrumbsRef = scope.breadcrumbs;
        final Queue<Breadcrumb> breadcrumbsClone = this.createBreadcrumbsList(scope.options.getMaxBreadcrumbs());
        for (final Breadcrumb item : breadcrumbsRef) {
            final Breadcrumb breadcrumbClone = new Breadcrumb(item);
            breadcrumbsClone.add(breadcrumbClone);
        }
        this.breadcrumbs = breadcrumbsClone;
        final Map<String, String> tagsRef = scope.tags;
        final Map<String, String> tagsClone = new ConcurrentHashMap<String, String>();
        for (final Map.Entry<String, String> item2 : tagsRef.entrySet()) {
            if (item2 != null) {
                tagsClone.put(item2.getKey(), item2.getValue());
            }
        }
        this.tags = tagsClone;
        final Map<String, Object> extraRef = scope.extra;
        final Map<String, Object> extraClone = new ConcurrentHashMap<String, Object>();
        for (final Map.Entry<String, Object> item3 : extraRef.entrySet()) {
            if (item3 != null) {
                extraClone.put(item3.getKey(), item3.getValue());
            }
        }
        this.extra = extraClone;
        this.contexts = new Contexts(scope.contexts);
        this.attachments = new CopyOnWriteArrayList<Attachment>(scope.attachments);
    }
    
    @Nullable
    public SentryLevel getLevel() {
        return this.level;
    }
    
    public void setLevel(@Nullable final SentryLevel level) {
        this.level = level;
    }
    
    @Nullable
    public String getTransactionName() {
        final ITransaction tx = this.transaction;
        return (tx != null) ? tx.getName() : this.transactionName;
    }
    
    public void setTransaction(@NotNull final String transaction) {
        if (transaction != null) {
            final ITransaction tx = this.transaction;
            if (tx != null) {
                tx.setName(transaction);
            }
            this.transactionName = transaction;
        }
        else {
            this.options.getLogger().log(SentryLevel.WARNING, "Transaction cannot be null", new Object[0]);
        }
    }
    
    @Nullable
    public ISpan getSpan() {
        final ITransaction tx = this.transaction;
        if (tx != null) {
            final Span span = tx.getLatestActiveSpan();
            if (span != null) {
                return span;
            }
        }
        return tx;
    }
    
    public void setTransaction(@Nullable final ITransaction transaction) {
        synchronized (this.transactionLock) {
            this.transaction = transaction;
        }
    }
    
    @Nullable
    public User getUser() {
        return this.user;
    }
    
    public void setUser(@Nullable final User user) {
        this.user = user;
        if (this.options.isEnableScopeSync()) {
            for (final IScopeObserver observer : this.options.getScopeObservers()) {
                observer.setUser(user);
            }
        }
    }
    
    @Nullable
    public Request getRequest() {
        return this.request;
    }
    
    public void setRequest(@Nullable final Request request) {
        this.request = request;
    }
    
    @NotNull
    List<String> getFingerprint() {
        return this.fingerprint;
    }
    
    public void setFingerprint(@NotNull final List<String> fingerprint) {
        if (fingerprint == null) {
            return;
        }
        this.fingerprint = new ArrayList<String>(fingerprint);
    }
    
    @NotNull
    Queue<Breadcrumb> getBreadcrumbs() {
        return this.breadcrumbs;
    }
    
    @Nullable
    private Breadcrumb executeBeforeBreadcrumb(@NotNull final SentryOptions.BeforeBreadcrumbCallback callback, @NotNull Breadcrumb breadcrumb, @Nullable final Object hint) {
        try {
            breadcrumb = callback.execute(breadcrumb, hint);
        }
        catch (final Exception e) {
            this.options.getLogger().log(SentryLevel.ERROR, "The BeforeBreadcrumbCallback callback threw an exception. Exception details will be added to the breadcrumb.", e);
            if (e.getMessage() != null) {
                breadcrumb.setData("sentry:message", e.getMessage());
            }
        }
        return breadcrumb;
    }
    
    public void addBreadcrumb(@NotNull Breadcrumb breadcrumb, @Nullable final Object hint) {
        if (breadcrumb == null) {
            return;
        }
        final SentryOptions.BeforeBreadcrumbCallback callback = this.options.getBeforeBreadcrumb();
        if (callback != null) {
            breadcrumb = this.executeBeforeBreadcrumb(callback, breadcrumb, hint);
        }
        if (breadcrumb != null) {
            this.breadcrumbs.add(breadcrumb);
            if (this.options.isEnableScopeSync()) {
                for (final IScopeObserver observer : this.options.getScopeObservers()) {
                    observer.addBreadcrumb(breadcrumb);
                }
            }
        }
        else {
            this.options.getLogger().log(SentryLevel.INFO, "Breadcrumb was dropped by beforeBreadcrumb", new Object[0]);
        }
    }
    
    public void addBreadcrumb(@NotNull final Breadcrumb breadcrumb) {
        this.addBreadcrumb(breadcrumb, null);
    }
    
    public void clearBreadcrumbs() {
        this.breadcrumbs.clear();
    }
    
    public void clearTransaction() {
        synchronized (this.transactionLock) {
            this.transaction = null;
        }
        this.transactionName = null;
    }
    
    @Nullable
    public ITransaction getTransaction() {
        return this.transaction;
    }
    
    public void clear() {
        this.level = null;
        this.user = null;
        this.request = null;
        this.fingerprint.clear();
        this.clearBreadcrumbs();
        this.tags.clear();
        this.extra.clear();
        this.eventProcessors.clear();
        this.clearTransaction();
        this.clearAttachments();
    }
    
    @ApiStatus.Internal
    @NotNull
    public Map<String, String> getTags() {
        return CollectionUtils.newConcurrentHashMap(this.tags);
    }
    
    public void setTag(@NotNull final String key, @NotNull final String value) {
        this.tags.put(key, value);
        if (this.options.isEnableScopeSync()) {
            for (final IScopeObserver observer : this.options.getScopeObservers()) {
                observer.setTag(key, value);
            }
        }
    }
    
    public void removeTag(@NotNull final String key) {
        this.tags.remove(key);
        if (this.options.isEnableScopeSync()) {
            for (final IScopeObserver observer : this.options.getScopeObservers()) {
                observer.removeTag(key);
            }
        }
    }
    
    @NotNull
    Map<String, Object> getExtras() {
        return this.extra;
    }
    
    public void setExtra(@NotNull final String key, @NotNull final String value) {
        this.extra.put(key, value);
        if (this.options.isEnableScopeSync()) {
            for (final IScopeObserver observer : this.options.getScopeObservers()) {
                observer.setExtra(key, value);
            }
        }
    }
    
    public void removeExtra(@NotNull final String key) {
        this.extra.remove(key);
        if (this.options.isEnableScopeSync()) {
            for (final IScopeObserver observer : this.options.getScopeObservers()) {
                observer.removeExtra(key);
            }
        }
    }
    
    @NotNull
    public Contexts getContexts() {
        return this.contexts;
    }
    
    public void setContexts(@NotNull final String key, @NotNull final Object value) {
        this.contexts.put(key, value);
    }
    
    public void setContexts(@NotNull final String key, @NotNull final Boolean value) {
        final Map<String, Boolean> map = new HashMap<String, Boolean>();
        map.put("value", value);
        this.setContexts(key, map);
    }
    
    public void setContexts(@NotNull final String key, @NotNull final String value) {
        final Map<String, String> map = new HashMap<String, String>();
        map.put("value", value);
        this.setContexts(key, map);
    }
    
    public void setContexts(@NotNull final String key, @NotNull final Number value) {
        final Map<String, Number> map = new HashMap<String, Number>();
        map.put("value", value);
        this.setContexts(key, map);
    }
    
    public void setContexts(@NotNull final String key, @NotNull final Collection<?> value) {
        final Map<String, Collection<?>> map = new HashMap<String, Collection<?>>();
        map.put("value", value);
        this.setContexts(key, map);
    }
    
    public void setContexts(@NotNull final String key, @NotNull final Object[] value) {
        final Map<String, Object[]> map = new HashMap<String, Object[]>();
        map.put("value", value);
        this.setContexts(key, map);
    }
    
    public void setContexts(@NotNull final String key, @NotNull final Character value) {
        final Map<String, Character> map = new HashMap<String, Character>();
        map.put("value", value);
        this.setContexts(key, map);
    }
    
    public void removeContexts(@NotNull final String key) {
        this.contexts.remove(key);
    }
    
    @NotNull
    List<Attachment> getAttachments() {
        return new CopyOnWriteArrayList<Attachment>(this.attachments);
    }
    
    public void addAttachment(@NotNull final Attachment attachment) {
        this.attachments.add(attachment);
    }
    
    public void clearAttachments() {
        this.attachments.clear();
    }
    
    @NotNull
    private Queue<Breadcrumb> createBreadcrumbsList(final int maxBreadcrumb) {
        return (Queue<Breadcrumb>)SynchronizedQueue.synchronizedQueue(new CircularFifoQueue<Object>(maxBreadcrumb));
    }
    
    @NotNull
    List<EventProcessor> getEventProcessors() {
        return this.eventProcessors;
    }
    
    public void addEventProcessor(@NotNull final EventProcessor eventProcessor) {
        this.eventProcessors.add(eventProcessor);
    }
    
    @Nullable
    Session withSession(@NotNull final IWithSession sessionCallback) {
        Session cloneSession = null;
        synchronized (this.sessionLock) {
            sessionCallback.accept(this.session);
            if (this.session != null) {
                cloneSession = this.session.clone();
            }
        }
        return cloneSession;
    }
    
    @Nullable
    SessionPair startSession() {
        SessionPair pair = null;
        synchronized (this.sessionLock) {
            if (this.session != null) {
                this.session.end();
            }
            final Session previousSession = this.session;
            if (this.options.getRelease() != null) {
                this.session = new Session(this.options.getDistinctId(), this.user, this.options.getEnvironment(), this.options.getRelease());
                final Session previousClone = (previousSession != null) ? previousSession.clone() : null;
                pair = new SessionPair(this.session.clone(), previousClone);
            }
            else {
                this.options.getLogger().log(SentryLevel.WARNING, "Release is not set on SentryOptions. Session could not be started", new Object[0]);
            }
        }
        return pair;
    }
    
    @Nullable
    Session endSession() {
        Session previousSession = null;
        synchronized (this.sessionLock) {
            if (this.session != null) {
                this.session.end();
                previousSession = this.session.clone();
                this.session = null;
            }
        }
        return previousSession;
    }
    
    @ApiStatus.Internal
    public void withTransaction(@NotNull final IWithTransaction callback) {
        synchronized (this.transactionLock) {
            callback.accept(this.transaction);
        }
    }
    
    static final class SessionPair
    {
        @Nullable
        private final Session previous;
        @NotNull
        private final Session current;
        
        public SessionPair(@NotNull final Session current, @Nullable final Session previous) {
            this.current = current;
            this.previous = previous;
        }
        
        @Nullable
        public Session getPrevious() {
            return this.previous;
        }
        
        @NotNull
        public Session getCurrent() {
            return this.current;
        }
    }
    
    @ApiStatus.Internal
    public interface IWithTransaction
    {
        void accept(@Nullable final ITransaction p0);
    }
    
    interface IWithSession
    {
        void accept(@Nullable final Session p0);
    }
}
