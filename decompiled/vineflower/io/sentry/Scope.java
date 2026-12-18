package io.sentry;

import io.sentry.protocol.Contexts;
import io.sentry.protocol.Request;
import io.sentry.protocol.User;
import io.sentry.util.CollectionUtils;
import io.sentry.util.Objects;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class Scope {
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
   private List<String> fingerprint = new ArrayList<>();
   @NotNull
   private Queue<Breadcrumb> breadcrumbs;
   @NotNull
   private Map<String, String> tags = new ConcurrentHashMap<>();
   @NotNull
   private Map<String, Object> extra = new ConcurrentHashMap<>();
   @NotNull
   private List<EventProcessor> eventProcessors = new CopyOnWriteArrayList<>();
   @NotNull
   private final SentryOptions options;
   @Nullable
   private volatile Session session;
   @NotNull
   private final Object sessionLock = new Object();
   @NotNull
   private final Object transactionLock = new Object();
   @NotNull
   private Contexts contexts = new Contexts();
   @NotNull
   private List<Attachment> attachments = new CopyOnWriteArrayList<>();

   public Scope(@NotNull SentryOptions options) {
      this.options = Objects.requireNonNull(options, "SentryOptions is required.");
      this.breadcrumbs = this.createBreadcrumbsList(this.options.getMaxBreadcrumbs());
   }

   Scope(@NotNull Scope scope) {
      this.transaction = scope.transaction;
      this.transactionName = scope.transactionName;
      this.session = scope.session;
      this.options = scope.options;
      this.level = scope.level;
      User userRef = scope.user;
      this.user = userRef != null ? new User(userRef) : null;
      Request requestRef = scope.request;
      this.request = requestRef != null ? new Request(requestRef) : null;
      this.fingerprint = new ArrayList<>(scope.fingerprint);
      this.eventProcessors = new CopyOnWriteArrayList<>(scope.eventProcessors);
      Queue<Breadcrumb> breadcrumbsRef = scope.breadcrumbs;
      Queue<Breadcrumb> breadcrumbsClone = this.createBreadcrumbsList(scope.options.getMaxBreadcrumbs());

      for (Breadcrumb item : breadcrumbsRef) {
         Breadcrumb breadcrumbClone = new Breadcrumb(item);
         breadcrumbsClone.add(breadcrumbClone);
      }

      this.breadcrumbs = breadcrumbsClone;
      Map<String, String> tagsRef = scope.tags;
      Map<String, String> tagsClone = new ConcurrentHashMap<>();

      for (Entry<String, String> item : tagsRef.entrySet()) {
         if (item != null) {
            tagsClone.put(item.getKey(), item.getValue());
         }
      }

      this.tags = tagsClone;
      Map<String, Object> extraRef = scope.extra;
      Map<String, Object> extraClone = new ConcurrentHashMap<>();

      for (Entry<String, Object> item : extraRef.entrySet()) {
         if (item != null) {
            extraClone.put(item.getKey(), item.getValue());
         }
      }

      this.extra = extraClone;
      this.contexts = new Contexts(scope.contexts);
      this.attachments = new CopyOnWriteArrayList<>(scope.attachments);
   }

   @Nullable
   public SentryLevel getLevel() {
      return this.level;
   }

   public void setLevel(@Nullable SentryLevel level) {
      this.level = level;
   }

   @Nullable
   public String getTransactionName() {
      ITransaction tx = this.transaction;
      return tx != null ? tx.getName() : this.transactionName;
   }

   public void setTransaction(@NotNull String transaction) {
      if (transaction != null) {
         ITransaction tx = this.transaction;
         if (tx != null) {
            tx.setName(transaction);
         }

         this.transactionName = transaction;
      } else {
         this.options.getLogger().log(SentryLevel.WARNING, "Transaction cannot be null");
      }
   }

   @Nullable
   public ISpan getSpan() {
      ITransaction tx = this.transaction;
      if (tx != null) {
         Span span = tx.getLatestActiveSpan();
         if (span != null) {
            return span;
         }
      }

      return tx;
   }

   public void setTransaction(@Nullable ITransaction transaction) {
      synchronized (this.transactionLock) {
         this.transaction = transaction;
      }
   }

   @Nullable
   public User getUser() {
      return this.user;
   }

   public void setUser(@Nullable User user) {
      this.user = user;
      if (this.options.isEnableScopeSync()) {
         for (IScopeObserver observer : this.options.getScopeObservers()) {
            observer.setUser(user);
         }
      }
   }

   @Nullable
   public Request getRequest() {
      return this.request;
   }

   public void setRequest(@Nullable Request request) {
      this.request = request;
   }

   @NotNull
   List<String> getFingerprint() {
      return this.fingerprint;
   }

   public void setFingerprint(@NotNull List<String> fingerprint) {
      if (fingerprint != null) {
         this.fingerprint = new ArrayList<>(fingerprint);
      }
   }

   @NotNull
   Queue<Breadcrumb> getBreadcrumbs() {
      return this.breadcrumbs;
   }

   @Nullable
   private Breadcrumb executeBeforeBreadcrumb(@NotNull SentryOptions.BeforeBreadcrumbCallback callback, @NotNull Breadcrumb breadcrumb, @Nullable Object hint) {
      try {
         breadcrumb = callback.execute(breadcrumb, hint);
      } catch (Exception e) {
         this.options
            .getLogger()
            .log(SentryLevel.ERROR, "The BeforeBreadcrumbCallback callback threw an exception. Exception details will be added to the breadcrumb.", e);
         if (e.getMessage() != null) {
            breadcrumb.setData("sentry:message", e.getMessage());
         }
      }

      return breadcrumb;
   }

   public void addBreadcrumb(@NotNull Breadcrumb breadcrumb, @Nullable Object hint) {
      if (breadcrumb != null) {
         SentryOptions.BeforeBreadcrumbCallback callback = this.options.getBeforeBreadcrumb();
         if (callback != null) {
            breadcrumb = this.executeBeforeBreadcrumb(callback, breadcrumb, hint);
         }

         if (breadcrumb != null) {
            this.breadcrumbs.add(breadcrumb);
            if (this.options.isEnableScopeSync()) {
               for (IScopeObserver observer : this.options.getScopeObservers()) {
                  observer.addBreadcrumb(breadcrumb);
               }
            }
         } else {
            this.options.getLogger().log(SentryLevel.INFO, "Breadcrumb was dropped by beforeBreadcrumb");
         }
      }
   }

   public void addBreadcrumb(@NotNull Breadcrumb breadcrumb) {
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

   @Internal
   @NotNull
   public Map<String, String> getTags() {
      return CollectionUtils.newConcurrentHashMap(this.tags);
   }

   public void setTag(@NotNull String key, @NotNull String value) {
      this.tags.put(key, value);
      if (this.options.isEnableScopeSync()) {
         for (IScopeObserver observer : this.options.getScopeObservers()) {
            observer.setTag(key, value);
         }
      }
   }

   public void removeTag(@NotNull String key) {
      this.tags.remove(key);
      if (this.options.isEnableScopeSync()) {
         for (IScopeObserver observer : this.options.getScopeObservers()) {
            observer.removeTag(key);
         }
      }
   }

   @NotNull
   Map<String, Object> getExtras() {
      return this.extra;
   }

   public void setExtra(@NotNull String key, @NotNull String value) {
      this.extra.put(key, value);
      if (this.options.isEnableScopeSync()) {
         for (IScopeObserver observer : this.options.getScopeObservers()) {
            observer.setExtra(key, value);
         }
      }
   }

   public void removeExtra(@NotNull String key) {
      this.extra.remove(key);
      if (this.options.isEnableScopeSync()) {
         for (IScopeObserver observer : this.options.getScopeObservers()) {
            observer.removeExtra(key);
         }
      }
   }

   @NotNull
   public Contexts getContexts() {
      return this.contexts;
   }

   public void setContexts(@NotNull String key, @NotNull Object value) {
      this.contexts.put(key, value);
   }

   public void setContexts(@NotNull String key, @NotNull Boolean value) {
      Map<String, Boolean> map = new HashMap<>();
      map.put("value", value);
      this.setContexts(key, map);
   }

   public void setContexts(@NotNull String key, @NotNull String value) {
      Map<String, String> map = new HashMap<>();
      map.put("value", value);
      this.setContexts(key, map);
   }

   public void setContexts(@NotNull String key, @NotNull Number value) {
      Map<String, Number> map = new HashMap<>();
      map.put("value", value);
      this.setContexts(key, map);
   }

   public void setContexts(@NotNull String key, @NotNull Collection<?> value) {
      Map<String, Collection<?>> map = new HashMap<>();
      map.put("value", value);
      this.setContexts(key, map);
   }

   public void setContexts(@NotNull String key, @NotNull Object[] value) {
      Map<String, Object[]> map = new HashMap<>();
      map.put("value", value);
      this.setContexts(key, map);
   }

   public void setContexts(@NotNull String key, @NotNull Character value) {
      Map<String, Character> map = new HashMap<>();
      map.put("value", value);
      this.setContexts(key, map);
   }

   public void removeContexts(@NotNull String key) {
      this.contexts.remove(key);
   }

   @NotNull
   List<Attachment> getAttachments() {
      return new CopyOnWriteArrayList<>(this.attachments);
   }

   public void addAttachment(@NotNull Attachment attachment) {
      this.attachments.add(attachment);
   }

   public void clearAttachments() {
      this.attachments.clear();
   }

   @NotNull
   private Queue<Breadcrumb> createBreadcrumbsList(int maxBreadcrumb) {
      return SynchronizedQueue.synchronizedQueue(new CircularFifoQueue<>(maxBreadcrumb));
   }

   @NotNull
   List<EventProcessor> getEventProcessors() {
      return this.eventProcessors;
   }

   public void addEventProcessor(@NotNull EventProcessor eventProcessor) {
      this.eventProcessors.add(eventProcessor);
   }

   @Nullable
   Session withSession(@NotNull Scope.IWithSession sessionCallback) {
      Session cloneSession = null;
      synchronized (this.sessionLock) {
         sessionCallback.accept(this.session);
         if (this.session != null) {
            cloneSession = this.session.clone();
         }

         return cloneSession;
      }
   }

   @Nullable
   Scope.SessionPair startSession() {
      Scope.SessionPair pair = null;
      synchronized (this.sessionLock) {
         if (this.session != null) {
            this.session.end();
         }

         Session previousSession = this.session;
         if (this.options.getRelease() != null) {
            this.session = new Session(this.options.getDistinctId(), this.user, this.options.getEnvironment(), this.options.getRelease());
            Session previousClone = previousSession != null ? previousSession.clone() : null;
            pair = new Scope.SessionPair(this.session.clone(), previousClone);
         } else {
            this.options.getLogger().log(SentryLevel.WARNING, "Release is not set on SentryOptions. Session could not be started");
         }

         return pair;
      }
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

         return previousSession;
      }
   }

   @Internal
   public void withTransaction(@NotNull Scope.IWithTransaction callback) {
      synchronized (this.transactionLock) {
         callback.accept(this.transaction);
      }
   }

   interface IWithSession {
      void accept(@Nullable Session var1);
   }

   @Internal
   public interface IWithTransaction {
      void accept(@Nullable ITransaction var1);
   }

   static final class SessionPair {
      @Nullable
      private final Session previous;
      @NotNull
      private final Session current;

      public SessionPair(@NotNull Session current, @Nullable Session previous) {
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
}
